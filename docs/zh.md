# PVTK 2：中文文档

[Tiếng Việt](vi.md) | [English](en.md) | [README](../README.zh.md) | [更新日志](../CHANGELOG/zh.md)

## 1. 简介
在 Java 桌面上运行游戏 WorldOL（MIDlet `com.hz.GameMIDlet`）。APK 中的原始字节码（用 enjarify 将 `classes.dex` 转为 jar）运行在 Java2D/Swing 兼容层（shim）之上，该层替代 `javax.microedition.*` 和 `com.lori.*`。

## 2. 准备工作
本仓库不包含游戏代码和资源。`data\`、`resources\`、`bytecode\`、`tools\` 目录为空（仅有说明文件）。你需要：
1. 自备合法的 WorldOL `pvtk.apk`。
2. JDK 17+（javac、jar、jpackage），并加入 PATH。
3. Python 3（用于 enjarify）以及 git 或网络（首次使用时自动下载 enjarify）。
4. Windows PowerShell。

## 3. 步骤
1. 解包：`.\scripts\extract-apk.ps1 -Apk "C:\path\to\pvtk.apk"`，生成 `data\`、`resources\`、`bytecode\classes.jar`。
2. 试运行：`.\scripts\run-bytecode.ps1 -Width 480 -Height 720 -Scale 1`
   - `-Debug`：日志写入 `bytecode\run.log`。
   - `-FontScale 1.1`：调整字号（1 为原始大小）。
   - `-NoVerify`：遇到 `VerifyError` 时使用。
   - `-Diag`：输出 `GameView.drawFragmentBox` 的异常表。
3. 打包：`.\scripts\build-dist.ps1 -Version 1.4.0`，生成 `dist\PVTK-2-1.4.0.jar`（`java -jar PVTK-2-1.4.0.jar`）、`dist\PVTK 2\PVTK 2.exe` 和 `dist\PVTK-2-1.4.0-windows.zip`。JAR/EXE 内含全部游戏代码和资源，可独立运行。
4. 发布（在本机构建，不在 GitHub 自动构建）：先提交并推送 `main`，然后执行
   `gh release create v1.4.0 dist\PVTK-2-1.4.0.jar dist\PVTK-2-1.4.0-windows.zip --title "v1.4.0" --target PVTK_2`
   Release 包含游戏的代码和资源；若无发行权，请使用 `--draft` 或保持私有。
5. 清理旧目录：先 `.\scripts-extra\cleanup.ps1`（预览），再 `.\scripts-extra\cleanup.ps1 -Run`。

EXE 启动错误会写入 `%USERPROFILE%\.pvtk2\crash.log`。

## 4. 按键
| 键盘 | J2ME |
|---|---|
| 方向键 | UP/DOWN/LEFT/RIGHT (-1..-4) |
| Enter | FIRE (-5) |
| F1 | 左软键 (-6) |
| F2 或 Esc | 右软键 (-7) |
| Backspace 或 F3 | Clear (-8) |
| 0-9、小键盘、`*`、`#` | 数字键 |
| 其他字母 | 字符码 |

鼠标 = 触屏。F12 = 打印所有线程堆栈（诊断用）。

## 5. 配置（`-D`）
| 参数 | 含义 |
|---|---|
| `pvtk.width`、`pvtk.height` | 逻辑屏幕尺寸（默认 480x720；也可用 540x960） |
| `pvtk.scale` | 窗口缩放；`auto` = 屏幕能容纳的最大值。超出屏幕的值会被自动限制（关闭：`-Dpvtk.fit=false`） |
| `pvtk.smooth=true` | 平滑放大 |
| `pvtk.fontscale` | 字体系数（默认按分辨率自动） |
| `pvtk.font` | 字体名称（默认 Dialog；中文建议 "Microsoft YaHei"） |
| `pvtk.loader=false` | 关闭 `GameLoader`（`skip` 修复） |
| `pvtk.dedup=false` | 关闭重复堆栈折叠 |

## 5b. 选择服务器
默认隐藏。打开游戏窗口顶部的 **Option** 菜单：
- **Option → IP server**：显示可选列表：*主服务器 (103.68.254.52)*（固定）或已保存的自定义 IP。
- **Option → Edit IP...**：**Thêm...**（添加，输入 `IP` 或 `IP:端口`）或 **Xoá**（删除）自定义 IP。主服务器不可删除。
- **Option → 缩小/放大/默认字号** 及菜单栏 **A-/A+** 按钮（中间显示百分比）可运行时调整字号，每步 5%（50%–250%）。
- **Option → 字体...**：选择系统字体或 **选择 .ttf/.otf 文件...**，带预览。保存于 `~/.pvtk2/font.properties`。部分游戏界面会缓存布局，需重新打开界面才能完全生效。
- **Option → "Hãy đợi..." 对话框** / **"Vận hành lỗi" 错误**（复选框，默认开启）：见构建 40。等待服务器超过 `-Dpvtk.waitsecs` 秒（默认 10）时提示 "Tính năng chưa khả dụng" 并退出等待；游戏循环的 "Vận hành lỗi" 表单不再显示，只弹出提示并停留在上一个界面。强制关闭：`-Dpvtk.waitguard=false`、`-Dpvtk.runguard=false`。保存于 `~/.pvtk2/guard.properties`。
- 主服务器保持游戏自身使用的地址。自定义 IP：游戏所有 socket 连接转到该 IP；仅当条目带端口且游戏连接 30000 端口时才替换端口。
- 仅对新连接生效：修改后请返回登录界面或重启游戏。保存在 `~/.pvtk2/server.properties`，可用 `-Dpvtk.server=IP[:端口]` 预设。

## 5c. 清晰的文字和图标（真实分辨率渲染 + AI）
- **文字**：默认按窗口的真实分辨率绘制（`pvtk.render` = `-Scale` 向上取整；例如 `-Scale 1.5` 先按 2 倍渲染再缩小）。文字使用矢量字体，非常清晰。手动指定：`-Render 1..4`。没有 HD 版本的图片会被平滑插值（关闭：`-Dpvtk.imgsmooth=false`）。
- **用 AI（Real-ESRGAN）处理图标/图片**：游戏图片是小尺寸位图，需要 AI 放大。在你自己的电脑上运行（需支持 Vulkan 的 GPU）：
  0.（可选，无需进游戏）`.\scripts-extra\upscale-assets.ps1 -FromResources` 把 `resources\` 下所有 `.png` 导出到 `hd\src`（需先运行一次 `scripts\run-bytecode.ps1`）。`.pd` 包内的图片只能在第 1 步导出。
  1. `.\scripts\run-bytecode.ps1 -HdDump`，然后进入游戏并浏览多个界面：每张解码出的游戏图片都会导出到 `%USERPROFILE%\.pvtk2\hd\src`。
  2. `.\scripts-extra\upscale-assets.ps1` 自动下载 Real-ESRGAN（模型 `realesrgan-x4plus-anime`，4 倍），把新图片放大到 `resources\hd\`（与其他资源同目录；旧的 `%USERPROFILE%\.pvtk2\hd\out` 中的 HD 图会自动导入）。可重复运行，只处理新图片（`-Force` 重做）。
  3. `.\scripts\run-bytecode.ps1 -Scale 1.5`：游戏会自动使用 HD 图片（关闭：`-NoHd`）。
  4. `.\scripts\build-dist.ps1`：把 HD 图片打包进 `pvtk.jar` / `PVTK 2.exe`（`-HdDir` 指定其他目录）。
- **用 HD 版本直接替换原始 PNG**（不再并存）：`.\scripts-extra\apply-hd.ps1` 预览，`.\scripts-extra\apply-hd.ps1 -Run` 执行（原图备份到 `data\resources-backup`）。游戏仍看到原来的逻辑尺寸，shim 自动换算并清晰绘制。仅替换独立的 `.png` 文件；`.pd` 包内的图片仍使用 `resources\hd\`。
- 为什么进游戏后不如 HD 文件清晰：游戏以较小的逻辑尺寸（约 40-50px）绘制图标。`-Scale 1` 时窗口只有这么多像素，HD 图会被缩回去。要看到 HD 细节需要更多像素：`-Scale 1.5` 或 `-Scale 2`（窗口更大）。自构建 33 起，HD 图使用高质量滤波缩小（不再有锯齿/黑边）。
- 只有导出过的图片才有 HD 版本；游戏中没出现过的图片没有。用字体绘制的文字保持矢量，不需要 AI。

## 5d. 更换字体
对游戏中用字体绘制的所有文字生效（图片里的文字不变）。
- 系统字体：`.\scripts\run-bytecode.ps1 -Font "Microsoft YaHei"`（或 `-Dpvtk.font`）。
- 字体文件：`.\scripts\run-bytecode.ps1 -FontFile "C:\fonts\BeVietnamPro-Regular.ttf"`（.ttf/.otf，优先于 `-Font`）。
- 打包进 exe/jar：`.\scripts\build-dist.ps1 -FontFile "C:\fonts\BeVietnamPro-Regular.ttf"`（或预先放置 `resources\fonts\game.ttf`）。
- 字体中缺失的字符（如“Máy chủ”框中的 ◄ ►）会自动改用系统字体绘制，不再显示方框。
- 小字难以阅读（尤其是窄体字体）：用 `-FontMin 15` 设置最小字号，或提高 `-FontScale 1.15`。
- 字体必须包含越南语字形（ă â ê ô ơ ư đ 及声调符号），否则会显示方框（日志有警告）。字体宽窄不同会使布局偏移，可用 `-FontScale` 微调。
- 画面马赛克源于游戏先把场景画到 320x480 缓冲区再放大：现在该缓冲区按 `pvtk.offrender` 以高分辨率绘制（默认随窗口大小；太慢时可用 `-Dpvtk.offrender=1` 关闭）。

## 6. 保存的数据
`~/.pvtk2/rms`（RecordStore）、`~/.pvtk2/fs`（FileConnection）、`~/.pvtk2/screenshots`、`~/.pvtk2/badimg`、`~/.pvtk2/crash.log`。

## 7. 已知限制
- 不支持：音频（`javax.microedition.media`）、短信、摄像头、PIM、广告、支付。
- HTTP 不自动跟随重定向（符合 MIDP 规范）。
- `setColor(int)` 将 alpha = 0 视为不透明（符合 MIDP 规范）。
- `Graphics.drawZoomImage` 是 Android 版的扩展函数；此处在当前坐标系的 (0,0) 处绘制。

## 8. 诊断
- 使用 `-Debug` 并查看 `bytecode\run.log`：按键/鼠标事件、网络连接、缺失图片。
- 游戏运行时按 F12，查看线程在等待什么。
- 日志含账号名（十六进制）和服务器地址，请勿公开分享。
- 损坏的图片保存在 `~/.pvtk2/badimg`。
