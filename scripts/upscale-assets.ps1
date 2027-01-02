<#
  Dung AI (Real-ESRGAN, chay tren GPU qua Vulkan) phong to anh/icon cua game de ve net hon.

  Quy trinh:
    0) (tuy chon) .\scripts\upscale-assets.ps1 -FromResources   # xuat san moi file .png trong resources\ (khong can choi game)
    1) .\scripts\run-bytecode.ps1 -HdDump        # choi game, vao nhieu man hinh; moi anh duoc xuat ra userdata\hd\src (can cho anh trong goi .pd)
    2) .\scripts\upscale-assets.ps1              # phong to cac anh chua xu ly -> resources\hd\ (chay lai duoc, chi xu ly anh moi)
    3) .\scripts\run-bytecode.ps1 -Scale 1.5     # game tu dung anh HD neu co (tat: -NoHd)
    4) .\scripts\build-dist.ps1                  # dong goi anh HD vao pvtk.jar / PhongVanTruyenKy1.exe

  Tham so:
    -Tool   duong dan realesrgan-ncnn-vulkan.exe (bo trong = tu tai vao tools\realesrgan)
    -Model  mac dinh realesrgan-x4plus-anime (hop hinh ve/game). Cac model khac trong thu muc models: realesr-animevideov3, realesrgan-x4plus
    -Factor he so phong to 2/3/4 (mac dinh 4; realesr-animevideov3 ho tro 2,3,4; x4plus chi 4)
    -HdDir  thu muc lam viec HD, chua src\ (mac dinh userdata\hd)
    -OutDir noi luu anh HD da phong to (mac dinh resources\hd trong du an; game va build-dist tu dung/dong goi)
    -Force  xu ly lai ca anh da co
  Luu y: can GPU ho tro Vulkan. Anh HD phai la boi so nguyen cua anh goc (2x, 3x, 4x) - tool nay dam bao dieu do.
  Chu ve bang font (drawString) la vector nen khong can phong to; chi chu nam TRONG anh moi duoc AI xu ly.
#>
param(
  [string]$Tool = "",
  [string]$Model = "realesrgan-x4plus-anime",
  [ValidateSet(2, 3, 4)][int]$Factor = 4,
  [string]$HdDir = "",
  [string]$OutDir = "",
  [switch]$Force,
  [switch]$FromResources,   # truoc khi phong to: xuat moi file .png trong resources\ sang hd\src (khong can choi game)
  [string]$Resources = ""
)
$ErrorActionPreference = "Stop"
$RepoRoot = Split-Path -Parent $PSScriptRoot   # goc repo (script nam trong scripts\)
if ($HdDir -eq "") { $HdDir = Join-Path (Split-Path -Parent $PSScriptRoot) "userdata\hd" }
$src = Join-Path $HdDir "src"
if ($OutDir -eq "") { $OutDir = Join-Path $RepoRoot "resources\hd" }
$out = $OutDir
if ($FromResources) {
  if ($Resources -eq "") { $Resources = Join-Path $RepoRoot "resources" }
  $shimOut = Join-Path $RepoRoot "bytecode\out-shim"
  if (-not (Test-Path (Join-Path $shimOut "com\pvtk\desktop\HdExport.class"))) {
    throw "Chua co shim da bien dich. Chay .\scripts\run-bytecode.ps1 mot lan truoc (se tao bytecode\out-shim)."
  }
  & java "-Dpvtk.hddir=$HdDir" -cp $shimOut com.pvtk.desktop.HdExport $Resources
  if ($LASTEXITCODE -ne 0) { throw "Xuat PNG that bai" }
}
if (-not (Test-Path $src) -or -not (Get-ChildItem $src -Filter *.png -ErrorAction SilentlyContinue)) {
  throw "Chua co anh nguon trong $src. Chay truoc: .\scripts\run-bytecode.ps1 -HdDump (vao nhieu man hinh game)"
}
New-Item -ItemType Directory -Force $out | Out-Null
# Nhap anh HD cu (ban truoc luu o %USERPROFILE%\.pvtk\hd\out) vao resources\hd, khong ghi de anh da co
$legacy = Join-Path $HdDir "out"
if ((Test-Path $legacy) -and ((Resolve-Path $legacy).Path -ne (Resolve-Path $out).Path)) {
  $old = Get-ChildItem $legacy -Filter *.png -ErrorAction SilentlyContinue
  $moved = 0
  foreach ($f in $old) { if (-not (Test-Path (Join-Path $out $f.Name))) { Copy-Item $f.FullName $out; $moved++ } }
  if ($moved -gt 0) { Write-Host "Da nhap $moved anh HD cu tu $legacy vao $out" }
}
"hd" | Set-Content -Path (Join-Path $out "hd.marker") -Encoding ASCII   # danh dau de game dung anh HD o day

# --- tim / tai Real-ESRGAN ncnn-vulkan ---
if ($Tool -eq "") {
  $dir = Join-Path $RepoRoot "tools\realesrgan"
  $exe = Get-ChildItem $dir -Recurse -Filter "realesrgan-ncnn-vulkan.exe" -ErrorAction SilentlyContinue | Select-Object -First 1
  if (-not $exe) {
    New-Item -ItemType Directory -Force $dir | Out-Null
    $zip = Join-Path $dir "realesrgan.zip"
    $url = "https://github.com/xinntao/Real-ESRGAN/releases/download/v0.2.5.0/realesrgan-ncnn-vulkan-20220424-windows.zip"
    Write-Host "Tai Real-ESRGAN: $url"
    Invoke-WebRequest -Uri $url -OutFile $zip
    Expand-Archive -Path $zip -DestinationPath $dir -Force
    Remove-Item $zip
    $exe = Get-ChildItem $dir -Recurse -Filter "realesrgan-ncnn-vulkan.exe" | Select-Object -First 1
  }
  if (-not $exe) { throw "Khong tim thay realesrgan-ncnn-vulkan.exe (dung -Tool <duong dan>)" }
  $Tool = $exe.FullName
}
if (-not (Test-Path $Tool)) { throw "Khong thay $Tool" }
if ($Model -eq "realesrgan-x4plus-anime" -or $Model -eq "realesrgan-x4plus") {
  if ($Factor -ne 4) { Write-Host "Model $Model chi ho tro x4: dung -Factor 4"; $Factor = 4 }
}

# --- chi xu ly anh chua co trong out ---
$todo = Join-Path $HdDir "todo"
$tmpOut = Join-Path $HdDir "todo-out"
foreach ($d in @($todo, $tmpOut)) { if (Test-Path $d) { Remove-Item -Recurse -Force $d }; New-Item -ItemType Directory -Force $d | Out-Null }
$n = 0
foreach ($f in Get-ChildItem $src -Filter *.png) {
  if ($Force -or -not (Test-Path (Join-Path $out $f.Name))) { Copy-Item $f.FullName $todo; $n++ }
}
if ($n -eq 0) { Write-Host "Khong co anh moi. (dung -Force de lam lai)"; Remove-Item -Recurse -Force $todo, $tmpOut; exit 0 }
Write-Host "Phong to $n anh bang $Model x$Factor ..."

& $Tool -i $todo -o $tmpOut -n $Model -s $Factor -f png
if ($LASTEXITCODE -ne 0) { throw "realesrgan that bai (ma $LASTEXITCODE). Kiem tra GPU/driver Vulkan." }

# --- kiem tra kich thuoc la boi so nguyen cua anh goc roi chuyen vao out ---
Add-Type -AssemblyName System.Drawing
$ok = 0; $bad = 0
foreach ($f in Get-ChildItem $tmpOut -Filter *.png) {
  $o = Join-Path $todo $f.Name
  $a = [System.Drawing.Image]::FromFile($o)
  $b = [System.Drawing.Image]::FromFile($f.FullName)
  $good = ($b.Width -eq $a.Width * $Factor) -and ($b.Height -eq $a.Height * $Factor)
  $a.Dispose(); $b.Dispose()
  if ($good) { Move-Item -Force $f.FullName (Join-Path $out $f.Name); $ok++ } else { $bad++; Write-Warning "Bo qua $($f.Name): kich thuoc khong phai x$Factor" }
}
Remove-Item -Recurse -Force $todo, $tmpOut
Write-Host "Xong: $ok anh vao $out ($bad bo qua). Chay game lai de dung anh HD; .\scripts\build-dist.ps1 se dong goi chung."
