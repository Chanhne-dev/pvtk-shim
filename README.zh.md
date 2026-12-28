# PVTK 2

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
.\scripts\build-dist.ps1 -Version 1.4.0
```
打包结果位于 `dist\`（`pvtk.jar`、`PVTK 2.exe`）。

详见 [docs/zh.md](docs/zh.md)。

## 命令列表

所有命令都在 `pvtk_2` 根目录下运行。

### 脚本（`scripts\`）

| 命令 | 参数 | 用途 |
|---|---|---|
| `.\scripts\extract-apk.ps1` | `-Apk` APK 文件 · `-Old` 旧目录 · `-Enjarify` 路径 · `-SkipJar` 跳过 dex→jar · `-Force` | 从 APK 解包（`data\`、`resources\`、`bytecode\classes.jar`） |
| `.\scripts\run-bytecode.ps1` | `-Width -Height -Scale`（数字或 `auto`）· `-Render` · `-FontScale -FontMin -Font -FontFile` · `-HdDump -NoHd -HdDir` · `-Debug -Diag -NoVerify -Reconvert` · `-Dest -Dex -Dex2Jar -Enjarify` | 用原始字节码运行游戏 |
| `.\scripts\build-dist.ps1` | `-Version` · `-JarOnly` · `-Setup` · `-Console` · `-Width -Height -Scale -Render` · `-FontScale -FontMin -Font -FontFile` · `-HdDir` | 打包 `dist\PVTK-2-1.4.0.jar` 和 `PVTK 2.exe`（内含全部数据） |
| `.\scripts-extra\upscale-assets.ps1` | `-FromResources -Resources` 导出 PNG · `-Model -Factor -Tool` · `-HdDir -OutDir` · `-Force` | 导出 PNG，用 AI（Real-ESRGAN）放大到 `resources\hd\` |
| `.\scripts-extra\apply-hd.ps1` | `-Run` · `-NoBackup` · `-Resources -HdDir -Backup` | 用 HD 版本替换 `resources\` 中的原始 PNG（预览，`-Run` 执行） |
| `.\scripts-extra\cleanup.ps1` | `-Root` · `-Run` | 列出/删除旧目录（回收站） |

### 示例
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

### Java 参数（`-D`，直接运行 `java` 时使用）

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

### Git 与 Release
```powershell
git add .
git commit -m "message"
git branch -M main
git remote add origin https://github.com/Chanhne-dev/pvtk_2.git
git push -u origin main
gh release create v1.4.0 dist\PVTK-2-1.4.0.jar dist\PVTK-2-1.4.0-windows.zip --title "v1.4.0" --notes "Shim JAR + EXE" --target PVTK_2
```

### 游戏内菜单

**Option → IP server** 选择主服务器 (103.68.254.52) 或自定义 IP · **Option → Edit IP...** 添加/删除 IP · **Option → 缩小/放大字号**、**字体...**（或菜单栏 **A-/A+** 按钮）· **F12** 打印线程状态。

#### 发布（构建 41）
`.\scripts-extra\build-release.ps1` 生成 `release\PVTK_1\`，包含 `PVTK_1.jar`、`PVTK_1-win64.zip`（exe）、`PVTK_1-Setup.exe`（需 Inno Setup 6 或 WiX）和 `SHA256.txt`；`-Tag PVTK_2` 更改标签，`-Apk file.apk` 附带游戏原始 APK（移植版是 Java Swing，没有独立 APK），`-NoSetup` 跳过 Setup.exe。
