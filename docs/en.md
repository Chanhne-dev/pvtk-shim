# PVTK 2: English documentation

[Tiếng Việt](vi.md) | [中文](zh.md) | [README](../README.en.md) | [Changelog](../CHANGELOG/en.md)

## 1. Overview
Runs the game WorldOL (MIDlet `com.hz.GameMIDlet`) on Java desktop. The original bytecode from the APK (`classes.dex` converted to a jar with enjarify) runs on a Java2D/Swing "shim" that replaces `javax.microedition.*` and `com.lori.*`.

## 2. Prerequisites
The repo contains no game code or assets. The folders `data\`, `resources\`, `bytecode\` and `tools\` are empty (README only). You need:
1. A valid `pvtk.apk` of WorldOL (bring your own).
2. JDK 17+ (javac, jar, jpackage) on PATH.
3. Python 3 (for enjarify) and git or network access (enjarify is downloaded on first use).
4. Windows PowerShell.

## 3. Steps
1. Extract: `.\scripts\extract-apk.ps1 -Apk "C:\path\to\pvtk.apk"` creates `data\`, `resources\`, `bytecode\classes.jar`.
2. Test run: `.\scripts\run-bytecode.ps1 -Width 480 -Height 720 -Scale 1`
   - `-Debug`: write a log to `bytecode\run.log`.
   - `-FontScale 1.1`: adjust font size (1 = original size).
   - `-NoVerify`: use if you hit a `VerifyError`.
   - `-Diag`: dump the exception table of `GameView.drawFragmentBox`.
3. Package: `.\scripts\build-dist.ps1 -Version 1.4.0` produces `dist\PVTK-2-1.4.0.jar` (`java -jar PVTK-2-1.4.0.jar`), `dist\PVTK 2\PVTK 2.exe` and `dist\PVTK-2-1.4.0-windows.zip`. The JAR/EXE bundle ALL game code and assets and run standalone.
4. Release (built locally, no automatic GitHub build): commit and push `main` first, then
   `gh release create v1.4.0 dist\PVTK-2-1.4.0.jar dist\PVTK-2-1.4.0-windows.zip --title "v1.4.0" --target PVTK_2`
   A Release contains the game's code and assets, so use `--draft`/private unless you have distribution rights.
5. Clean old folders: `.\scripts-extra\cleanup.ps1` (dry run), then `.\scripts-extra\cleanup.ps1 -Run`.

EXE startup errors are written to `%USERPROFILE%\.pvtk2\crash.log`.

## 4. Keys
| Keyboard | J2ME |
|---|---|
| Arrow keys | UP/DOWN/LEFT/RIGHT (-1..-4) |
| Enter | FIRE (-5) |
| F1 | Left soft key (-6) |
| F2 or Esc | Right soft key (-7) |
| Backspace or F3 | Clear (-8) |
| 0-9, numpad, `*`, `#` | Number keys |
| Other letters | Character code |

Mouse = touch screen. F12 = dump all thread stacks (diagnostics).

## 5. Configuration (`-D`)
| Property | Meaning |
|---|---|
| `pvtk.width`, `pvtk.height` | Logical screen size (default 480x720; 540x960 also works) |
| `pvtk.scale` | Window zoom; `auto` = largest that fits the screen. Values larger than the screen are clamped (disable: `-Dpvtk.fit=false`) |
| `pvtk.smooth=true` | Smooth upscaling |
| `pvtk.fontscale` | Font factor (default: automatic by resolution) |
| `pvtk.font` | Font name (default Dialog; use "Microsoft YaHei" for Chinese text) |
| `pvtk.loader=false` | Disable `GameLoader` (the `skip` fix) |
| `pvtk.dedup=false` | Disable duplicate stack-trace folding |

## 5b. Server selection
Hidden by default. Open the **Option** menu at the top of the game window:
- **Option → IP server**: shows the list to choose from: *Main server (103.68.254.52)* (fixed) or a saved custom IP.
- **Option → Edit IP...**: **Add...** (type `IP` or `IP:port`) or **Delete** a custom IP. The main server cannot be deleted.
- **Option → Smaller/Larger/Default font** and the **A-/A+** buttons (percentage in the middle) on the menu bar change font size at runtime, 5% per step (50%–250%).
- **Option → Font...**: pick a system font or **Choose .ttf/.otf file...**, with preview. Saved in `~/.pvtk2/font.properties`. Some game screens cache their layout, so reopen the screen to fully apply.
- **Option → "Hãy đợi..." dialog** / **"Vận hành lỗi" error** (check boxes, ON by default): see Build 40. Waiting for the server longer than `-Dpvtk.waitsecs` seconds (default 10) shows "Tính năng chưa khả dụng" and stops waiting; the game loop's "Vận hành lỗi" form is not shown, a notice appears and the previous screen stays. Hard off: `-Dpvtk.waitguard=false`, `-Dpvtk.runguard=false`. Saved in `~/.pvtk2/guard.properties`.
- Main server keeps the address the game itself uses. A custom IP redirects every socket connection to it; the port is replaced only if the entry has one and the game is connecting to port 30000.
- Applies to NEW connections: after changing, go back to the login screen or restart the game. Saved in `~/.pvtk2/server.properties`; presettable with `-Dpvtk.server=IP[:port]`.

## 5c. Sharp text and icons (true-resolution rendering + AI)
- **Text**: by default the game is drawn at the window's real resolution (`pvtk.render` = `-Scale` rounded up; e.g. `-Scale 1.5` renders at 2x then downsamples). Text uses vector fonts, so it is very sharp. Manual override: `-Render 1..4`. Images without an HD version are smoothly interpolated (disable: `-Dpvtk.imgsmooth=false`).
- **Icons/images with AI (Real-ESRGAN)**: game images are small bitmaps, so they need AI upscaling. Run it on your machine (needs a Vulkan-capable GPU):
  0. (Optional, no gameplay needed) `.\scripts-extra\upscale-assets.ps1 -FromResources` exports every `.png` under `resources\` to `hd\src` (run `scripts\run-bytecode.ps1` once first). Images inside `.pd` packs can only be exported in step 1.
  1. `.\scripts\run-bytecode.ps1 -HdDump`, then play and visit many screens: every decoded game image is exported to `%USERPROFILE%\.pvtk2\hd\src`.
  2. `.\scripts-extra\upscale-assets.ps1` downloads Real-ESRGAN (model `realesrgan-x4plus-anime`, x4) and upscales new images into `resources\hd\` (next to the other assets; old HD images from `%USERPROFILE%\.pvtk2\hd\out` are imported automatically). Re-runnable, only new images are processed (`-Force` to redo).
  3. `.\scripts\run-bytecode.ps1 -Scale 1.5`: the game uses the HD images automatically (disable: `-NoHd`).
  4. `.\scripts\build-dist.ps1`: bundles the HD images into `pvtk.jar` / `PVTK 2.exe` (`-HdDir` for another folder).
- **Replace the original PNGs with the HD versions** (no parallel copies): `.\scripts-extra\apply-hd.ps1` previews, `.\scripts-extra\apply-hd.ps1 -Run` applies (originals are backed up to `data\resources-backup`). The game still sees the old logical size; the shim divides and draws it sharply. Only loose `.png` files are replaced; images inside `.pd` packs keep using `resources\hd\`.
- Why the game looks less sharp than the HD files: the game draws icons at a small logical size (about 40-50px). At `-Scale 1` the window has only that many pixels, so the HD image is shrunk back. To see HD detail you need more pixels: `-Scale 1.5` or `-Scale 2` (larger window). Since Build 33, HD images are downscaled with a high-quality filter (no more jaggies/dark fringes).
- Only images that were exported have an HD version; images not seen while playing will not. Text drawn with fonts stays vector and needs no AI.

## 5d. Changing the font
Applies to ALL text drawn by the game with fonts (text baked into images is unchanged).
- System font: `.\scripts\run-bytecode.ps1 -Font "Segoe UI"` (or `-Dpvtk.font`).
- Font file: `.\scripts\run-bytecode.ps1 -FontFile "C:\fonts\BeVietnamPro-Regular.ttf"` (.ttf/.otf, takes priority over `-Font`).
- Bundle into the exe/jar: `.\scripts\build-dist.ps1 -FontFile "C:\fonts\BeVietnamPro-Regular.ttf"` (or place `resources\fonts\game.ttf`).
- Characters missing from the font (e.g. ◄ ► in the "Máy chủ" box) are drawn with a system font instead of showing boxes.
- Small text is hard to read (especially with condensed fonts): `-FontMin 15` sets a minimum size, or raise `-FontScale 1.15`.
- The font must contain Vietnamese glyphs (ă â ê ô ơ ư đ and tone marks), otherwise boxes appear (a warning is logged). Wider/narrower fonts shift the layout; fine-tune with `-FontScale`.
- Blocky graphics came from the game drawing the scene into a 320x480 buffer and then zooming it: this buffer is now drawn at high resolution according to `pvtk.offrender` (default follows window size; `-Dpvtk.offrender=1` disables it if it is too slow).

## 6. Saved data
`~/.pvtk2/rms` (RecordStore), `~/.pvtk2/fs` (FileConnection), `~/.pvtk2/screenshots`, `~/.pvtk2/badimg`, `~/.pvtk2/crash.log`.

## 7. Known limits
- Not supported: audio (`javax.microedition.media`), SMS, camera, PIM, ads, payments.
- HTTP does not follow redirects automatically (MIDP behavior).
- `setColor(int)` treats alpha = 0 as opaque (MIDP behavior).
- `Graphics.drawZoomImage` is an extension of the Android build; here it draws at (0,0) of the current coordinate system.

## 8. Diagnostics
- Use `-Debug` and read `bytecode\run.log`: key/mouse events, network connections, missing images.
- Press F12 while the game runs to see where threads are waiting.
- Logs contain the account name (in hex) and server addresses. Do not share them publicly.
- Bad images are saved to `~/.pvtk2/badimg`.
