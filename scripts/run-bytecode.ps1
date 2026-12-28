<#
  Chay game bang BYTECODE GOC (chuyen tu classes.dex bang dex2jar), khong dung ma jadx giai ma.
  Shim desktop (javax.microedition.*, com.lori.common.Tool...) duoc dat TRUOC tren classpath nen che cac lop
  Android cung ten trong jar.

  Buoc 1 (chi lam mot lan): tai dex2jar (ThexXTURBOXx/dex2jar, muc Releases, file dex-tools-*.zip), giai nen.
  Buoc 2: chay
    powershell -ExecutionPolicy Bypass -File .\scripts\run-bytecode.ps1 -Dest "F:\source-code\Java\pvtk-desktop" `
        -Dex2Jar "F:\tools\dex-tools" -Dex "F:\source-code\Java\pvtk\apk_raw\classes.dex" `
        -Width 320 -Height 480 -Scale 1 -Debug
  Lan sau chi can: -Dest ... -Width ... (jar da co trong <Dest>\bytecode\classes.jar)
  Tuy chon: -Reconvert (chuyen lai dex->jar), -NoVerify (tat kiem tra bytecode neu gap VerifyError)
#>
param(
  [string]$MIDlet = "",       # lop MIDlet (mac dinh doc tu resources\jad.properties)
  [string]$Dest = "",
  [string]$Dex2Jar = "",
  [string]$Enjarify = "",
  [switch]$Diag,
  [string]$Dex = "",
  [int]$Width = 320,
  [int]$Height = 568,
  [string]$Scale = "1.5",   # so (1, 1.5) hoac "auto" = to nhat vua man hinh
  [double]$FontScale = 0,
  [string]$Font = "",          # ten font he thong (vd "Segoe UI", "Microsoft YaHei")
  [string]$FontFile = "",      # hoac duong dan file .ttf/.otf (ap dung cho TOAN BO chu)
  [int]$FontMin = 0,           # co chu toi thieu (px), vd 15: nhan nho de doc hon
  [int]$Render = 0,            # he so ve o do phan giai that (1..4); 0 = tu dong theo -Scale
  [switch]$HdDump,             # xuat anh game ra userdata\hd\src de AI phong to (xem scripts-extra\upscale-assets.ps1)
  [switch]$NoHd,               # khong dung anh HD
  [string]$HdDir = "",         # thu muc HD (mac dinh <du an>\userdata\hd)
  [switch]$Reconvert,
  [switch]$NoVerify,
  [string]$DeviceId = "",      # ID thiet bi gui len server (mac dinh: tu sinh theo may); dung ID cua dien thoai da lay token
  [switch]$ExLog,              # ghi MOI exception (ke ca da bi game nuot) ra bytecode\exceptions.log
  [switch]$Debug
)
$ErrorActionPreference = "Stop"
$RepoRoot = Split-Path -Parent $PSScriptRoot   # goc repo (script nam trong scripts\)
# Mac dinh dung chinh thu muc pvtk_2 (xem scripts\extract-apk.ps1): resources\, data\classes.dex, bytecode\
if ($Dest -eq "") { $Dest = $RepoRoot }
if ($Dex -eq "") { $Dex = Join-Path $RepoRoot "data\classes.dex" }
if ($Enjarify -eq "" -and (Test-Path (Join-Path $RepoRoot "tools\enjarify\enjarify\main.py"))) { $Enjarify = Join-Path $RepoRoot "tools\enjarify" }
if (-not (Test-Path (Join-Path $Dest "resources")) -and -not (Test-Path (Join-Path $Dest "src\main\resources"))) {
  Write-Host "Chua co thu muc resources. Chay truoc: .\scripts\extract-apk.ps1 -Apk <duong dan pvtk.apk>"; exit 1
}

$bc  = Join-Path $Dest "bytecode"
$jar = Join-Path $bc "classes.jar"
$res = Join-Path $Dest "resources"
if (-not (Test-Path $res)) { $res = Join-Path $Dest "src\main\resources" }
$outShim = Join-Path $bc "out-shim"
$shimSrc = Join-Path $RepoRoot "src\main\java"

# ---------- 1) dex -> jar ----------
if ($Reconvert -or -not (Test-Path $jar)) {
  if (-not (Test-Path $Dex)) { Write-Host "Khong thay file dex: $Dex"; exit 1 }
  New-Item -ItemType Directory -Force -Path $bc | Out-Null
  if (Test-Path $jar) { Remove-Item -Force $jar }
  if (-not [string]::IsNullOrEmpty($Enjarify)) {
    # enjarify (google/enjarify, Python thuan): xu ly try/catch chinh xac hon dex2jar
    Write-Host "Chuyen dex -> jar bang enjarify (co the mat 1-3 phut)..."
    Push-Location $Enjarify
    $ErrorActionPreference = "Continue"
    & python -O -m enjarify.main $Dex -f -o $jar 2>&1 | ForEach-Object { "$_" } | Tee-Object -FilePath (Join-Path $bc "enjarify.log")
    $ErrorActionPreference = "Stop"
    Pop-Location
  } else {
    if ([string]::IsNullOrEmpty($Dex2Jar)) {
      Write-Host "Chua co $jar"
      Write-Host "Can dex2jar (-Dex2Jar <thu muc>) hoac enjarify (-Enjarify <thu muc repo google/enjarify>)"
      exit 1
    }
    $bat = Get-ChildItem $Dex2Jar -Recurse -Filter "d2j-dex2jar.bat" -ErrorAction SilentlyContinue | Select-Object -First 1
    if (-not $bat) { Write-Host "Khong thay d2j-dex2jar.bat trong $Dex2Jar"; exit 1 }
    Write-Host "Chuyen dex -> jar (co the mat vai chuc giay)..."
    $ErrorActionPreference = "Continue"
    & $bat.FullName -f -o $jar $Dex 2>&1 | ForEach-Object { "$_" } | Tee-Object -FilePath (Join-Path $bc "dex2jar.log")
    $ErrorActionPreference = "Stop"
  }
  if (-not (Test-Path $jar)) { Write-Host "Khong tao duoc jar. Xem log trong $bc"; exit 1 }
  Write-Host ("Da tao " + $jar + " (" + [math]::Round((Get-Item $jar).Length / 1MB, 1) + " MB)")
}

if ($Diag) {
  Write-Host "=== Bang ngoai le cua GameView.drawFragmentBox ==="
  & javap -c -p -cp $jar com.hz.main.GameView 2>&1 | Out-File (Join-Path $bc "GameView.javap.txt") -Encoding utf8
  $t = Get-Content (Join-Path $bc "GameView.javap.txt")
  $i = ($t | Select-String "drawFragmentBox" | Select-Object -First 1).LineNumber
  $t[($i-1)..([math]::Min($i+400,$t.Count-1))] | Select-String -Pattern "Exception table|Exception|from|any|^\s+\d+\s+\d+\s+\d+" | Select-Object -First 20
  Write-Host "(day du: $bc\GameView.javap.txt)"
}

# ---------- 2) bien dich shim (chi shim, khong bien dich ma game) ----------
if (Test-Path $outShim) { Remove-Item -Recurse -Force $outShim }
New-Item -ItemType Directory -Force -Path $outShim | Out-Null
$list = Join-Path $bc "shim-sources.txt"
# lop tuong thich: chi them neu classes.jar cua game thieu (vd. PVTK2 khong co CameraListener...)
$compat = Join-Path $RepoRoot "src\compat\java"
$have = (& jar tf $jar) -join "`n"
$srcFiles = @(Get-ChildItem $shimSrc -Recurse -Filter *.java)
if (Test-Path $compat) {
  foreach ($f in Get-ChildItem $compat -Recurse -Filter *.java) {
    $cls = $f.FullName.Substring($compat.Length + 1).Replace('\', '/').Replace('.java', '.class')
    if ($have -notmatch [regex]::Escape($cls)) { $srcFiles += $f; Write-Host "Them lop tuong thich: $cls" }
  }
}
$srcFiles | ForEach-Object { '"' + $_.FullName.Replace('\', '/') + '"' } | Set-Content -Path $list -Encoding ASCII
Write-Host "Bien dich shim..."
& javac -encoding UTF-8 -nowarn -cp $jar -d $outShim "@$list"
if ($LASTEXITCODE -ne 0) { Write-Host "Bien dich shim loi (xem thong bao o tren)."; exit 1 }

# ---------- 3) chay ----------
$log = Join-Path $bc "run.log"
$dbg = if ($Debug) { "true" } else { "false" }
$jvmExtra = @()
if ($NoVerify) { $jvmExtra += "-XX:-BytecodeVerificationRemote" }
if ($ExLog) { $jvmExtra += "-Xlog:exceptions=info:file=$(Join-Path $bc 'exceptions.log'):none" }
Write-Host "Chay bytecode goc. Log: $log"
$ErrorActionPreference = "Continue"
$hdOpts = @()
if ($Render -gt 0) { $hdOpts += "-Dpvtk.render=$Render" }
if ($HdDump) { $hdOpts += "-Dpvtk.hddump=true" }
if ($Font -ne "") { $hdOpts += "-Dpvtk.font=$Font" }
if ($FontMin -gt 0) { $hdOpts += "-Dpvtk.fontmin=$FontMin" }
if ($FontFile -ne "") { $hdOpts += "-Dpvtk.fontfile=$FontFile" }
if ($DeviceId -ne "") { $hdOpts += "-Dpvtk.deviceid=$DeviceId" }
if ($NoHd) { $hdOpts += "-Dpvtk.hd=false" }
if ($HdDir -ne "") { $hdOpts += "-Dpvtk.hddir=$HdDir" }
$iconFile = Join-Path $RepoRoot "data\icon.png"   # icon cua so game
if (Test-Path $iconFile) { $hdOpts += "-Dpvtk.icon=$iconFile" }
# du lieu game (token, sdk.properties, RMS, cai dat...) luon o <thu muc du an>\userdata, khong dung ~/.pvtk2
$userData = Join-Path $RepoRoot "userdata"
if (-not (Test-Path $userData)) { New-Item -ItemType Directory -Path $userData | Out-Null }
$hdOpts += "-Dpvtk.home=$userData"
# lop MIDlet: -MIDlet > jad.properties (MIDlet-Class) > com.hz.GameMIDlet
if ($MIDlet -eq "") {
  $MIDlet = "com.hz.GameMIDlet"
  $jadf = Join-Path $res "jad.properties"
  if (Test-Path $jadf) {
    $m = Select-String -Path $jadf -Pattern '^\s*MIDlet-Class\s*=\s*(\S+)' | Select-Object -First 1
    if ($m) { $MIDlet = $m.Matches[0].Groups[1].Value }
  }
}
$midletEntry = ($MIDlet.Replace('.', '/') + ".class")
if (((& jar tf $jar) -notcontains $midletEntry)) {
  Write-Host "CANH BAO: classes.jar khong co lop $MIDlet. Cac lop giong MIDlet:"
  (& jar tf $jar) | Where-Object { $_ -match 'MIDlet' } | ForEach-Object { Write-Host "  $_" }
  Write-Host "Chi dinh dung lop bang -MIDlet <ten.day.du> (xem jad.properties hoac AndroidManifest)."
}
& java @jvmExtra @hdOpts "-Dfile.encoding=UTF-8" "-Dpvtk.width=$Width" "-Dpvtk.height=$Height" "-Dpvtk.scale=$Scale" $(if ($FontScale -gt 0) { "-Dpvtk.fontscale=$FontScale" }) "-Dpvtk.debug=$dbg" `
  -cp "$outShim;$jar;$res" com.pvtk.desktop.Main $MIDlet 2>&1 | ForEach-Object { "$_" } | Tee-Object -FilePath $log
