<#
  Xoa cac thu muc cu (pvtk, pvtk-desktop) sau khi da gom du lieu vao pvtk-shim bang scripts\extract-apk.ps1.
  Mac dinh CHI LIET KE. Them -Run de xoa that (dua vao Thung rac, khoi phuc duoc).
    .\scripts\cleanup.ps1
    .\scripts\cleanup.ps1 -Run
#>
param(
  [string]$Root = "F:\source-code\Java",
  [switch]$Run
)
Add-Type -AssemblyName Microsoft.VisualBasic
$shim = Join-Path $Root "pvtk-shim"

# Kiem tra pvtk-shim da du do chay truoc khi cho xoa
$need = @("resources\ani", "resources\ui", "data\classes.dex", "data\pvtk.apk", "bytecode\classes.jar", "scripts\run-bytecode.ps1", "src\main\java")
$miss = $need | Where-Object { -not (Test-Path (Join-Path $shim $_)) }
if ($miss) {
  Write-Host "pvtk-shim chua du, KHONG xoa gi. Thieu: $($miss -join ', ')"
  Write-Host "Chay .\scripts\extract-apk.ps1 (va scripts\run-bytecode.ps1 neu thieu classes.jar) truoc."
  exit 1
}

# Xoa: moi thu trong $Root TRU pvtk-shim (va Java.rar de ban tu quyet)
$targets = Get-ChildItem -LiteralPath $Root -Force | Where-Object { $_.Name -ne "pvtk-shim" -and $_.Name -ne "Java.rar" }
# Trong pvtk-shim: don file sinh ra
$extra = @("target", "out", "bytecode\out-shim", "bytecode\shim-sources.txt", "bytecode\run.log", "bytecode\dex2jar.log",
           "bytecode\enjarify.log", "bytecode\GameView.javap.txt") | ForEach-Object { Join-Path $shim $_ }

$total = 0
foreach ($p in (@($targets | ForEach-Object { $_.FullName }) + $extra)) {
  if (-not (Test-Path -LiteralPath $p)) { continue }
  $it = Get-Item -LiteralPath $p -Force
  if ($it.PSIsContainer) {
    $m = Get-ChildItem -LiteralPath $p -Recurse -Force -File -ErrorAction SilentlyContinue | Measure-Object Length -Sum
    $mb = [math]::Round(($m.Sum / 1MB), 1); $n = $m.Count
  } else { $mb = [math]::Round(($it.Length / 1MB), 2); $n = 1 }
  $total += $mb
  if ($Run) {
    Write-Host "XOA  $p  ($n file, $mb MB)"
    try {
      if ($it.PSIsContainer) { [Microsoft.VisualBasic.FileIO.FileSystem]::DeleteDirectory($p, 'OnlyErrorDialogs', 'SendToRecycleBin') }
      else { [Microsoft.VisualBasic.FileIO.FileSystem]::DeleteFile($p, 'OnlyErrorDialogs', 'SendToRecycleBin') }
    } catch { Write-Host "  loi: $_" }
  } else { Write-Host "SE XOA  $p  ($n file, $mb MB)" }
}
if ($Run) { Write-Host "Xong (~$([math]::Round($total,1)) MB da vao Thung rac)." }
else { Write-Host "Xem truoc ~$([math]::Round($total,1)) MB. Chay lai voi -Run de xoa." }
