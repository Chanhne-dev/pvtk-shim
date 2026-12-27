# Changelog

[Tiếng Việt](vi.md) | [中文](zh.md) | [README](../README.en.md)

Versions use internal build numbers (11 to 62).

## Latest
- Build 62: build artifacts are now named **PVTK 2** version 1.2.0 (`dist\PVTK-2-1.2.0.jar`, `dist\PVTK 2\PVTK 2.exe`, `dist\PVTK-2-1.2.0-windows.zip`); the "PvtkShim"/"pvtk-shim" name is gone from the project. `build-dist.ps1 -Setup` also builds `PVTK-2-1.2.0-setup.exe` (Inno Setup 6, or WiX 3). Zipping retries up to 8 times when Windows/antivirus holds a file (the `jrt-fs.jar ... being used by another process` error).
- Build 61: fixes the freeze after entering the server (`NoClassDefFoundError: org/json/JSONException` in `GameWorld.doGetIsOpen`): Android ships `org.json`, desktop JDKs do not, so a compact `org.json` (JSONObject/JSONArray/JSONException) was added under `src/compat`, compiled only when the game's `classes.jar` lacks it.
- Build 60: added `run-bytecode.ps1 -DeviceId <id>` (`-Dpvtk.deviceid`) to send the device ID of the phone the token came from; default stays machine-generated.
- Build 59: the game window and login dialog are titled **Phong Vân Truyền Kỳ 2** and use `data\icon.png` as icon (looked up via `-Dpvtk.icon`, `icon.png` inside the jar, `data\icon.png`); `build-dist.ps1` bundles it in the jar and builds `icon.ico` for the exe. Optional scripts (`cleanup`, `build-release`, `upscale-assets`, `apply-hd`) moved to `scripts-extra\`, which is git-ignored.
- Build 58: fixes the empty login menu and many missing sprites/animations: PVTK2 reads resources through `PipActivity.getClassLoader().getResourceAsStream("assets/...")`, while the script puts the `assets` contents directly into `resources\`. `GameLoader` now also loads `PipActivity` and retries the path without the `assets/` prefix.
- Build 57: diagnostics for the empty login menu: logs `THIEU TAI NGUYEN: <path>` when the game reads a missing resource; new `run-bytecode.ps1 -ExLog` writes every exception (including ones the game swallows) to `bytecode\exceptions.log`.
- Build 56: default game frame 320×568 (9:16 like the Android build; the old 480×720 left black bars around the 320 px background), `run-bytecode` defaults to `-Scale 1.5`. A pasted token is stripped of whitespace/newlines and rejected with `E_BAD_TOKEN` if over 1000 chars; after accepting a token a notice says to press the game's Login button again (the game only checks the token on the next press).
- Build 55: login popup is now **Account + Password** only (Facebook/Google removed); failures show `Error <code>: <cause>` (E_EMPTY_USER, E_EMPTY_PASS, E_NO_API, E_EMPTY_TOKEN, E_BAD_TOKEN). The **Paste access token** link still works. The SDK auth API (HTTPS to id.cmn.vn / apisdk.cmn.vn) is unknown, so the Login button returns `E_NO_API` (class `CmnAuth`, to be written once the API is known).
- Build 54: the PVTK2 main server is `103.68.254.52` (game port 30000, HTTP login 8079; test server `123.30.133.164`), replacing the PVTK1 IP (`123.30.142.219`) in Option → IP server. Main mode still keeps the address the game itself uses.
- Build 53: SDK-style login dialog (Account / Facebook / Google) when the game calls `CMNManager.Login`; the desktop build cannot reach the auth server, so you paste an access token (taken from the Android build), saved in `~/.pvtk2/login.properties` or preset with `-Dpvtk.token=...`. `getToken()`/`isLogin()` now return real results; Logout/Switch account clear the token. Payment shows "Tính năng chưa khả dụng".
- Build 52: the user data folder changes from `~/.pvtk` to `~/.pvtk2` (`C:\Users\<name>\.pvtk2`): RMS, fs, font/server/guard.properties, screenshots, badimg, crash.log, hd. Old data in `.pvtk` is not migrated; rename the folder to keep it.
- Build 51: fixes the game quitting on its own: the game's `Tool.isEmulator()` sees `java.applet.Applet` (present on desktop JDKs), treats the host as an emulator and exits (stage 99). `GameLoader` now hides that class from the game.
- Build 50: deeper diagnostics: samples the game thread stack every 1 ms and prints pending `Control` objects to find what pushes stage 2 to 99.
- Build 49: diagnostics for the game quitting on its own: logs every `GameCanvas.gStage` change (99 = game quits itself) and prints the call stack when the game calls `notifyDestroyed()`.
- Build 48: `extract-apk.ps1` now extracts the images inside `assets\` recursively (before, the `ani`, `common`, `logo`... folders came out empty) and uses the original APK in place; no more `data\pvtk.apk` copy; without `-Apk` it uses the first `.apk` in `data\`.
- Build 47: `extract-apk.ps1` warns when the APK has no game images (0 .png files) and lists the APK's top-level folders; `.gitignore` adds `release/`, `*.apks`, `*.xapk`, `*.aab`, `*.obb`, `*.so`, `.pvtk/`, `run.log`, `crash.log`.
- Build 46: support for PVTK2's new classes: empty `android.content.Context`/`android.app.Activity`, `PipActivity.context/cmnManager/disWidth/disHeight`, and a fake `CMNManager` (the Android login/payment SDK is not supported, calls are only logged).
- Build 45: patches enjarify (`scripts\patch-enjarify.ps1`, run automatically by `extract-apk.ps1`): `const-class` of primitive types (emitted by D8 for `new byte[h][w]`) becomes `getstatic Wrapper.TYPE`, fixing the 36 failing PVTK2 classes (`Escort`, `Model`, `GameMap`...). Prints only failing class names instead of full tracebacks.
- Build 44: `extract-apk.ps1` supports multi-dex APKs (`classes2.dex`...: PVTK2 keeps the game in secondary dex files); fixes the `resources\` cleanup that was skipped because the `|` sat inside a comment.
- Build 43: the MIDlet class is read from `resources\jad.properties` (`-MIDlet` overrides); lists the MIDlet classes found in `classes.jar` on mismatch; exe/jar accept `-Dpvtk.midlet`.
- Build 42: fixes the compile error for APKs without `CameraListener/GameListener/GooglePayListener` (PVTK2): compat classes in `src\compat\java`, added by the scripts only when `classes.jar` lacks them.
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
- Packaging: `scripts\build-dist.ps1` builds `pvtk.jar` and `PVTK 2.exe` with all game code and assets bundled. `Main` writes `%USERPROFILE%\.pvtk\crash.log` and shows a dialog when data is missing.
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
