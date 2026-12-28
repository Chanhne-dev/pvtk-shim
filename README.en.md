# PVTK 2

[Tiếng Việt](README.vi.md) | [中文](README.zh.md) | [Docs](docs/en.md) | [Changelog](CHANGELOG/en.md)

Run the J2ME-origin Android game **WorldOL** on Java desktop (Java2D/Swing). The project runs the original bytecode from the APK and only replaces the `javax.microedition.*` compatibility layer.

> The repo does **not** contain any game code or assets. You must bring your own valid `pvtk.apk`.

## Prerequisites
- A valid WorldOL `pvtk.apk`
- JDK 17 or newer
- Python 3 and git (or network access)
- Windows PowerShell

## Quick start
```powershell
.\scripts\extract-apk.ps1 -Apk "C:\path\to\pvtk.apk"
.\scripts\run-bytecode.ps1 -Width 480 -Height 720 -Scale 1
.\scripts\build-dist.ps1 -Version 1.4.0
```
Packaged output goes to `dist\` (`pvtk.jar`, `PVTK 2.exe`).

See [docs/en.md](docs/en.md) for details.

## Command reference

Run every command from the `pvtk_2` root folder.

### Scripts (`scripts\`)

| Command | Parameters | Purpose |
|---|---|---|
| `.\scripts\extract-apk.ps1` | `-Apk` APK file · `-Old` old folder · `-Enjarify` path · `-SkipJar` skip dex→jar · `-Force` | Extract data from the APK (`data\`, `resources\`, `bytecode\classes.jar`) |
| `.\scripts\run-bytecode.ps1` | `-Width -Height -Scale` (number or `auto`) · `-Render` · `-FontScale -FontMin -Font -FontFile` · `-HdDump -NoHd -HdDir` · `-Debug -Diag -NoVerify -Reconvert` · `-Dest -Dex -Dex2Jar -Enjarify` | Run the game from the original bytecode |
| `.\scripts\build-dist.ps1` | `-Version` · `-JarOnly` · `-Setup` · `-Console` · `-Width -Height -Scale -Render` · `-FontScale -FontMin -Font -FontFile` · `-HdDir` | Package `dist\PVTK-2-1.4.0.jar` and `PVTK 2.exe` (with all data inside) |
| `.\scripts-extra\upscale-assets.ps1` | `-FromResources -Resources` export PNGs · `-Model -Factor -Tool` · `-HdDir -OutDir` · `-Force` | Export PNGs, upscale images with AI (Real-ESRGAN) into `resources\hd\` |
| `.\scripts-extra\apply-hd.ps1` | `-Run` · `-NoBackup` · `-Resources -HdDir -Backup` | Replace original PNGs in `resources\` with HD versions (preview, `-Run` to apply) |
| `.\scripts-extra\cleanup.ps1` | `-Root` · `-Run` | List / delete old folders (Recycle Bin) |

### Examples
```powershell
.\scripts\extract-apk.ps1 -Apk "C:\path\pvtk.apk"
.\scripts\run-bytecode.ps1 -Width 480 -Height 720 -Scale auto
.\scripts\run-bytecode.ps1 -FontFile "F:\fonts\BarlowCondensed-Medium.ttf" -FontMin 15
.\scripts\run-bytecode.ps1 -HdDump                         # export images from the game
.\scripts-extra\upscale-assets.ps1 -FromResources                # export PNGs + AI upscale
.\scripts-extra\apply-hd.ps1 ; .\scripts-extra\apply-hd.ps1 -Run       # preview / replace original PNGs
.\scripts\build-dist.ps1 -Version 1.4.0 -FontFile "F:\fonts\BarlowCondensed-Medium.ttf"
.\scripts-extra\cleanup.ps1 ; .\scripts-extra\cleanup.ps1 -Run
```

### Java properties (`-D`, when running `java` directly)

| `-D` | |
|---|---|
| `pvtk.width` `pvtk.height` | 320 × 568 |
| `pvtk.scale` | `1`, `1.5`, `auto` · `pvtk.fit=false` |
| `pvtk.render` `pvtk.offrender` | 1–4 · 1–4 |
| `pvtk.waitguard` `pvtk.runguard` `pvtk.waitsecs` | true · true · 10 |
| `pvtk.fontscale` `pvtk.fontmin` `pvtk.font` `pvtk.fontfile` | font |
| `pvtk.smooth` `pvtk.imgsmooth` | interpolation |
| `pvtk.hd` `pvtk.hddump` `pvtk.hddir` | HD images |
| `pvtk.server` | `IP[:port]` |
| `pvtk.loader` `pvtk.dedup` `pvtk.debug` | `false` / `true` |

```powershell
java -Dpvtk.width=480 -Dpvtk.height=720 -Dpvtk.scale=auto -jar dist\PVTK-2-1.4.0.jar
```

### Git and Release
```powershell
git add .
git commit -m "message"
git branch -M main
git remote add origin https://github.com/Chanhne-dev/pvtk_2.git
git push -u origin main
gh release create v1.4.0 dist\PVTK-2-1.4.0.jar dist\PVTK-2-1.4.0-windows.zip --title "v1.4.0" --notes "Shim JAR + EXE" --target PVTK_2
```

### In-game menu

**Option → IP server** chooses the main server (103.68.254.52) or a custom IP · **Option → Edit IP...** adds/deletes IPs · **Option → Smaller/Larger font**, **Font...** (or the **A-/A+** buttons on the menu bar) · **F12** prints thread states.

#### Release (Build 41)
`.\scripts-extra\build-release.ps1` creates `release\PVTK_1\` with `PVTK_1.jar`, `PVTK_1-win64.zip` (exe), `PVTK_1-Setup.exe` (needs Inno Setup 6 or WiX) and `SHA256.txt`; `-Tag PVTK_2` changes the label, `-Apk file.apk` copies the game's original APK (the port is Java Swing, so it has no APK of its own), `-NoSetup` skips Setup.exe.
