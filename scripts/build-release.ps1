<#
  Tao bo phat hanh danh dau PVTK_1: jar + exe (zip) + Setup.exe (+ apk goc neu co), tat ca vao release\<Tag>\
    .\scripts\build-release.ps1                                  # Tag mac dinh PVTK_1
    .\scripts\build-release.ps1 -Tag PVTK_2 -Apk F:\game\pvtk.apk
  Cac buoc: build-dist.ps1 (jar + app-image) -> Setup.exe -> chep ra release\<Tag>\ kem SHA256.
  Setup.exe: dung Inno Setup 6 (iscc.exe, https://jrsoftware.org/isinfo.php) neu co; neu khong thu jpackage --type exe (can WiX 3).
  -Apk: chep NGUYEN APK GOC cua game (khong phai ban port; ban port la Java Swing, khong chay tren Android).
  Dieu kien: da chay extract-apk.ps1. Cac tham so -Width -Height -Scale -FontScale -Font -FontFile -FontMin -Render duoc chuyen cho build-dist.ps1.
#>
param(
  [string]$Tag = "PVTK_1",
  [string]$Apk = "",
  [int]$Width = 480,
  [int]$Height = 720,
  [string]$Scale = "auto",
  [double]$FontScale = 0,
  [string]$Font = "",
  [string]$FontFile = "",
  [int]$FontMin = 0,
  [int]$Render = 0,
  [switch]$NoSetup
)
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$digits = [regex]::Matches($Tag, "\d+") | ForEach-Object { $_.Value }
$ver = if ($digits) { (@($digits) + @("0", "0", "0") | Select-Object -First 3) -join "." } else { "1.0.0" }

$a = @{ Version = $ver; Width = $Width; Height = $Height; Scale = $Scale }
if ($FontScale -gt 0) { $a.FontScale = $FontScale }
if ($Font -ne "") { $a.Font = $Font }
if ($FontFile -ne "") { $a.FontFile = $FontFile }
if ($FontMin -gt 0) { $a.FontMin = $FontMin }
if ($Render -gt 0) { $a.Render = $Render }
& (Join-Path $PSScriptRoot "build-dist.ps1") @a
if ($LASTEXITCODE -ne 0) { exit 1 }

$dist = Join-Path $root "dist"
$out = Join-Path $root "release\$Tag"
if (Test-Path $out) { Remove-Item -Recurse -Force $out }
New-Item -ItemType Directory -Force $out | Out-Null
Copy-Item (Join-Path $dist "pvtk.jar") (Join-Path $out "$Tag.jar")
Copy-Item (Join-Path $dist "PvtkShim-win64.zip") (Join-Path $out "$Tag-win64.zip")

# --- Setup.exe ---
if (-not $NoSetup) {
  $iscc = Get-Command iscc -ErrorAction SilentlyContinue
  if (-not $iscc) {
    foreach ($p in "$env:ProgramFiles\Inno Setup 6\ISCC.exe", "${env:ProgramFiles(x86)}\Inno Setup 6\ISCC.exe", "$env:LOCALAPPDATA\Programs\Inno Setup 6\ISCC.exe") {
      if (Test-Path $p) { $iscc = Get-Item $p; break }
    }
  }
  $setupName = "$Tag-Setup"
  if ($iscc) {
    $iss = Join-Path $root "build\setup.iss"
    $src = (Join-Path $dist "PvtkShim")
    @"
[Setup]
AppName=PVTK ($Tag)
AppVersion=$ver
AppPublisher=pvtk-shim
DefaultDirName={autopf}\PVTK
DefaultGroupName=PVTK
OutputDir=$out
OutputBaseFilename=$setupName
Compression=lzma2
SolidCompression=yes
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible
UninstallDisplayIcon={app}\PvtkShim.exe
[Tasks]
Name: "desktopicon"; Description: "Tao bieu tuong ngoai Desktop"
[Files]
Source: "$src\*"; DestDir: "{app}"; Flags: recursesubdirs createallsubdirs ignoreversion
[Icons]
Name: "{group}\PVTK"; Filename: "{app}\PvtkShim.exe"
Name: "{autodesktop}\PVTK"; Filename: "{app}\PvtkShim.exe"; Tasks: desktopicon
[Run]
Filename: "{app}\PvtkShim.exe"; Description: "Chay PVTK"; Flags: nowait postinstall skipifsilent
"@ | Set-Content -Path $iss -Encoding UTF8
    & $iscc.Source $iss
    if ($LASTEXITCODE -ne 0) { Write-Host "Inno Setup loi."; exit 1 }
  } elseif (Get-Command candle -ErrorAction SilentlyContinue) {
    & jpackage --type exe --app-image (Join-Path $dist "PvtkShim") --name $setupName --app-version $ver --dest $out --win-menu --win-shortcut --win-dir-chooser
    if ($LASTEXITCODE -ne 0) { Write-Host "jpackage --type exe loi."; exit 1 }
  } else {
    Write-Host "BO QUA Setup.exe: khong thay Inno Setup (iscc) hay WiX. Cai Inno Setup 6 roi chay lai (hoac dung -NoSetup)."
  }
}

# --- APK goc ---
if ($Apk -ne "") {
  if (-not (Test-Path $Apk)) { throw "Khong thay APK: $Apk" }
  Copy-Item $Apk (Join-Path $out "$Tag.apk")
}

# --- SHA256 ---
Get-ChildItem $out -File | Where-Object { $_.Name -ne "SHA256.txt" } | ForEach-Object {
  "{0}  {1}" -f (Get-FileHash $_.FullName -Algorithm SHA256).Hash.ToLower(), $_.Name
} | Set-Content (Join-Path $out "SHA256.txt") -Encoding ASCII
Write-Host ""
Write-Host "Xong: $out"
Get-ChildItem $out | ForEach-Object { Write-Host ("  {0}  ({1} MB)" -f $_.Name, [math]::Round($_.Length / 1MB, 1)) }
Write-Host "Dang len GitHub (Release rieng tu/draft):  gh release create $Tag (Get-ChildItem release\$Tag\*) --draft --title $Tag --notes 'PVTK_1' --target main"
