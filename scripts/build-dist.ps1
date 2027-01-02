<#
  Dong goi TOAN BO (shim + code game + tai nguyen) thanh 1 JAR va 1 EXE chay doc lap.
    .\scripts\build-dist.ps1 -Version 1.0.0     # -> dist\pvtk.jar, dist\PhongVanTruyenKy1\PhongVanTruyenKy1.exe, dist\PhongVanTruyenKy1-win64.zip
    .\scripts\build-dist.ps1 -JarOnly           # chi tao jar
  Tuy chon: -Width -Height -Scale -FontScale (tham so mac dinh cua exe), -Console (hien cua so log).
  Dieu kien: da chay  .\scripts\extract-apk.ps1 -Apk <pvtk.apk>  (tao resources\ va bytecode\classes.jar). JDK 17+.
  Luu y ban quyen: jar/exe chua code va tai nguyen cua game -> khong dang cong khai neu ban khong co quyen.
#>
param(
  [switch]$JarOnly,
  [int]$Width = 480,
  [int]$Height = 720,
  [string]$Scale = "auto",   # so (1, 1.5) hoac "auto" = to nhat vua man hinh luc chay
  [double]$FontScale = 0,
  [string]$Font = "",          # ten font he thong cho exe/jar
  [string]$FontFile = "",      # file .ttf/.otf: dong goi vao jar (fonts/game.ttf) de chay doc lap
  [int]$FontMin = 0,           # co chu toi thieu (px)
  [int]$Render = 0,            # he so ve o do phan giai that (0 = tu dong theo -Scale)
  [string]$HdDir = "",         # (tuy chon) thu muc anh HD khac; mac dinh dung resources\hd
  [string]$Version = "",       # mac dinh doc tu file VERSION
  [switch]$Console,
  [string]$Icon = "",          # icon app (mac dinh resources\icon.png)
  [switch]$KeepOriginal,       # giu ca anh thuong (mac dinh: anh nao co ban HD thi thay luon anh thuong)
  [switch]$NoSetup,            # khong tao Setup.exe (mac dinh CO, can Inno Setup 6.3+)
  [string]$Iscc = "",          # ISCC.exe hoac thu muc cai Inno Setup (mac dinh tu tim)
  [switch]$NoHd                # khong dong goi anh HD (mac dinh CO dong goi)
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
# giu lai userdata (du lieu nguoi choi) trong dist\ truoc khi xoa; tra lai o khoi finally
$keep = Join-Path $root ".userdata-keep"
$userdata = @{ jar = (Join-Path $dist "userdata"); exe = (Join-Path $dist "PhongVanTruyenKy1\userdata") }
foreach ($k in $userdata.Keys) {
  $saved = Join-Path $keep $k
  if ((Test-Path $userdata[$k]) -and -not (Test-Path $saved)) {
    New-Item -ItemType Directory -Force $keep | Out-Null
    Move-Item $userdata[$k] $saved
  }
}
try {
foreach ($d in $build, $dist) { if (Test-Path $d) { Remove-Item -Recurse -Force $d } }
New-Item -ItemType Directory -Force -Path $stage, $classes, $dist | Out-Null

# --- 1) bien dich shim ---
$list = Join-Path $build "sources.txt"
Get-ChildItem (Join-Path $root "src\main\java") -Recurse -Filter *.java |
  ForEach-Object { '"' + $_.FullName.Replace('\', '/') + '"' } | Set-Content -Path $list -Encoding ASCII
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
# anh HD (do AI phong to bang scripts\upscale-assets.ps1): mac dinh nam trong resources\hd nen da duoc chep o tren;
# neu chi dinh -HdDir khac thi chep them vao hd\ cua jar
$hdStage = Join-Path $stage "hd"
# resources\hd chua co anh: lay anh HD kieu cu trong .pvtk\hd\out
if (-not $NoHd -and $HdDir -eq "" -and $env:USERPROFILE -and -not (Get-ChildItem $hdStage -Filter *.png -ErrorAction SilentlyContinue)) {
  $legacy = Join-Path $env:USERPROFILE ".pvtk\hd\out"
  if (Test-Path $legacy) { $HdDir = $legacy }
}
if ($HdDir -ne "" -and (Test-Path $HdDir) -and ((Resolve-Path $HdDir).Path -ne (Resolve-Path (Join-Path $res "hd") -ErrorAction SilentlyContinue).Path)) {
  New-Item -ItemType Directory -Force $hdStage | Out-Null
  Copy-Item (Join-Path $HdDir "*.png") $hdStage
}
if ($NoHd -and (Test-Path $hdStage)) { Remove-Item -Recurse -Force $hdStage }
if ((Test-Path $hdStage) -and (Get-ChildItem $hdStage -Filter *.png -ErrorAction SilentlyContinue)) {
  "hd" | Set-Content -Path (Join-Path $hdStage "hd.marker") -Encoding ASCII
  Write-Host "Dong goi anh HD: $((Get-ChildItem $hdStage -Filter *.png).Count) anh"
} else {
  Write-Host "KHONG CO ANH HD trong ban build. Tao bang: .\scripts\run-bytecode.ps1 -HdDump roi .\scripts\upscale-assets.ps1"
}
# anh co ban HD: dat ban HD vao cho anh thuong va bo ban trong hd\ (chi trong ban build, resources\ giu nguyen)
if (-not $NoHd -and -not $KeepOriginal -and (Test-Path (Join-Path $hdStage "hd.marker"))) {
  & java -cp $classes com.pvtk.desktop.HdApply $stage $hdStage --run
  if ($LASTEXITCODE -ne 0) { Write-Host "Thay anh thuong bang anh HD loi."; exit 1 }
}

# --- icon ---
if ($Icon -eq "") { $Icon = Join-Path $root "resources\icon.png" }
$ico = ""
if (Test-Path -LiteralPath $Icon) {
  $appDir = Join-Path $stage "app"
  New-Item -ItemType Directory -Force $appDir | Out-Null
  Copy-Item -LiteralPath $Icon (Join-Path $appDir "icon.png")
  $ico = Join-Path $build "icon.ico"
  & java -cp $classes com.pvtk.desktop.IcoMaker $Icon $ico
  if ($LASTEXITCODE -ne 0) { Write-Host "Khong tao duoc icon.ico"; exit 1 }
} else {
  Write-Host "Khong thay icon: $Icon (build voi icon mac dinh)"
}
if ($Version -eq "") { $Version = (Get-Content (Join-Path $root "VERSION") -TotalCount 1).Trim() }
New-Item -ItemType Directory -Force (Join-Path $stage "app") | Out-Null
$Version | Set-Content -Path (Join-Path $stage "app\version.txt") -Encoding ASCII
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
$opts = @("-Dfile.encoding=UTF-8", "-Dpvtk.width=$Width", "-Dpvtk.height=$Height", "-Dpvtk.scale=$Scale")
if ($FontScale -gt 0) { $opts += "-Dpvtk.fontscale=$FontScale" }
if ($Render -gt 0) { $opts += "-Dpvtk.render=$Render" }
if ($FontMin -gt 0) { $opts += "-Dpvtk.fontmin=$FontMin" }
if ($Font -ne "") { $opts += "-Dpvtk.font=$Font" }
$mods = "java.base,java.desktop,java.logging,java.xml,java.naming,java.management,java.prefs,jdk.unsupported,jdk.httpserver"
# HTTPS toi GitHub (kiem tra cap nhat) can jdk.crypto.ec tren JDK cu
if (& java --list-modules | Select-String "^jdk\.crypto\.ec") { $mods += ",jdk.crypto.ec" }
$a = @("--type", "app-image", "--name", "PhongVanTruyenKy1", "--app-version", $Version,
  "--input", $input, "--main-jar", "pvtk.jar", "--main-class", "com.pvtk.desktop.Main",
  "--dest", $dist, "--add-modules", $mods)
foreach ($o in $opts) { $a += @("--java-options", $o) }
if ($Console) { $a += "--win-console" }
if ($ico -ne "") { $a += @("--icon", $ico) }
& jpackage @a
if ($LASTEXITCODE -ne 0) { Write-Host "jpackage loi (can JDK 17+ tren Windows)."; exit 1 }
# antivirus co the dang quet file vua tao (jrt-fs.jar): thu nen lai vai lan
$zipOut = Join-Path $dist "PhongVanTruyenKy1-win64.zip"
for ($try = 1; ; $try++) {
  try {
    Compress-Archive -Force -Path (Join-Path $dist "PhongVanTruyenKy1") -DestinationPath $zipOut -ErrorAction Stop
    break
  } catch {
    if (Test-Path $zipOut) { Remove-Item -Force $zipOut }
    if ($try -ge 8) { throw }
    Write-Host "Nen zip that bai (file dang bi khoa), thu lai lan $($try + 1)/8..."
    Start-Sleep -Seconds 5
  }
}
Write-Host "Da tao $dist\PhongVanTruyenKy1\PhongVanTruyenKy1.exe va $dist\PhongVanTruyenKy1-win64.zip (upload len Release)"

# --- Setup.exe (Inno Setup 6.3+) ---
if (-not $NoSetup) {
  # tim ISCC.exe: -Iscc, PATH, registry (cai o o dia bat ky), roi cac thu muc mac dinh
  $found = @()
  if ($Iscc -ne "") {
    $found += $Iscc, (Join-Path $Iscc "ISCC.exe")
  } else {
    $cmd = Get-Command iscc -ErrorAction SilentlyContinue
    if ($cmd) { $found += $cmd.Source }
    $keys = "HKLM:\SOFTWARE\Microsoft\Windows\CurrentVersion\Uninstall\Inno Setup*",
            "HKLM:\SOFTWARE\WOW6432Node\Microsoft\Windows\CurrentVersion\Uninstall\Inno Setup*",
            "HKCU:\SOFTWARE\Microsoft\Windows\CurrentVersion\Uninstall\Inno Setup*"
    Get-ItemProperty $keys -ErrorAction SilentlyContinue | Sort-Object DisplayVersion -Descending | ForEach-Object {
      if ($_.InstallLocation) { $found += "$($_.InstallLocation.TrimEnd('\'))\ISCC.exe" }
    }
    foreach ($base in $env:ProgramFiles, ${env:ProgramFiles(x86)}, "$env:LOCALAPPDATA\Programs") {
      $found += "$base\Inno Setup 7\ISCC.exe", "$base\Inno Setup 6\ISCC.exe"
    }
  }
  $isccPath = $found | Where-Object { $_ -and (Test-Path -LiteralPath $_ -PathType Leaf) } | Select-Object -First 1
  if (-not $isccPath) {
    Write-Host "KHONG TAO SETUP: khong thay ISCC.exe. Chi duong dan: -Iscc ""D:\Inno Setup 7"" (hoac -NoSetup)."
  } else {
  Write-Host "Inno Setup: $isccPath"

  # "Phong Van Truyen Ky 1" co dau (ghep bang ma ky tu de PowerShell 5.1 khong lam vo dau)
  $appName = "Phong V$([char]0x00E2)n Truy$([char]0x1EC1)n K$([char]0x1EF3) 1"
  $exeName = "PhongVanTruyenKy1"
  $src = Join-Path $dist $exeName
  $ico = Join-Path $root "build\icon.ico"
  $iconLine = if (Test-Path $ico) { "SetupIconFile=$ico" } else { "" }
  $iss = Join-Path $root "build\setup.iss"
  $text = @"
[Setup]
AppId={{7C1B6E2A-5D43-4F0B-9C8E-1A2F3B4C5D61}
AppName=$appName
AppVersion=$Version
PrivilegesRequired=lowest
DefaultDirName={autopf}\$exeName
DefaultGroupName=$appName
OutputDir=$dist
OutputBaseFilename=$exeName-Setup-Windows10-x64
$iconLine
MinVersion=10.0
Compression=lzma2
SolidCompression=yes
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible
UninstallDisplayName=$appName
UninstallDisplayIcon={app}\$exeName.exe
[Tasks]
Name: "desktopicon"; Description: "Create a desktop shortcut"
[Files]
Source: "$src\*"; DestDir: "{app}"; Excludes: "\userdata\*"; Flags: recursesubdirs createallsubdirs ignoreversion
[Icons]
Name: "{group}\$appName"; Filename: "{app}\$exeName.exe"
Name: "{autodesktop}\$appName"; Filename: "{app}\$exeName.exe"; Tasks: desktopicon
[Run]
Filename: "{app}\$exeName.exe"; Description: "$appName"; Flags: nowait postinstall skipifsilent
"@
  [IO.File]::WriteAllText($iss, $text, (New-Object Text.UTF8Encoding $true))
  & $isccPath $iss
  if ($LASTEXITCODE -ne 0) { Write-Host "Inno Setup loi."; exit 1 }
  Write-Host "Da tao Setup: $dist\$exeName-Setup-Windows10-x64.exe"
  }
}

} finally {
  foreach ($k in $userdata.Keys) {
    $saved = Join-Path $keep $k
    if ((Test-Path $saved) -and -not (Test-Path $userdata[$k])) {
      New-Item -ItemType Directory -Force (Split-Path -Parent $userdata[$k]) | Out-Null
      Move-Item $saved $userdata[$k]
    }
  }
}
