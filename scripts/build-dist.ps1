<#
  Dong goi TOAN BO (shim + code game + tai nguyen) thanh 1 JAR va 1 EXE chay doc lap.
    .\scripts\build-dist.ps1 -Version 1.0.0     # -> dist\pvtk.jar, dist\PvtkShim\PvtkShim.exe, dist\PvtkShim-win64.zip
    .\scripts\build-dist.ps1 -JarOnly           # chi tao jar
  Tuy chon: -Width -Height -Scale -FontScale (tham so mac dinh cua exe), -Console (hien cua so log).
  Dieu kien: da chay  .\scripts\extract-apk.ps1 -Apk <pvtk.apk>  (tao resources\ va bytecode\classes.jar). JDK 17+.
  Luu y ban quyen: jar/exe chua code va tai nguyen cua game -> khong dang cong khai neu ban khong co quyen.
#>
param(
  [switch]$JarOnly,
  [int]$Width = 320,
  [int]$Height = 568,
  [string]$Scale = "auto",   # so (1, 1.5) hoac "auto" = to nhat vua man hinh luc chay
  [double]$FontScale = 0,
  [string]$Font = "",          # ten font he thong cho exe/jar
  [string]$FontFile = "",      # file .ttf/.otf: dong goi vao jar (fonts/game.ttf) de chay doc lap
  [int]$FontMin = 0,           # co chu toi thieu (px)
  [int]$Render = 0,            # he so ve o do phan giai that (0 = tu dong theo -Scale)
  [string]$HdDir = "",         # (tuy chon) thu muc anh HD khac; mac dinh dung resources\hd
  [string]$MIDlet = "",        # lop MIDlet (mac dinh doc tu resources\jad.properties)
  [string]$Version = "1.0.0",
  [switch]$Console
)
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$gameJar = Join-Path $root "bytecode\classes.jar"
$res = Join-Path $root "resources"
if (-not (Test-Path $gameJar) -or -not (Test-Path (Join-Path $res "ui"))) {
  Write-Host "Thieu du lieu game. Chay truoc: .\scripts\extract-apk.ps1 -Apk <duong dan pvtk.apk>"
  exit 1
}
$build = Join-Path $root "build"
$stage = Join-Path $build "stage"
$classes = Join-Path $build "classes"
$dist = Join-Path $root "dist"
foreach ($d in $build, $dist) { if (Test-Path $d) { Remove-Item -Recurse -Force $d } }
New-Item -ItemType Directory -Force -Path $stage, $classes, $dist | Out-Null

# --- 1) bien dich shim ---
$list = Join-Path $build "sources.txt"
# lop tuong thich: chi them neu classes.jar cua game thieu (vd. PVTK2 khong co CameraListener...)
$compat = Join-Path $root "src\compat\java"
$have = (& jar tf $gameJar) -join "`n"
$srcFiles = @(Get-ChildItem (Join-Path $root "src\main\java") -Recurse -Filter *.java)
if (Test-Path $compat) {
  foreach ($f in Get-ChildItem $compat -Recurse -Filter *.java) {
    $cls = $f.FullName.Substring($compat.Length + 1).Replace('\', '/').Replace('.java', '.class')
    if ($have -notmatch [regex]::Escape($cls)) { $srcFiles += $f; Write-Host "Them lop tuong thich: $cls" }
  }
}
$srcFiles | ForEach-Object { '"' + $_.FullName.Replace('\', '/') + '"' } | Set-Content -Path $list -Encoding ASCII
& javac -encoding UTF-8 -nowarn --release 8 -cp $gameJar -d $classes "@$list"
if ($LASTEXITCODE -ne 0) { Write-Host "Bien dich loi."; exit 1 }

# --- 2) gop: code game -> shim (ghi de lop Android cung ten) -> tai nguyen ---
Push-Location $stage
& jar xf $gameJar
Pop-Location
if (Test-Path (Join-Path $stage "META-INF")) { Remove-Item -Recurse -Force (Join-Path $stage "META-INF") }
Copy-Item -Recurse -Force (Join-Path $classes "*") $stage
Copy-Item -Recurse -Force (Join-Path $res "*") $stage
# font tuy chinh: dong goi vao jar
if ($FontFile -ne "") {
  if (-not (Test-Path $FontFile)) { throw "Khong thay font: $FontFile" }
  $fd = Join-Path $stage "fonts"
  New-Item -ItemType Directory -Force $fd | Out-Null
  $ext = [IO.Path]::GetExtension($FontFile).ToLower()
  if ($ext -ne ".otf") { $ext = ".ttf" }
  Copy-Item $FontFile (Join-Path $fd ("game" + $ext))
}
# icon ung dung: data\icon.png -> icon.png trong jar (icon cua so) + icon.ico (icon exe)
$iconPng = Join-Path $root "data\icon.png"
$iconIco = ""
if (Test-Path $iconPng) {
  Copy-Item $iconPng (Join-Path $stage "icon.png")
  try {
    Add-Type -AssemblyName System.Drawing
    $img = [System.Drawing.Image]::FromFile($iconPng)
    $sz = [Math]::Min(256, [Math]::Max($img.Width, $img.Height))
    $bmp = New-Object System.Drawing.Bitmap($sz, $sz, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.Clear([System.Drawing.Color]::Transparent)
    $k = [Math]::Min($sz / $img.Width, $sz / $img.Height)
    $w = [int]($img.Width * $k); $h = [int]($img.Height * $k)
    $g.DrawImage($img, [int](($sz - $w) / 2), [int](($sz - $h) / 2), $w, $h)
    $g.Dispose(); $img.Dispose()
    $ms = New-Object System.IO.MemoryStream
    $bmp.Save($ms, [System.Drawing.Imaging.ImageFormat]::Png); $bmp.Dispose()
    $pngBytes = $ms.ToArray()
    $iconIco = Join-Path $build "icon.ico"
    $fs = [System.IO.File]::Create($iconIco); $bw = New-Object System.IO.BinaryWriter($fs)
    $bw.Write([uint16]0); $bw.Write([uint16]1); $bw.Write([uint16]1)          # ICONDIR: 1 anh
    $dim = if ($sz -ge 256) { 0 } else { $sz }
    $bw.Write([byte]$dim); $bw.Write([byte]$dim); $bw.Write([byte]0); $bw.Write([byte]0)
    $bw.Write([uint16]1); $bw.Write([uint16]32); $bw.Write([uint32]$pngBytes.Length); $bw.Write([uint32]22)
    $bw.Write($pngBytes); $bw.Close(); $fs.Close()
    Write-Host "Icon: data\icon.png -> icon.ico ($sz px)"
  } catch { Write-Host "Khong tao duoc icon.ico ($_) - exe dung icon mac dinh."; $iconIco = "" }
} else {
  Write-Host "Khong co data\icon.png - dung icon Java mac dinh."
}
# anh HD (do AI phong to bang scripts-extra\upscale-assets.ps1): mac dinh nam trong resources\hd nen da duoc chep o tren;
# neu chi dinh -HdDir khac thi chep them vao hd\ cua jar
$hdStage = Join-Path $stage "hd"
if ($HdDir -ne "" -and (Test-Path $HdDir) -and ((Resolve-Path $HdDir).Path -ne (Resolve-Path (Join-Path $res "hd") -ErrorAction SilentlyContinue).Path)) {
  New-Item -ItemType Directory -Force $hdStage | Out-Null
  Copy-Item (Join-Path $HdDir "*.png") $hdStage
}
if ((Test-Path $hdStage) -and (Get-ChildItem $hdStage -Filter *.png -ErrorAction SilentlyContinue)) {
  "hd" | Set-Content -Path (Join-Path $hdStage "hd.marker") -Encoding ASCII
  Write-Host "Dong goi anh HD: $((Get-ChildItem $hdStage -Filter *.png).Count) anh"
} else {
  Write-Host "Khong co anh HD (bo qua). Tao bang: .\scripts\run-bytecode.ps1 -HdDump roi .\scripts-extra\upscale-assets.ps1"
}
$mf = Join-Path $build "manifest.txt"
@("Main-Class: com.pvtk.desktop.Main", "") | Set-Content -Path $mf -Encoding ASCII
$jar = Join-Path $dist "pvtk.jar"
& jar cfm $jar $mf -C $stage .
if ($LASTEXITCODE -ne 0) { exit 1 }
Write-Host ("Da tao $jar (" + [math]::Round((Get-Item $jar).Length / 1MB, 1) + " MB)")
if ($JarOnly) { exit 0 }

# --- 3) EXE bang jpackage (app-image, khong can WiX) ---
$input = Join-Path $build "input"
New-Item -ItemType Directory -Force -Path $input | Out-Null
Copy-Item $jar $input
if ($MIDlet -eq "") {
  $MIDlet = "com.hz.GameMIDlet"
  $jadf = Join-Path $res "jad.properties"
  if (Test-Path $jadf) {
    $m = Select-String -Path $jadf -Pattern '^\s*MIDlet-Class\s*=\s*(\S+)' | Select-Object -First 1
    if ($m) { $MIDlet = $m.Matches[0].Groups[1].Value }
  }
}
$opts = @("-Dfile.encoding=UTF-8", "-Dpvtk.midlet=$MIDlet", "-Dpvtk.width=$Width", "-Dpvtk.height=$Height", "-Dpvtk.scale=$Scale")
if ($FontScale -gt 0) { $opts += "-Dpvtk.fontscale=$FontScale" }
if ($Render -gt 0) { $opts += "-Dpvtk.render=$Render" }
if ($FontMin -gt 0) { $opts += "-Dpvtk.fontmin=$FontMin" }
if ($Font -ne "") { $opts += "-Dpvtk.font=$Font" }
$a = @("--type", "app-image", "--name", "PvtkShim", "--description", "Phong Vân Truyền Kỳ 2", "--app-version", $Version,
  "--input", $input, "--main-jar", "pvtk.jar", "--main-class", "com.pvtk.desktop.Main",
  "--dest", $dist, "--add-modules", "java.base,java.desktop,java.logging,java.xml,java.naming,java.management,java.prefs,jdk.unsupported")
foreach ($o in $opts) { $a += @("--java-options", $o) }
if ($iconIco -ne "") { $a += @("--icon", $iconIco) }
if ($Console) { $a += "--win-console" }
& jpackage @a
if ($LASTEXITCODE -ne 0) { Write-Host "jpackage loi (can JDK 17+ tren Windows)."; exit 1 }
Compress-Archive -Force -Path (Join-Path $dist "PvtkShim") -DestinationPath (Join-Path $dist "PvtkShim-win64.zip")
Write-Host "Da tao $dist\PvtkShim\PvtkShim.exe va $dist\PvtkShim-win64.zip (upload len Release)"
