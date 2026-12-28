<#
  Cap nhat ban len GitHub: chuyen sang nhanh PVTK_2, kiem tra khong co file bi mat, commit, push
  (tuy chon: gan tag va tao GitHub Release kem file build; noi dung Release tu sinh, co SHA-256 tung file + SHA256SUMS.txt).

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
  [switch]$Release,              # tao GitHub Release (can gh: https://cli.github.com) va dinh kem dist\PVTK-2-* (jar, zip, setup.exe) + SHA256SUMS.txt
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
if ($Tag -ne "") { Invoke-Git tag -f -m "PVTK 2 $Tag" $Tag }
if (-not $NoPush) {
  Invoke-Git push $Remote $Branch
  if ($Tag -ne "") { Invoke-Git push -f $Remote $Tag }
  Write-Host "Da push '$Branch' len $Remote." -ForegroundColor Green
}

# 5) Release (tuy chon): noi dung tu sinh = noi dung commit + bang SHA-256 cua tung file dinh kem
if ($Release) {
  if ($Tag -eq "") { throw "-Release can di kem -Tag (vd -Tag v1.4.0)." }
  if (-not (Get-Command gh -ErrorAction SilentlyContinue)) { throw "Can GitHub CLI (gh) de tao Release: https://cli.github.com (gh auth login)." }
  $dist = Join-Path $RepoRoot "dist"
  $files = @(Get-ChildItem $dist -File -ErrorAction SilentlyContinue |
    Where-Object { $_.Name -match '\.(zip|exe|jar)$' -and $_.Name -like 'PVTK-2-*' })
  if ($files.Count -eq 0) { throw "Khong co file PVTK-2-* trong dist\. Chay scripts\build-dist.ps1 -Setup truoc." }

  # SHA-256 (chu thuong) cua tung file + file SHA256SUMS.txt (dinh kem de kiem tra bang sha256sum -c)
  $sums = @()
  foreach ($f in $files) {
    $h = (Get-FileHash -Algorithm SHA256 -LiteralPath $f.FullName).Hash.ToLower()
    $sums += [pscustomobject]@{ Name = $f.Name; Hash = $h; MB = [math]::Round($f.Length / 1MB, 1) }
  }
  $sumFile = Join-Path $dist "SHA256SUMS.txt"
  [System.IO.File]::WriteAllText($sumFile, ((($sums | ForEach-Object { "$($_.Hash)  $($_.Name)" }) -join "`n") + "`n"),
    (New-Object System.Text.UTF8Encoding($false)))

  # phan mo ta: -MessageFile, neu khong co thi lay commit moi nhat; bo dong trailer
  $raw = if ($MessageFile -ne "") { Get-Content -Encoding UTF8 $MessageFile } else { (& git log -1 --format=%B) -split "`r?`n" }
  $body = $raw -join "`n"
  $notes = New-Object System.Text.StringBuilder
  [void]$notes.AppendLine($body.TrimEnd())
  [void]$notes.AppendLine("")
  [void]$notes.AppendLine("## Tai ve / Download")
  [void]$notes.AppendLine("")
  [void]$notes.AppendLine("| File | MB | SHA-256 |")
  [void]$notes.AppendLine("|---|---:|---|")
  foreach ($x in $sums) { [void]$notes.AppendLine("| ``$($x.Name)`` | $($x.MB) | ``$($x.Hash)`` |") }
  [void]$notes.AppendLine("")
  [void]$notes.AppendLine("Kiem tra / Verify (PowerShell): ``Get-FileHash -Algorithm SHA256 <file>``  -  Linux/macOS: ``sha256sum -c SHA256SUMS.txt``")
  [void]$notes.AppendLine("")
  [void]$notes.AppendLine("Repo khong chua code/tai nguyen cua game; can tu chuan bi APK hop le (xem README).")
  $notesFile = Join-Path $env:TEMP "pvtk-release-notes.md"
  [System.IO.File]::WriteAllText($notesFile, $notes.ToString(), (New-Object System.Text.UTF8Encoding($false)))

  $assets = @($files | ForEach-Object { $_.FullName }) + $sumFile
  $ghArgs = @("release", "create", $Tag, "--target", $Branch, "--title", "PVTK 2 $Tag", "--notes-file", $notesFile)
  & gh @ghArgs @assets
  if ($LASTEXITCODE -ne 0) { throw "gh release create loi (ma $LASTEXITCODE)" }
  Write-Host "Da tao Release $Tag ($($assets.Count) file dinh kem, kem SHA-256)." -ForegroundColor Green
  Write-Host "Noi dung Release: $notesFile"
}
