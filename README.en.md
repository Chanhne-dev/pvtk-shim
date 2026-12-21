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
Packaged output goes to `dist\` (`pvtk.jar`, `PvtkShim.exe`).

See [docs/en.md](docs/en.md) for details.
