<#
  Thay cac file .png goc trong resources\ bang ban HD (da phong to bang scripts\upscale-assets.ps1).
  Game van thay anh co kich thuoc logic cu; shim giu ban HD de ve net (PNG HD duoc danh dau bang chunk tEXt).

    .\scripts\apply-hd.ps1          # xem truoc (khong ghi gi)
    .\scripts\apply-hd.ps1 -Run     # thuc hien: sao luu anh goc vao data\resources-backup roi ghi de

  Luu y:
    - Chi thay duoc cac file .png roi. Anh nam trong goi .pd (ani\*.pd) game doc tu goi, nen van dung anh HD trong resources\hd\.
    - Anh HD da dung de thay se bi xoa khoi resources\hd\ (da nam o vi tri goc). Muon hoan tac: chep lai tu data\resources-backup.
    - Chay lai scripts\extract-apk.ps1 se khoi phuc anh goc tu APK (anh HD trong resources\hd\ duoc giu lai).
  Can chay scripts\run-bytecode.ps1 mot lan truoc (tao bytecode\out-shim).
#>
param(
  [switch]$Run,
  [switch]$NoBackup,
  [string]$Resources = "",
  [string]$HdDir = "",
  [string]$Backup = ""
)
$ErrorActionPreference = "Stop"
$RepoRoot = Split-Path -Parent $PSScriptRoot
if ($Resources -eq "") { $Resources = Join-Path $RepoRoot "resources" }
if ($HdDir -eq "") { $HdDir = Join-Path $Resources "hd" }
if ($Backup -eq "") { $Backup = Join-Path $RepoRoot "data\resources-backup" }
$shimOut = Join-Path $RepoRoot "bytecode\out-shim"
if (-not (Test-Path (Join-Path $shimOut "com\pvtk\desktop\HdApply.class"))) {
  throw "Chua co shim da bien dich. Chay .\scripts\run-bytecode.ps1 mot lan truoc (se tao bytecode\out-shim)."
}
if (-not (Test-Path $HdDir)) { throw "Khong thay $HdDir. Chay .\scripts\upscale-assets.ps1 truoc." }
$javaArgs = @("-cp", $shimOut, "com.pvtk.desktop.HdApply", $Resources, $HdDir)
if ($Run) {
  $javaArgs += "--run"
  if (-not $NoBackup) { $javaArgs += @("--backup", $Backup); Write-Host "Sao luu anh goc vao $Backup" }
}
& java @javaArgs
if ($LASTEXITCODE -ne 0) { throw "apply-hd that bai" }
