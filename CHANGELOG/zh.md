# 更新日志

[Tiếng Việt](vi.md) | [English](en.md) | [README](../README.zh.md)

版本号使用内部构建编号（11 至 41）。

## 最新
- 构建 41：`scripts\build-release.ps1` 生成带标签的发布包（默认 `PVTK_1`）：jar、exe（zip）、Setup.exe、SHA256。
- 构建 40：**Option** 新增两项（默认开启）："Hãy đợi..." 等待超过 10 秒时提示 "Tính năng chưa khả dụng" 并退出等待；拦截 "Vận hành lỗi" 表单，提示 "Tính năng chưa khả dụng" 并保留上一个界面。保存于 `~/.pvtk/guard.properties`。
- 构建 39：Option 菜单更紧凑（11px 字体）；菜单栏新增 **A-/A+** 按钮及缩小/放大/默认字号项；**Option → 字体...** 可运行时选择系统字体或 .ttf/.otf 文件（保存于 `~/.pvtk/font.properties`）。
- 构建 38：修复画面模糊/马赛克：游戏的大场景缓冲区以高分辨率绘制（`pvtk.offrender`）再缩放到屏幕，放大使用平滑插值而非最近邻。README 列出全部命令。
- 构建 37：`scripts\apply-hd.ps1` 用 HD 版本直接替换 `resources\` 中的原始 PNG（预览，`-Run` 执行，自动备份）。shim 通过标记 chunk 识别 HD PNG 并保持原逻辑尺寸（新增 `HdApply`、`HdMark`）。
- 构建 36：放大后的 HD 图片保存在 `resources\hd\`（此前为 `%USERPROFILE%\.pvtk\hd\out`）；旧图片自动导入，`extract-apk.ps1` 保留 `hd\`，`build-dist.ps1` 与其他资源一起打包。
- 构建 35：目录整理：`CHANGELOG/` 存放更新日志，`scripts/` 存放 `.ps1` 脚本（在仓库根目录运行：`.\scripts\run-bytecode.ps1`）。
- 构建 34：窗口自动限制在屏幕范围内（`-Scale 1.5` 不再溢出）；`-Scale auto` 选择屏幕能容纳的最大缩放。
- 构建 33：HD 图片使用高质量滤波（区域平均、预乘 alpha）缩小，取代会产生锯齿和黑边的直接缩小。
- 构建 32：自定义字体缺失的字符自动回退到系统字体（“Máy chủ”不再出现方框）；新增 `-FontMin`（最小字号）。
- 构建 31：更换游戏全部字体：`-Font <名称>` 或 `-FontFile <ttf/otf>`；`scripts\build-dist.ps1 -FontFile` 将字体打包进 exe/jar。
- 构建 30：`scripts\upscale-assets.ps1 -FromResources` 无需进游戏即可导出 `resources\` 下所有 `.png` 供 AI 放大（新增 `HdExport`）。
- 构建 29：默认值改为 480x720、`-Scale 1`（此前为 480x320、Scale 2，部分按钮不显示）。
- 构建 28：服务器选择移入 **Option** 菜单（默认隐藏）：*Option → IP server* 选择，*Option → Edit IP...* 添加/删除自定义 IP。
- 构建 27：真实分辨率渲染（`-Render`，默认随 `-Scale`）：清晰的矢量文字和平滑图形。AI 高清图片/图标：`-HdDump` 导出图片，`scripts\upscale-assets.ps1` 用 Real-ESRGAN 放大，游戏和 `scripts\build-dist.ps1` 自动使用/打包 HD 图片（`-NoHd` 关闭）。
- 构建 26：窗口顶部新增服务器栏：主服务器（固定 123.30.142.219）或自定义 IP（`IP` 或 `IP:端口`）。保存在 `~/.pvtk/server.properties`，可用 `-Dpvtk.server` 预设，仅对新连接生效。
- 文档拆分：每种语言各有独立的 `README`、`docs/` 文档和更新日志。
- 打包：`scripts\build-dist.ps1` 生成内含全部游戏代码和资源的 `pvtk.jar` 与 `PvtkShim.exe`。缺少数据时，`Main` 写入 `%USERPROFILE%\.pvtk\crash.log` 并弹出对话框。
- `scripts\extract-apk.ps1`：从 APK 解包出 `data\`、`resources\`、`bytecode\classes.jar`（取代 `setup.ps1`）。
- `data\`、`resources\`、`bytecode\`、`tools\` 保持为空，仅含说明。`.gitignore` 排除游戏资产。
- 不再在 GitHub 自动构建：已删除 workflow，在本机构建后执行 `gh release create`。
- `scripts\cleanup.ps1`：先预览，`-Run` 移入回收站。已删除 `apply.ps1`、`build-run.ps1`、`fix-jadx.ps1`、`fix-worker.ps1`、`pom.xml`。
- VS Code：`.vscode/settings.json` 将 `bytecode/classes.jar` 加入 `referencedLibraries`，解决 `GameListener`、`GooglePayListener`、`CameraListener` 无法解析的报错。

## 构建 19
- 自动字号减小（`base^0.6`）；新增 `-FontScale`。

## 构建 18（文字更清晰）
- `Config.FONT_SCALE` 按分辨率自动设置；可用 `-Dpvtk.fontscale` 手动覆盖。
- 非整数缩放或缩小时使用双三次/双线性插值；整数缩放保持像素清晰。
- 推荐 `-Scale 1`，例如 `-Width 540 -Height 960 -Scale 1`。

## 构建 17
- 修复图片和角色动画损坏的根本原因：`BufferedInputStream.skip` 可能少跳字节。新增 `GameLoader`（用 `-Dpvtk.loader=false` 关闭）。
- `Graphics.drawRegion`：超出图片的源区域像 Android 一样被静默裁剪。

## 构建 16
- 坏图记录前 24 字节和原因，并保存到 `~/.pvtk/badimg/*.bin`；自动跳过 PNG/JPEG/GIF 之前多余的头部。
- 高清示例：`-Width 720 -Height 1280 -Scale 0.75`。

## 构建 15
- `DedupStream`：重复的堆栈只打印一次（用 `-Dpvtk.dedup=false` 关闭）。
- `-Enjarify`（dex 转 jar，try/catch 处理比 dex2jar 更准确）和 `-Diag`。

## 构建 14：运行原始字节码
- 用 `classes.dex` 转换的 jar 取代 jadx 源码（可能有逻辑错误）。已将 2164 个方法/字段引用与 shim 核对。

## 构建 13
- 移除 `com.hz.net.OutPut.run()` 中多余的 `break;`（发送线程提前退出）。属于旧的 jadx 路线。

## 构建 12
- 按 MIDP 语义处理 Socket：关闭流不会关闭连接，只有 `SocketConnection.close()` 才会。

## 构建 11
- `-Debug` 网络日志：`SEND`/`RECV`、连接、EOF、读写错误。
