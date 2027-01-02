<#
  Tao bo phat hanh danh dau PVTK_1: jar + exe (zip) + Setup.exe (+ apk goc neu co), tat ca vao release\<Tag>\
    .\scripts\build-release.ps1                                  # Tag mac dinh PVTK_1
    .\scripts\build-release.ps1 -Tag PVTK_2 -Apk F:\game\pvtk.apk
  Cac buoc: build-dist.ps1 (jar + app-image) -> Setup.exe -> chep ra release\<Tag>\ kem SHA256.
  Setup.exe: dung Inno Setup 6.3+ (iscc.exe, https://jrsoftware.org/isinfo.php); Windows 10 x64 tro len.
  -Apk: chep NGUYEN APK GOC cua game (khong phai ban port; ban port la Java Swing, khong chay tren Android).
  Dieu kien: da chay extract-apk.ps1. Cac tham so -Width -Height -Scale -FontScale -Font -FontFile -FontMin -Render duoc chuyen cho build-dist.ps1.
#>
param(
  [string]$Tag = "PVTK_1",
  [string]$Version = "",
  [string]$Iscc = "",          # ISCC.exe hoac thu muc cai Inno Setup (mac dinh tu tim)
  [string]$Apk = "",
  [int]$Width = 480,
  [int]$Height = 720,
  [string]$Scale = "auto",
  [double]$FontScale = 0,
  [string]$Font = "",
  [string]$FontFile = "",
  [int]$FontMin = 0,
  [int]$Render = 0,
  [switch]$NoSetup,
  [string]$Icon = "",
  [switch]$NoHd,
  [switch]$KeepOriginal
)
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$ver = if ($Version -ne "") { $Version } else { (Get-Content (Join-Path $root "VERSION") -TotalCount 1).Trim() }

$a = @{ Version = $ver; Width = $Width; Height = $Height; Scale = $Scale }
if ($FontScale -gt 0) { $a.FontScale = $FontScale }
if ($Font -ne "") { $a.Font = $Font }
if ($FontFile -ne "") { $a.FontFile = $FontFile }
if ($FontMin -gt 0) { $a.FontMin = $FontMin }
if ($Render -gt 0) { $a.Render = $Render }
if ($Icon -ne "") { $a.Icon = $Icon }
if ($NoHd) { $a.NoHd = $true }
if ($NoSetup) { $a.NoSetup = $true }
if ($Iscc -ne "") { $a.Iscc = $Iscc }
if ($KeepOriginal) { $a.KeepOriginal = $true }
& (Join-Path $PSScriptRoot "build-dist.ps1") @a
if ($LASTEXITCODE -ne 0) { exit 1 }

$dist = Join-Path $root "dist"
$out = Join-Path $root "release\$Tag"
if (Test-Path $out) { Remove-Item -Recurse -Force $out }
New-Item -ItemType Directory -Force $out | Out-Null
Copy-Item (Join-Path $dist "pvtk.jar") (Join-Path $out "$Tag.jar")
Copy-Item (Join-Path $dist "PhongVanTruyenKy1-win64.zip") (Join-Path $out "$Tag-win64.zip")

# --- Setup.exe (do build-dist.ps1 tao) ---
if (-not $NoSetup) {
  $setup = Join-Path $dist "PhongVanTruyenKy1-Setup-Windows10-x64.exe"
  if (-not (Test-Path $setup)) { Write-Host "Khong co Setup.exe (cai Inno Setup hoac dung -Iscc / -NoSetup)."; exit 1 }
  Copy-Item $setup $out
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
Write-Host ""
Write-Host "SHA256.txt:"
Get-Content (Join-Path $out "SHA256.txt") | ForEach-Object { Write-Host "  $_" }
Write-Host ""
Write-Host "Dang len GitHub (ban nhap): .\scripts\publish-release.ps1"
