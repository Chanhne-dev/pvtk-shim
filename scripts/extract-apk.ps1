<#
  Trich xuat du lieu tu APK de chay game (dung 1 lan sau khi tai source ve).
  Tao ra:
    data\classes*.dex    (chep tu APK; KHONG tao ban sao APK)
    resources\            (ani, common, logo, map, ui, p.ini, ... lay tu APK)
    bytecode\classes.jar  (chuyen dex -> jar bang enjarify; tu tai enjarify neu chua co)
  Yeu cau: Windows PowerShell, JDK 8+, Python 3 (cho enjarify), Git hoac ket noi mang de tai enjarify.
  Dung:
    .\scripts\extract-apk.ps1 -Apk "C:\duong\dan\pvtk.apk"      # dung thang file APK goc, khong sao chep
    .\scripts\extract-apk.ps1                                      # khong tham so: dung file .apk dau tien trong data\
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
if ($Apk -eq "") {
  $first = Get-ChildItem $data -Filter *.apk -ErrorAction SilentlyContinue | Select-Object -First 1
  if ($first) { $Apk = $first.FullName }
  elseif ($Old -ne "" -and (Test-Path (Join-Path $Old "pvtk\pvtk.apk"))) { $Apk = Join-Path $Old "pvtk\pvtk.apk" }
  else { Write-Host "Chua co APK. Dung: .\scripts\extract-apk.ps1 -Apk <duong dan toi pvtk.apk>"; exit 1 }
}
if (-not (Test-Path $Apk)) { Write-Host "Khong thay APK: $Apk"; exit 1 }
$Apk = (Resolve-Path $Apk).Path   # dung file APK goc tai cho, khong tao ban sao ten moi

# ---- 2) giai nen resources + classes.dex ----
$tmp = Join-Path $data "apk_tmp"
if (Test-Path $tmp) { Remove-Item -Recurse -Force $tmp }
[System.IO.Compression.ZipFile]::ExtractToDirectory($Apk, $tmp)
if (-not (Test-Path (Join-Path $tmp "classes.dex"))) { Write-Host "APK khong co classes.dex"; exit 1 }
# multi-dex (classes.dex, classes2.dex, ...): game co the nam o dex phu
Get-ChildItem $data -Filter "classes*.dex" -ErrorAction SilentlyContinue | Remove-Item -Force
$dexFiles = @(Get-ChildItem $tmp -Filter "classes*.dex")
foreach ($df in $dexFiles) { Copy-Item -Force $df.FullName (Join-Path $data $df.Name) }
Write-Host ("Tim thay " + $dexFiles.Count + " file dex: " + (($dexFiles | ForEach-Object { $_.Name }) -join ", "))
New-Item -ItemType Directory -Force -Path $res | Out-Null
# giu lai README.md va hd\ (anh HD do AI phong to)
Get-ChildItem $res -Force | Where-Object { $_.Name -ne "README.md" -and $_.Name -ne "hd" } | Remove-Item -Recurse -Force
foreach ($d in "ani","common","logo","map","ui") {
  $src = Join-Path $tmp $d
  if (Test-Path $src) { Copy-Item -Recurse -Force $src (Join-Path $res $d) }
}
foreach ($f in "jad.properties") {
  if (Test-Path (Join-Path $tmp $f)) { Copy-Item -Force (Join-Path $tmp $f) $res }
}
# assets\ co ca thu muc con (ani, common, logo...): phai chep de quy, neu khong cac thu muc con rong
if (Test-Path (Join-Path $tmp "assets")) { Copy-Item -Recurse -Force (Join-Path $tmp "assets\*") $res }
Remove-Item -Recurse -Force $tmp
$n = (Get-ChildItem $res -Recurse -File | Measure-Object).Count
Write-Host "Da giai nen $n file tai nguyen vao $res"
$pngCount = @(Get-ChildItem $res -Recurse -Filter *.png -ErrorAction SilentlyContinue).Count
if ($pngCount -eq 0) {
  Write-Host "CANH BAO: APK khong chua anh game (0 file .png) - game se bao THIEU ANH."
  Write-Host "  Anh co the nam trong asset pack / OBB / file tai them khi chay lan dau (APK nay khong dong goi san)."
  Write-Host "  Thu muc goc trong APK:"
  Add-Type -AssemblyName System.IO.Compression.FileSystem
  $zf = [IO.Compression.ZipFile]::OpenRead($Apk)
  try { $zf.Entries | ForEach-Object { ($_.FullName -split '/')[0] } | Group-Object | Sort-Object Count -Descending | Select-Object -First 15 | ForEach-Object { Write-Host ("    {0}  ({1} muc)" -f $_.Name, $_.Count) } } finally { $zf.Dispose() }
}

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
# nhieu dex -> dua ca APK cho enjarify (no doc het classes*.dex); mot dex -> chi dex do
$ejInput = if ((Get-ChildItem $data -Filter "classes*.dex").Count -gt 1) { $Apk } else { Join-Path $data "classes.dex" }
& (Join-Path $PSScriptRoot "patch-enjarify.ps1") -Enjarify $Enjarify
$ejOut = @()
try { $ejOut = & python -O -m enjarify.main $ejInput -f -o $jar 2>&1 | ForEach-Object { "$_" } } finally { Pop-Location }
# chi in tien do + ten lop loi (bo traceback)
$ejOut | Where-Object { $_ -match 'classes processed|Output written|classes translated' } | ForEach-Object { Write-Host $_ }
$failed = @($ejOut | Where-Object { $_ -match '^(\S+)\.class Traceback' } | ForEach-Object { ($_ -split '\.class ')[0] })
if ($failed.Count -gt 0) {
  $game = @($failed | Where-Object { $_ -notmatch '^(androidx|com/google|com/facebook|kotlin|com/adjust|com/onesignal)/' })
  Write-Host ("enjarify loi " + $failed.Count + " lop (" + ($failed.Count - $game.Count) + " lop thu vien bo qua duoc).")
  if ($game.Count -gt 0) {
    Write-Host "CANH BAO - lop game/ung dung bi loi, game co the khong chay:"
    $game | ForEach-Object { Write-Host "  $_" }
  }
}
if (-not (Test-Path $jar)) { Write-Host "Khong tao duoc jar."; exit 1 }
Write-Host "Xong. Chay thu: .\scripts\run-bytecode.ps1  |  Dong goi jar/exe: .\scripts\build-dist.ps1"
