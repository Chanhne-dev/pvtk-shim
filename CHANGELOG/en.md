# Changelog

[Tiếng Việt](vi.md) | [中文](zh.md) | [README](../README.en.md)

Versions use internal build numbers (11 to 41).

## Latest
- Build 41: `scripts\build-release.ps1` creates a labeled release set (default `PVTK_1`): jar, exe (zip), Setup.exe, SHA256.
- Build 40: two new **Option** items (ON by default): a "Hãy đợi..." wait that lasts over 10 s shows "Tính năng chưa khả dụng" and stops waiting; the "Vận hành lỗi" form is blocked, shows "Tính năng chưa khả dụng" and keeps the previous screen. Saved in `~/.pvtk/guard.properties`.
- Build 39: more compact Option menu (11px font); **A-/A+** buttons on the menu bar plus Smaller/Larger/Default font size items; **Option → Font...** picks a system font or a .ttf/.otf file at runtime (saved in `~/.pvtk/font.properties`).
- Build 38: fixed blurry/blocky graphics: the game's large scene buffer is drawn at high resolution (`pvtk.offrender`) and then scaled down to the screen, and zooming uses smooth interpolation instead of nearest-neighbor. README lists all commands.
- Build 37: `scripts\apply-hd.ps1` replaces the original PNGs in `resources\` with the HD versions (preview, `-Run` to apply, automatic backup). The shim recognizes HD PNGs through a marker chunk and keeps the old logical size (new `HdApply`, `HdMark`).
- Build 36: upscaled HD images are stored in `resources\hd\` (previously `%USERPROFILE%\.pvtk\hd\out`); old images are imported automatically, `extract-apk.ps1` keeps `hd\`, `build-dist.ps1` bundles it with the other assets.
- Build 35: folder reorganization: `CHANGELOG/` holds the changelogs, `scripts/` holds the `.ps1` files (run from the repo root: `.\scripts\run-bytecode.ps1`).
- Build 34: the window is clamped to fit the screen (no overflow with `-Scale 1.5`); `-Scale auto` picks the largest size that fits.
- Build 33: HD images are downscaled with a high-quality filter (area averaging, premultiplied alpha) instead of a direct shrink that caused jaggies and dark fringes.
- Build 32: characters missing from a custom font fall back to a system font (no more boxes in "Máy chủ"); added `-FontMin` (minimum text size).
- Build 31: change the font for the whole game: `-Font <name>` or `-FontFile <ttf/otf>`; `scripts\build-dist.ps1 -FontFile` bundles the font into the exe/jar.
- Build 30: `scripts\upscale-assets.ps1 -FromResources` exports every `.png` under `resources\` for AI upscaling without playing (new `HdExport`).
- Build 29: defaults are now 480x720, `-Scale 1` (previously 480x320, Scale 2, which hid some buttons).
- Build 28: server selection moved into the **Option** menu (hidden by default): *Option → IP server* to choose, *Option → Edit IP...* to add/delete custom IPs.
- Build 27: true-resolution rendering (`-Render`, defaults from `-Scale`): sharp vector text and smooth shapes. AI HD images/icons: `-HdDump` exports images, `scripts\upscale-assets.ps1` upscales them with Real-ESRGAN, the game and `scripts\build-dist.ps1` use/bundle HD images automatically (`-NoHd` to disable).
- Build 26: server bar at the top of the window: Main server (fixed 123.30.142.219) or a custom IP (`IP` or `IP:port`). Saved in `~/.pvtk/server.properties`, presettable with `-Dpvtk.server`. Applies to new connections only.
- Docs split: a separate `README`, `docs/` file and changelog for each language.
- Packaging: `scripts\build-dist.ps1` builds `pvtk.jar` and `PvtkShim.exe` with all game code and assets bundled. `Main` writes `%USERPROFILE%\.pvtk\crash.log` and shows a dialog when data is missing.
- `scripts\extract-apk.ps1`: extracts `data\`, `resources\`, `bytecode\classes.jar` from the APK (replaces `setup.ps1`).
- `data\`, `resources\`, `bytecode\`, `tools\` are empty with notes only. `.gitignore` excludes game assets.
- No automatic GitHub build: the workflow was removed; build locally, then `gh release create`.
- `scripts\cleanup.ps1`: dry run, `-Run` sends to the Recycle Bin. Removed `apply.ps1`, `build-run.ps1`, `fix-jadx.ps1`, `fix-worker.ps1`, `pom.xml`.
- VS Code: `.vscode/settings.json` adds `bytecode/classes.jar` to `referencedLibraries`, fixing the unresolved `GameListener`, `GooglePayListener`, `CameraListener` errors.

## Build 19
- Smaller automatic font scale (`base^0.6`); added `-FontScale`.

## Build 18 (sharper text)
- `Config.FONT_SCALE` is automatic by resolution; override with `-Dpvtk.fontscale`.
- Bicubic/bilinear interpolation for fractional or shrinking scales; integer scales keep crisp pixels.
- `-Scale 1` recommended, for example `-Width 540 -Height 960 -Scale 1`.

## Build 17
- Fixed the root cause of corrupted images and character animations: `BufferedInputStream.skip` may skip fewer bytes than requested. Added `GameLoader` (disable with `-Dpvtk.loader=false`).
- `Graphics.drawRegion`: source regions outside the image are silently clipped, as on Android.

## Build 16
- Bad images log the first 24 bytes and the reason, and are saved to `~/.pvtk/badimg/*.bin`; stray headers before PNG/JPEG/GIF data are skipped.
- HD example: `-Width 720 -Height 1280 -Scale 0.75`.

## Build 15
- `DedupStream`: repeated stack traces are printed once (disable with `-Dpvtk.dedup=false`).
- `-Enjarify` (dex to jar conversion that handles try/catch better than dex2jar) and `-Diag`.

## Build 14: run the original bytecode
- Replaced jadx source (possible logic errors) with `classes.dex` converted to a jar. 2164 method/field references were checked against the shim.

## Build 13
- Removed a stray `break;` in `com.hz.net.OutPut.run()` (the send thread exited early). Legacy jadx path.

## Build 12
- MIDP socket semantics: closing a stream does not close the connection; only `SocketConnection.close()` does.

## Build 11
- Network logging with `-Debug`: `SEND`/`RECV`, connections, EOF, read/write errors.
