<#
  Dong goi TOAN BO (shim + code game + tai nguyen) thanh 1 JAR va 1 EXE chay doc lap.
    .\build-dist.ps1 -Version 1.0.0     # -> dist\pvtk.jar, dist\PvtkShim\PvtkShim.exe, dist\PvtkShim-win64.zip
    .\build-dist.ps1 -JarOnly           # chi tao jar
  Tuy chon: -Width -Height -Scale -FontScale (tham so mac dinh cua exe), -Console (hien cua so log).
  Dieu kien: da chay  .\extract-apk.ps1 -Apk <pvtk.apk>  (tao resources\ va bytecode\classes.jar). JDK 17+.
  Luu y ban quyen: jar/exe chua code va tai nguyen cua game -> khong dang cong khai neu ban khong co quyen.
#>
param(
  [switch]$JarOnly,
  [int]$Width = 480,
  [int]$Height = 720,
  [double]$Scale = 1,
  [double]$FontScale = 0,
  [string]$Version = "1.0.0",
  [switch]$Console
)
$ErrorActionPreference = "Stop"
$root = $PSScriptRoot
$gameJar = Join-Path $root "bytecode\classes.jar"
$res = Join-Path $root "resources"
if (-not (Test-Path $gameJar) -or -not (Test-Path (Join-Path $res "ui"))) {
  Write-Host "Thieu du lieu game. Chay truoc: .\extract-apk.ps1 -Apk <duong dan pvtk.apk>"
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
$a = @("--type", "app-image", "--name", "PvtkShim", "--app-version", $Version,
  "--input", $input, "--main-jar", "pvtk.jar", "--main-class", "com.pvtk.desktop.Main",
  "--dest", $dist, "--add-modules", "java.base,java.desktop,java.logging,java.xml,java.naming,java.management,java.prefs,jdk.unsupported")
foreach ($o in $opts) { $a += @("--java-options", $o) }
if ($Console) { $a += "--win-console" }
& jpackage @a
if ($LASTEXITCODE -ne 0) { Write-Host "jpackage loi (can JDK 17+ tren Windows)."; exit 1 }
Compress-Archive -Force -Path (Join-Path $dist "PvtkShim") -DestinationPath (Join-Path $dist "PvtkShim-win64.zip")
Write-Host "Da tao $dist\PvtkShim\PvtkShim.exe va $dist\PvtkShim-win64.zip (upload len Release)"
