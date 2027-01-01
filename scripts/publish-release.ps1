<#
  Dua ban moi len GitHub Releases (tag pvtk1-v<VERSION>), de nut "Kiem tra cap nhat" trong game thay duoc.
    1. Sua so trong file VERSION, commit va push nhanh main.
    2. .\scripts\publish-release.ps1              # tao ban NHAP, xem lai tren GitHub roi bam Publish
       .\scripts\publish-release.ps1 -Publish     # phat hanh ngay
  Can: GitHub CLI (gh auth login), cac dieu kien cua build-release.ps1.
  Luu y: file phat hanh chua code va tai nguyen game; chi phat hanh cong khai khi ban co quyen phan phoi.
#>
param(
  [string]$Notes = "",
  [switch]$Publish,
  [switch]$NoHd,
  [switch]$KeepOriginal,
  [string]$Iscc = ""
)
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root
$ver = (Get-Content (Join-Path $root "VERSION") -TotalCount 1).Trim()
if ($ver -notmatch '^\d+(\.\d+){0,2}$') { Write-Host "VERSION khong hop le: $ver (vi du 1.0.1)"; exit 1 }
$tag = "pvtk1-v$ver"
if (-not (Get-Command gh -ErrorAction SilentlyContinue)) { Write-Host "Chua cai GitHub CLI: https://cli.github.com"; exit 1 }
# tag duoc tao tu main tren GitHub nen ma nguon phai da commit va push
if (git status --porcelain) { Write-Host "Con thay doi chua commit."; exit 1 }
git fetch -q origin main
if ($LASTEXITCODE -ne 0) { Write-Host "Khong ket noi duoc origin."; exit 1 }
if ((git rev-parse HEAD) -ne (git rev-parse origin/main)) { Write-Host "HEAD khac origin/main: hay chuyen sang main, pull/push truoc."; exit 1 }
if (gh release list --limit 100 --json tagName --jq ".[].tagName" | Where-Object { $_ -eq $tag }) {
  Write-Host "Release $tag da co. Tang so trong file VERSION."; exit 1
}

$a = @{}
if ($NoHd) { $a.NoHd = $true }
if ($KeepOriginal) { $a.KeepOriginal = $true }
if ($Iscc -ne "") { $a.Iscc = $Iscc }
& (Join-Path $PSScriptRoot "build-release.ps1") @a
if ($LASTEXITCODE -ne 0) { exit 1 }

if ($Notes -eq "") { $Notes = "PVTK 1 $ver" }
# ghi chu release kem ma SHA256 cua tung file
$sums = Get-Content (Join-Path $root "release\PVTK_1\SHA256.txt")
$notesFile = Join-Path $root "build\release-notes.md"
@($Notes, "", "SHA256:", '```') + $sums + @('```') | Set-Content $notesFile -Encoding UTF8
$files = @(Get-ChildItem (Join-Path $root "release\PVTK_1") -File | ForEach-Object { $_.FullName })
$g = @("release", "create", $tag) + $files + @("--title", "PVTK 1 v$ver", "--notes-file", $notesFile, "--target", "main", "--latest=false")
if (-not $Publish) { $g += "--draft" }
& gh @g
if ($LASTEXITCODE -ne 0) { Write-Host "gh release create loi."; exit 1 }
