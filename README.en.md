# pvtk-shim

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
.\scripts\build-dist.ps1 -Version 1.0.0
```
Packaged output goes to `dist\` (`pvtk.jar`, `PhongVanTruyenKy1.exe`).

See [docs/en.md](docs/en.md) for details.

## Command reference

Run every command from the `pvtk-shim` root folder.

### Scripts (`scripts\`)

| Command | Parameters | Purpose |
|---|---|---|
| `.\scripts\extract-apk.ps1` | `-Apk` APK file · `-Old` old folder · `-Enjarify` path · `-SkipJar` skip dex→jar · `-Force` | Extract data from the APK (`data\`, `resources\`, `bytecode\classes.jar`) |
| `.\scripts\run-bytecode.ps1` | `-Width -Height -Scale` (number or `auto`) · `-Render` · `-FontScale -FontMin -Font -FontFile` · `-HdDump -NoHd -HdDir` · `-Icon` · `-Debug -Diag -NoVerify -Reconvert` · `-Dest -Dex -Dex2Jar -Enjarify` | Run the game from the original bytecode |
| `.\scripts\build-dist.ps1` | `-Version` · `-JarOnly` · `-Console` · `-Width -Height -Scale -Render` · `-FontScale -FontMin -Font -FontFile` · `-HdDir -NoHd` `-KeepOriginal -Icon` `-NoSetup` `-Iscc` | Package `dist\pvtk.jar` and `PhongVanTruyenKy1.exe` (with all data inside) |
| `.\scripts\upscale-assets.ps1` | `-FromResources -Resources` export PNGs · `-Model -Factor -Tool` · `-HdDir -OutDir` · `-Force` | Export PNGs, upscale images with AI (Real-ESRGAN) into `resources\hd\` |
| `.\scripts\apply-hd.ps1` | `-Run` · `-NoBackup` · `-Resources -HdDir -Backup` | Replace original PNGs in `resources\` with HD versions (preview, `-Run` to apply) |
| `.\scripts\cleanup.ps1` | `-Root` · `-Run` | List / delete old folders (Recycle Bin) |
| `.\scripts\build-release.ps1` | `-Tag` · `-Apk` · `-NoSetup` · `-Iscc` · `-NoHd` `-KeepOriginal -Icon` · `-Width -Height -Scale -Render` · `-FontScale -FontMin -Font -FontFile` | Create the release set `release\<Tag>\` (jar, zip, Setup.exe, SHA256) |
| `.\scripts\publish-release.ps1` | `-Publish` · `-Notes` · `-Iscc` · `-NoHd` | Upload the `VERSION` build to GitHub Releases (tag `pvtk1-v…`, draft by default) |
| `python find_msg.py` | `<classes.jar>` · `[codes...]` (default 14001–14009) | Find game methods using message codes, write `find_msg_out.txt` |

> **Careful:** `cleanup.ps1 -Run` sends everything in `-Root` (default `F:\source-code\Java`) to the Recycle Bin, except `pvtk-shim` and `Java.rar`. Always preview first.

### Examples
```powershell
.\scripts\extract-apk.ps1 -Apk "C:\path\pvtk.apk"
.\scripts\run-bytecode.ps1 -Width 480 -Height 720 -Scale auto
.\scripts\run-bytecode.ps1 -FontFile "F:\fonts\BarlowCondensed-Medium.ttf" -FontMin 15
.\scripts\run-bytecode.ps1 -HdDump                         # export images from the game
.\scripts\upscale-assets.ps1 -FromResources                # export PNGs + AI upscale
.\scripts\apply-hd.ps1 ; .\scripts\apply-hd.ps1 -Run       # preview / replace original PNGs
.\scripts\build-dist.ps1 -Version 1.0.0 -FontFile "F:\fonts\BarlowCondensed-Medium.ttf"
.\scripts\cleanup.ps1 ; .\scripts\cleanup.ps1 -Run
.\scripts\build-release.ps1 -Tag PVTK_2 -NoSetup
python find_msg.py bytecode\classes.jar 14001 14004
```

### Java properties (`-D`, when running `java` directly)

| `-D` | |
|---|---|
| `pvtk.width` `pvtk.height` | 480 × 720 |
| `pvtk.scale` | `1`, `1.5`, `auto` · `pvtk.fit=false` |
| `pvtk.render` `pvtk.offrender` | 1–4 · 1–4 |
| `pvtk.fontscale` `pvtk.fontmin` `pvtk.font` `pvtk.fontfile` | font |
| `pvtk.smooth` `pvtk.imgsmooth` | interpolation |
| `pvtk.hd` `pvtk.hddump` `pvtk.hddir` | HD images |
| `pvtk.waitsecs` | 15 (3–180, 0 = off), Option menu |
| `pvtk.hdtile` | 32 (0 = off) |
| `pvtk.server` | `IP[:port]` |
| `pvtk.loader` `pvtk.dedup` `pvtk.debug` | `false` / `true` |

```powershell
java -Dpvtk.width=480 -Dpvtk.height=720 -Dpvtk.scale=auto -jar dist\pvtk.jar
```

### Git and Release
```powershell
git add .
git commit -m "message"
git branch -M main
git remote add origin https://github.com/Chanhne-dev/pvtk-shim.git
git push -u origin main
gh release create v1.0.0 dist\pvtk.jar dist\PhongVanTruyenKy1-win64.zip --title "v1.0.0" --notes "Shim JAR + EXE" --target main
# publish the PVTK_1 set (draft)
gh release create PVTK_1 (Get-ChildItem release\PVTK_1\*) --draft --title PVTK_1 --notes "PVTK_1" --target main
```

### In-game menu

**Option → IP** chooses the main or a custom IP, **Edit IP...** adds/deletes · **Option → Advanced**: dump UI tree (F11), thread states (F12), open data folder · **Option → Info...**: version, GitHub, update check · **View**: larger/smaller/default font size, **Font...**.

#### Release (Build 41)
`.\scripts\build-release.ps1` creates `release\PVTK_1\` with `PVTK_1.jar`, `PVTK_1-win64.zip` (exe), `PhongVanTruyenKy1-Setup-Windows10-x64.exe` (needs Inno Setup 6.3+) and `SHA256.txt`; `-Tag PVTK_2` changes the label, `-Apk file.apk` copies the game's original APK (the port is Java Swing, so it has no APK of its own), `-NoSetup` skips Setup.exe.
