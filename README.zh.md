# pvtk-shim

[Tiếng Việt](README.vi.md) | [English](README.en.md) | [文档](docs/zh.md) | [更新日志](CHANGELOG/zh.md)

在 Java 桌面（Java2D/Swing）上运行源自 J2ME 的 Android 游戏 **WorldOL**。本项目运行 APK 中的原始字节码，仅替换 `javax.microedition.*` 兼容层。

> 本仓库**不包含**任何游戏代码或资源，请自备合法的 `pvtk.apk`。

## 准备工作
- 合法的 WorldOL `pvtk.apk`
- JDK 17 或更高版本
- Python 3 和 git（或网络连接）
- Windows PowerShell

## 快速开始
```powershell
.\scripts\extract-apk.ps1 -Apk "C:\path\to\pvtk.apk"
.\scripts\run-bytecode.ps1 -Width 480 -Height 720 -Scale 1
.\scripts\build-dist.ps1 -Version 1.0.0
```
打包结果位于 `dist\`（`pvtk.jar`、`PvtkShim.exe`）。

详见 [docs/zh.md](docs/zh.md)。
