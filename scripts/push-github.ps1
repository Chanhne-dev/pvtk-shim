<#
  Cap nhat ban len GitHub: chuyen sang nhanh PVTK_2, kiem tra khong co file bi mat, commit, push
  (tuy chon: gan tag va tao GitHub Release kem file build).

  Vi du:
    powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\push-github.ps1 -MessageFile $env:TEMP\msg.txt
    powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\push-github.ps1 -Message "Sua loi dang nhap"
    powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\push-github.ps1 -MessageFile msg.txt -Tag v1.4.0 -Release
    powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\push-github.ps1 -DryRun     # chi xem se commit gi
#>
param(
  [string]$Message = "",
  [string]$MessageFile = "",     # noi dung commit nhieu dong (tranh loi dau nhay cua PowerShell)
  [string]$Branch = "PVTK_2",
  [string]$Remote = "origin",
  [string]$Tag = "",             # vd v1.4.0
  [switch]$Release,              # tao GitHub Release (can gh: https://cli.github.com) va dinh kem dist\*.zip, *-setup.exe
  [switch]$NoPush,
  [switch]$DryRun
)
$ErrorActionPreference = "Stop"
$RepoRoot = Split-Path -Parent $PSScriptRoot
Set-Location $RepoRoot

function Invoke-Git { & git @args; if ($LASTEXITCODE -ne 0) { throw "git $($args -join ' ') loi (ma $LASTEXITCODE)" } }

if (-not (Get-Command git -ErrorAction SilentlyContinue)) { throw "Chua cai git." }

# 1) nhanh
$cur = (& git rev-parse --abbrev-ref HEAD).Trim()
if ($cur -ne $Branch) {
  Write-Host "Dang o nhanh '$cur' -> chuyen sang '$Branch'"
  if (-not $DryRun) { Invoke-Git checkout $Branch }
}

# 2) them thay doi (theo .gitignore) roi chan file bi mat
if (-not $DryRun) { Invoke-Git add -A }
$names = if ($DryRun) { & git status --porcelain | ForEach-Object { $_.Substring(3) } } else { & git diff --cached --name-only }
if (-not $names) { Write-Host "Khong co thay doi de commit."; if (-not $Tag) { exit 0 } }

$blocked = @('(^|/)userdata/', 'sdk\.properties$', 'login\.properties$', '\.apk$', '\.xapk$', 'classes\.jar$',
             '\.log$', '^dist/', '^bytecode/', '^resources/')
$bad = @($names | Where-Object { $n = $_; $blocked | Where-Object { $n -match $_ } })
if ($bad.Count -gt 0) {
  if (-not $DryRun) { & git reset -q }
  Write-Host "DUNG: co file khong duoc dua len GitHub (khoa/token/APK/log...):" -ForegroundColor Red
  $bad | ForEach-Object { Write-Host "  $_" -ForegroundColor Red }
  Write-Host "Them chung vao .gitignore (hoac git rm --cached <file>) roi chay lai."
  exit 2
}
Write-Host "Se commit $(@($names).Count) file:"; $names | ForEach-Object { Write-Host "  $_" }
if ($DryRun) { Write-Host "(DryRun) khong commit/push."; exit 0 }

# 3) commit
if ($names) {
  if ($MessageFile -ne "") {
    if (-not (Test-Path $MessageFile)) { throw "Khong thay $MessageFile" }
    Invoke-Git commit -F $MessageFile
  } elseif ($Message -ne "") {
    $tmp = Join-Path $env:TEMP "pvtk-commit-msg.txt"
    [System.IO.File]::WriteAllText($tmp, $Message, (New-Object System.Text.UTF8Encoding($false)))
    Invoke-Git commit -F $tmp
  } else {
    & git reset -q
    throw 'Thieu noi dung commit: dung -Message "..." hoac -MessageFile <file>.'
  }
}

# 4) tag + push
if ($Tag -ne "") { Invoke-Git tag -f $Tag }
if (-not $NoPush) {
  Invoke-Git push $Remote $Branch
  if ($Tag -ne "") { Invoke-Git push -f $Remote $Tag }
  Write-Host "Da push '$Branch' len $Remote." -ForegroundColor Green
}

# 5) Release (tuy chon)
if ($Release) {
  if ($Tag -eq "") { throw "-Release can di kem -Tag (vd -Tag v1.4.0)." }
  if (-not (Get-Command gh -ErrorAction SilentlyContinue)) { throw "Can GitHub CLI (gh) de tao Release: https://cli.github.com (gh auth login)." }
  $files = @(Get-ChildItem (Join-Path $RepoRoot "dist") -File -ErrorAction SilentlyContinue |
    Where-Object { $_.Name -match '\.(zip|exe)$' -and $_.Name -like 'PVTK-2-*' } | ForEach-Object { $_.FullName })
  $notes = $null
  if ($MessageFile -ne "") {   # ghi chu Release = noi dung commit, bo cac dong trailer
    $notes = Join-Path $env:TEMP "pvtk-release-notes.txt"
    $lines = Get-Content -Encoding UTF8 $MessageFile | Where-Object { $_}
    [System.IO.File]::WriteAllText($notes, (($lines -join "`n").TrimEnd() + "`n"), (New-Object System.Text.UTF8Encoding($false)))
  }
  $ghArgs = @("release", "create", $Tag, "--target", $Branch, "--title", "PVTK 2 $Tag")
  if ($notes) { $ghArgs += @("--notes-file", $notes) } else { $ghArgs += @("--generate-notes") }
  & gh @ghArgs @files
  if ($LASTEXITCODE -ne 0) { throw "gh release create loi (ma $LASTEXITCODE)" }
  Write-Host "Da tao Release $Tag ($($files.Count) file dinh kem)." -ForegroundColor Green
}
