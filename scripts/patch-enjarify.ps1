<#
  Va enjarify de dich dung `const-class` cua kieu nguyen thuy (byte.class, int.class...) - D8 doi moi sinh ra
  khi bien dich `new byte[h][w]`. Khong va thi cac lop dung mang nhieu chieu bi loi "NoneType has no len()".
  Chay tu dong boi extract-apk.ps1. Chay tay:  .\scripts\patch-enjarify.ps1 -Enjarify .\tools\enjarify
#>
param([string]$Enjarify = "")
$ErrorActionPreference = "Stop"
$RepoRoot = Split-Path -Parent $PSScriptRoot
if ($Enjarify -eq "") { $Enjarify = Join-Path $RepoRoot "tools\enjarify" }
$f = Join-Path $Enjarify "enjarify\jvm\writeir.py"
if (-not (Test-Path $f)) { throw "Khong thay $f" }
$s = [IO.File]::ReadAllText($f)
if ($s.Contains("PVTK_PATCH_PRIMCLASS")) { Write-Host "enjarify da duoc va."; exit 0 }
$nl = if ($s.Contains("`r`n")) { "`r`n" } else { "`n" }
$old = @(
  "def visitConstClass(method, dex, instr_d, type_data, block, instr):",
  "    # Could use dex.type here since the JVM doesn't care, but this is cleaner",
  "    val = dex.clsType(instr.args[1])",
  "    block.ldc(block.pool.class_(val))",
  "    block.store(instr.args[0], scalars.OBJ)"
) -join $nl
$new = @(
  "def visitConstClass(method, dex, instr_d, type_data, block, instr):",
  "    # PVTK_PATCH_PRIMCLASS: const-class cua kieu nguyen thuy (B, I, ...) -> getstatic Wrapper.TYPE",
  "    desc = dex.type(instr.args[1])",
  "    _prim = {b'Z': b'Boolean', b'B': b'Byte', b'C': b'Character', b'S': b'Short', b'I': b'Integer', b'J': b'Long', b'F': b'Float', b'D': b'Double', b'V': b'Void'}",
  "    if desc in _prim:",
  "        block.u8u16(GETSTATIC, block.pool.field((b'java/lang/' + _prim[desc], b'TYPE', b'Ljava/lang/Class;')))",
  "    else:",
  "        val = dex.clsType(instr.args[1])",
  "        block.ldc(block.pool.class_(val))",
  "    block.store(instr.args[0], scalars.OBJ)"
) -join $nl
if (-not $s.Contains($old)) { throw "writeir.py khac ban da biet, khong va duoc (xem scripts\patch-enjarify.ps1)." }
[IO.File]::WriteAllText($f, $s.Replace($old, $new), (New-Object Text.UTF8Encoding($false)))
Write-Host "Da va enjarify: const-class cua kieu nguyen thuy."
