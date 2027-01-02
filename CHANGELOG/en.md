# Changelog

[Tiếng Việt](vi.md) | [中文](zh.md) | [README](../README.en.md)

Entries are numbered by **commit count on the main branch** (PVTK_1, the current commit is 10). New changes are added line by line under "Commit 11 (in progress)"; when you ask for the commit, that section becomes commit 11 and new lines start a commit 12 section. "Build" numbers are the old internal numbering.

## Commit 11 (in progress)
- Fixed `combat/state` and `info/char` reporting `hpMax`, `mpMax` = 0 for the player and pet (now computed from attributes like the game does).
- Requested API additions: characters (slot, class, map), selected line and stage name, window size, manager via `exe --manager`, NPC menu, missions (progress, accept, submit, auto path), cross-map travel, confirm/cancel dialogs, HTTP error codes, why a session died, manager status/shutdown.
- Fix: a custom server IP only replaces the login server, not region server IPs (port 10010 error).
- `build-dist.ps1` also creates Setup.exe in `dist\` (`-NoSetup` to skip); the API needs no token by default (`auth=true` to require it); APIs to list and select characters, and opening a session accepts `character`.
- UI API (read texts, click, keys, close, screenshot), character info, status, missions, events; `combat/state` now reports `enemy`.
- All data lives in `userdata` next to the exe/jar (script runs: the project's `userdata`); `.pvtk` is no longer used, old data is copied once.
- APIs to ping the game server, list game servers and select one; opening a session accepts `server`, `account`, `password`, `line` to log in and enter the chosen server.

## Commit 10 (`0ad900b`: build-dist zip retry)
- `build-dist.ps1` retries zipping up to 8 times when a file is locked by another program.

## Commit 9 (v35.6.0)
- Version `35.6.0`, download links updated.
- Session manager (`run-bytecode.ps1 -Manager`): launch several game instances with a given server and account, each with its own ID, controlled individually or together; added `/api/login/start`.
- Combat API: battle state, skills, attack, skill/item use, escape, auto fight (`/api/combat/...`, `GameApi.combat()`).
- Character control API: movement, open bag, equip/unequip/use/sell items, NPCs (`/api/game/...` and `GameApi` for plugins); see `docs/API.md`.
- Added a local plugin API skeleton (login, accounts, movement, combat, farming, account raising), off by default; no features included. See `docs/API.md`.
- KNB, leaf and silver amounts (player panel, money bar, country screens) use dot thousands separators; 1 million and above is shortened like `1.23m`.
- Fixed vertical stripes on backgrounds/frames with HD images: pieces whose shorter side is 32px or less (including pieces cut from a larger sheet) are drawn from the original image (`-Dpvtk.hdtile`, 0 = off).
- If the server does not reply within 15 seconds (was 90–180): the "please wait" box closes, the game returns to the previous screen and "Server không phản hồi" is shown in the game's own message box; set the time (3–180 s, or the original behaviour) under **Option → Thời gian chờ server**; it applies immediately.

## Commit 8 (`59d5bcc`: README, download table)
- `README.md` has a download table for PVTK 1 (v35.5.0) and PVTK 2 (v1.4.0) at the top.

## Commit 7 (v35.5.0)
- New changelog scheme: numbered by commit, with new changes listed line by line under the section in progress.
- Synced `en.md` and `zh.md` with the new format; removed the redundant root `CHANGELOG.md`.
- READMEs (root, vi, en, zh) list all commands, adding `build-release.ps1` and `find_msg.py`; removed the `pvtk.waitguard`/`runguard`/`waitsecs` properties (not in the code).
- The app is named **Phong Vân Truyền Kỳ 1** (window title, dialogs, shortcuts, installer); the exe file is `PhongVanTruyenKy1.exe`.
- The app icon comes from `resources\icon.png` for the window, exe and Setup (`-Icon` overrides it; added `IcoMaker`).
- `build-release.ps1` creates `PhongVanTruyenKy1-Setup-Windows10-x64.exe` with Inno Setup 6.3+ (Windows 10 x64 or newer); the WiX path was removed.
- `run-bytecode.ps1` prefers HD images in `resources\hd\` and uses the normal image where there is no HD one; builds include HD images by default (`-NoHd` leaves them out).
- `.gitignore` excludes `release/**/*.exe`.
- Fixed washed-out buttons and frames: `Image.createImage(w, h)` creates a transparent image like the original Android version (it used to be filled white).
- The **Option** menu has **IP** (main IP, added IPs, Edit IP...), **Advanced** (F11, F12, open data folder) and **Info** (version, GitHub, update check); the **View** menu has font size and font. Removed the A-/A+ buttons.
- Update check based on release tags `pvtk1-vX.Y.Z`; the version number comes from the `VERSION` file.
- Added `scripts\publish-release.ps1` to upload new builds to GitHub Releases.
- Player data is stored in `userdata` next to the exe/jar (`-Dpvtk.home` overrides it); it is copied from `~/.pvtk` on first run. Running from source or from a read-only folder still uses `~/.pvtk`.
- Setup installs per user (`%LOCALAPPDATA%\Programs`) and never packages `userdata`; rebuilding keeps the `userdata` folders in `dist\`.
- Version `35.5.0`; `build-release.ps1` prints `SHA256.txt`, `publish-release.ps1` puts the SHA256 sums into the release notes.
- `build-release.ps1` finds Inno Setup through the registry (any drive) and accepts `-Iscc`.
- Builds replace normal images with their HD versions (no duplicates); `resources\` is untouched. Indexed images in `ani\` are kept so the game can still recolour them; `-KeepOriginal` restores the old behaviour.

## Commit 6 (`7fac128`: remove the release archive from the repository)
- `.gitignore` excludes `release/*.zip` and `release/**/*.zip`.

## Commit 5 (`8e4916a`: PVTK_1 release set, Builds 38 → 41)
- `scripts\build-release.ps1` creates a labeled release set (default `PVTK_1`) in `release\`: jar, exe (zip), Setup.exe (Inno Setup 6 or WiX), `SHA256.txt`; `-Tag` changes the label, `-Apk` includes the original APK, `-NoSetup` skips Setup.exe.
- **Option → Smaller/Larger/Default font size** and **A-/A+** buttons on the menu bar; more compact Option menu (11px text).
- **Option → Font...**: pick a system font or a `.ttf`/`.otf` file while running (saved in `~/.pvtk/font.properties`).
- Fixed blocky graphics: large scene buffers are drawn at high resolution (`pvtk.offrender`) before being scaled down; upscaling uses smooth interpolation.
- README lists all commands; reorganized the `fonts\` folder.
- Build 40 (the "please wait" dialog over 10 seconds, blocking the "operation error" Form, `guard.properties`): listed in the old changelog, but **the code is not in this commit**.

## Commit 4 (`c51a030`: Build 37)
- `scripts\apply-hd.ps1` replaces the original PNGs in `resources\` with HD versions (preview, `-Run` to apply, automatic backup).
- The shim reads HD PNGs through a marker chunk and keeps the old logical size (added `HdApply`, `HdMark`).

## Commit 3 (`27f7b8f`: Build 36)
- HD images are stored in `resources\hd\` (previously `%USERPROFILE%\.pvtk\hd\out`); old images are imported automatically.
- `extract-apk.ps1` does not delete `hd\`; `build-dist.ps1` packages HD images with the resources.

## Commit 2 (`ebb0ec2`: Builds 25 → 35)
- Split documentation: `README`, `docs\` and changelog per language (vi, en, zh).
- Server selection: main (`123.30.142.219`) or a custom IP under **Option → IP server** / **Edit IP...**; saved in `~/.pvtk/server.properties`, preset with `-Dpvtk.server`.
- True-resolution rendering (`-Render`): sharp vector text, smooth shapes.
- AI HD images: `-HdDump` exports images, `upscale-assets.ps1` upscales them with Real-ESRGAN (`-FromResources` exports PNGs without playing); high-quality downscaling; `-NoHd` turns it off.
- Custom fonts: `-Font`, `-FontFile` (can be packaged into the exe/jar), `-FontMin`; missing glyphs fall back to a system font.
- Defaults to 480x720, `-Scale 1`; the window fits the screen; added `-Scale auto`.
- Moved the `.ps1` files into `scripts\`.

## Commit 1 (`6ee22e6`: v35.0.0.261217, Builds 11 → 24)
- Java2D/Swing shim replacing `javax.microedition.*` and `com.lori.*`, running the original bytecode (dex → jar with enjarify or dex2jar) instead of jadx source; added `-Diag`.
- Networking: `SEND`/`RECV` logs with `-Debug`; MIDP socket semantics (closing a stream keeps the connection); fixed the send thread exiting early on the old jadx path.
- Fixed corrupted images and character animations (`GameLoader` makes `skip` skip the full byte count); `drawRegion` clips out-of-image regions like Android.
- Bad images are logged, saved to `~/.pvtk/badimg`, and stray headers are skipped; repeated stack traces are printed once.
- Sharper text: automatic font size by resolution, `-FontScale`, bicubic/bilinear interpolation.
- Project consolidated into one folder: `extract-apk.ps1`, `cleanup.ps1`, `build-dist.ps1` (standalone JAR + EXE, `crash.log` and an error dialog).
- The repository holds no game data (empty folders with notes); build locally, then `gh release create`; added VS Code settings.
