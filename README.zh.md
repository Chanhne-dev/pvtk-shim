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
打包结果位于 `dist\`（`pvtk.jar`、`PhongVanTruyenKy1.exe`）。

详见 [docs/zh.md](docs/zh.md)。

## 命令列表

所有命令都在 `pvtk-shim` 根目录下运行。

### 脚本（`scripts\`）

| 命令 | 参数 | 用途 |
|---|---|---|
| `.\scripts\extract-apk.ps1` | `-Apk` APK 文件 · `-Old` 旧目录 · `-Enjarify` 路径 · `-SkipJar` 跳过 dex→jar · `-Force` | 从 APK 解包（`data\`、`resources\`、`bytecode\classes.jar`） |
| `.\scripts\run-bytecode.ps1` | `-Width -Height -Scale`（数字或 `auto`）· `-Render` · `-FontScale -FontMin -Font -FontFile` · `-HdDump -NoHd -HdDir` · `-Icon` · `-Debug -Diag -NoVerify -Reconvert` · `-Dest -Dex -Dex2Jar -Enjarify` | 用原始字节码运行游戏 |
| `.\scripts\build-dist.ps1` | `-Version` · `-JarOnly` · `-Console` · `-Width -Height -Scale -Render` · `-FontScale -FontMin -Font -FontFile` · `-HdDir -NoHd` `-KeepOriginal -Icon` `-NoSetup` `-Iscc` | 打包 `dist\pvtk.jar` 和 `PhongVanTruyenKy1.exe`（内含全部数据） |
| `.\scripts\upscale-assets.ps1` | `-FromResources -Resources` 导出 PNG · `-Model -Factor -Tool` · `-HdDir -OutDir` · `-Force` | 导出 PNG，用 AI（Real-ESRGAN）放大到 `resources\hd\` |
| `.\scripts\apply-hd.ps1` | `-Run` · `-NoBackup` · `-Resources -HdDir -Backup` | 用 HD 版本替换 `resources\` 中的原始 PNG（预览，`-Run` 执行） |
| `.\scripts\cleanup.ps1` | `-Root` · `-Run` | 列出/删除旧目录（回收站） |
| `.\scripts\build-release.ps1` | `-Tag` · `-Apk` · `-NoSetup` · `-Iscc` · `-NoHd` `-KeepOriginal -Icon` · `-Width -Height -Scale -Render` · `-FontScale -FontMin -Font -FontFile` | 生成发布包 `release\<Tag>\`（jar、zip、Setup.exe、SHA256） |
| `.\scripts\publish-release.ps1` | `-Publish` · `-Notes` · `-Iscc` · `-NoHd` | 将 `VERSION` 对应版本上传到 GitHub Releases（标签 `pvtk1-v…`，默认草稿） |
| `python find_msg.py` | `<classes.jar>` · `[代码...]`（默认 14001–14009） | 查找使用消息代码的游戏方法，写入 `find_msg_out.txt` |

> **注意：** `cleanup.ps1 -Run` 会把 `-Root`（默认 `F:\source-code\Java`）中除 `pvtk-shim` 和 `Java.rar` 外的所有内容移入回收站。请务必先预览。

### 示例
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

### Java 参数（`-D`，直接运行 `java` 时使用）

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

### Git 与 Release
```powershell
git add .
git commit -m "message"
git branch -M main
git remote add origin https://github.com/Chanhne-dev/pvtk-shim.git
git push -u origin main
gh release create v1.0.0 dist\pvtk.jar dist\PhongVanTruyenKy1-win64.zip --title "v1.0.0" --notes "Shim JAR + EXE" --target main
# 发布 PVTK_1（草稿）
gh release create PVTK_1 (Get-ChildItem release\PVTK_1\*) --draft --title PVTK_1 --notes "PVTK_1" --target main
```

### 游戏内菜单

**Option → IP** 选择主 IP 或自定义 IP，**Edit IP...** 添加/删除 · **Option → Advanced**：输出界面树 (F11)、线程状态 (F12)、打开数据目录 · **Option → Info...**：版本、GitHub、检查更新 · **View**：放大/缩小/默认字号、**字体...**。

#### 发布（构建 41）
`.\scripts\build-release.ps1` 生成 `release\PVTK_1\`，包含 `PVTK_1.jar`、`PVTK_1-win64.zip`（exe）、`PhongVanTruyenKy1-Setup-Windows10-x64.exe`（需 Inno Setup 6.3+）和 `SHA256.txt`；`-Tag PVTK_2` 更改标签，`-Apk file.apk` 附带游戏原始 APK（移植版是 Java Swing，没有独立 APK），`-NoSetup` 跳过 Setup.exe。
