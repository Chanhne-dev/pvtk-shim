<#
  Trich xuat du lieu tu APK de chay game (dung 1 lan sau khi tai source ve).
  Tao ra:
    data\pvtk.apk, data\classes.dex
    resources\            (ani, common, logo, map, ui, p.ini, ... lay tu APK)
    bytecode\classes.jar  (chuyen dex -> jar bang enjarify; tu tai enjarify neu chua co)
  Yeu cau: Windows PowerShell, JDK 8+, Python 3 (cho enjarify), Git hoac ket noi mang de tai enjarify.
  Dung:
    .\scripts\extract-apk.ps1 -Apk "C:\duong\dan\pvtk.apk"
    .\scripts\extract-apk.ps1 -Apk "C:\pvtk.apk" -Old "F:\source-code\Java"   # dung lai classes.jar cu cho nhanh
    .\scripts\extract-apk.ps1 -Apk "C:\pvtk.apk" -SkipJar                      # chi giai nen, khong chuyen jar
  Sau do: .\scripts\run-bytecode.ps1 -Width 480 -Height 720 -Scale 1
#>
param(
  [string]$Apk = "",
  [string]$Old = "",
  [string]$Enjarify = "",
  [switch]$SkipJar,
  [switch]$Force
)
$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.IO.Compression.FileSystem
$root = Split-Path -Parent $PSScriptRoot
$data = Join-Path $root "data"
$res  = Join-Path $root "resources"
$bc   = Join-Path $root "bytecode"
$jar  = Join-Path $bc "classes.jar"
New-Item -ItemType Directory -Force -Path $data, $bc | Out-Null

# ---- 1) APK ----
$apkLocal = Join-Path $data "pvtk.apk"
if ($Apk -eq "") {
  if (Test-Path $apkLocal) { $Apk = $apkLocal }
  elseif ($Old -ne "" -and (Test-Path (Join-Path $Old "pvtk\pvtk.apk"))) { $Apk = Join-Path $Old "pvtk\pvtk.apk" }
  else { Write-Host "Chua co APK. Dung: .\scripts\extract-apk.ps1 -Apk <duong dan toi pvtk.apk>"; exit 1 }
}
if (-not (Test-Path $Apk)) { Write-Host "Khong thay APK: $Apk"; exit 1 }
if ((Resolve-Path $Apk).Path -ne $apkLocal) { Copy-Item -Force $Apk $apkLocal }

# ---- 2) giai nen resources + classes.dex ----
$tmp = Join-Path $data "apk_tmp"
if (Test-Path $tmp) { Remove-Item -Recurse -Force $tmp }
[System.IO.Compression.ZipFile]::ExtractToDirectory($apkLocal, $tmp)
if (-not (Test-Path (Join-Path $tmp "classes.dex"))) { Write-Host "APK khong co classes.dex"; exit 1 }
Copy-Item -Force (Join-Path $tmp "classes.dex") (Join-Path $data "classes.dex")
New-Item -ItemType Directory -Force -Path $res | Out-Null
Get-ChildItem $res -Force | Where-Object { $_.Name -ne "README.md" -and $_.Name -ne "hd" }   # giu lai hd\ (anh HD do AI phong to) | Remove-Item -Recurse -Force
foreach ($d in "ani","common","logo","map","ui") {
  $src = Join-Path $tmp $d
  if (Test-Path $src) { Copy-Item -Recurse -Force $src (Join-Path $res $d) }
}
foreach ($f in "jad.properties") {
  if (Test-Path (Join-Path $tmp $f)) { Copy-Item -Force (Join-Path $tmp $f) $res }
}
if (Test-Path (Join-Path $tmp "assets")) { Copy-Item -Force (Join-Path $tmp "assets\*") $res }
Remove-Item -Recurse -Force $tmp
$n = (Get-ChildItem $res -Recurse -File | Measure-Object).Count
Write-Host "Da giai nen $n file tai nguyen vao $res"

# ---- 3) dex -> jar ----
if ($SkipJar) { Write-Host "Bo qua chuyen jar (-SkipJar)."; exit 0 }
if ((Test-Path $jar) -and -not $Force) { Write-Host "Da co $jar (dung -Force de chuyen lai)."; exit 0 }
if ($Old -ne "" -and (Test-Path (Join-Path $Old "pvtk-desktop\bytecode\classes.jar")) -and -not $Force) {
  Copy-Item -Force (Join-Path $Old "pvtk-desktop\bytecode\classes.jar") $jar
  Write-Host "Da copy classes.jar cu."; exit 0
}
if ($Enjarify -eq "") { $Enjarify = Join-Path $root "tools\enjarify" }
if (-not (Test-Path (Join-Path $Enjarify "enjarify\main.py"))) {
  Write-Host "Tai enjarify ve $Enjarify ..."
  New-Item -ItemType Directory -Force -Path (Split-Path $Enjarify) | Out-Null
  if (Get-Command git -ErrorAction SilentlyContinue) {
    & git clone --depth 1 https://github.com/google/enjarify $Enjarify
  } else {
    $zip = Join-Path $root "tools\enjarify.zip"
    Invoke-WebRequest "https://github.com/google/enjarify/archive/refs/heads/master.zip" -OutFile $zip
    Expand-Archive -Force $zip (Join-Path $root "tools")
    Move-Item -Force (Join-Path $root "tools\enjarify-master") $Enjarify
    Remove-Item $zip
  }
}
if (-not (Get-Command python -ErrorAction SilentlyContinue)) { Write-Host "Can cai Python 3 (python.org) roi chay lai."; exit 1 }
Write-Host "Chuyen dex -> jar bang enjarify (1-3 phut)..."
if (Test-Path $jar) { Remove-Item -Force $jar }
Push-Location $Enjarify
try { & python -O -m enjarify.main (Join-Path $data "classes.dex") -f -o $jar } finally { Pop-Location }
if (-not (Test-Path $jar)) { Write-Host "Khong tao duoc jar."; exit 1 }
Write-Host "Xong. Chay thu: .\scripts\run-bytecode.ps1  |  Dong goi jar/exe: .\scripts\build-dist.ps1"
