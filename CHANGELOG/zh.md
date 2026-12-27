# 更新日志

[Tiếng Việt](vi.md) | [English](en.md) | [README](../README.zh.md)

版本号使用内部构建编号（11 至 62）。

## 最新
- 第 62 版：构建产物更名为 **PVTK 2** 1.2.0（`dist\PVTK-2-1.2.0.jar`、`dist\PVTK 2\PVTK 2.exe`、`dist\PVTK-2-1.2.0-windows.zip`），项目中不再出现 “PvtkShim”/“pvtk-shim”。`build-dist.ps1 -Setup` 还会生成 `PVTK-2-1.2.0-setup.exe`（Inno Setup 6 或 WiX 3）。文件被 Windows/杀毒软件占用时，压缩最多重试 8 次（即 `jrt-fs.jar ... being used by another process` 错误）。
- 第 61 版：修复进入服务器后卡死（`GameWorld.doGetIsOpen` 抛出 `NoClassDefFoundError: org/json/JSONException`）：Android 自带 `org.json`，桌面 JDK 没有，因此在 `src/compat` 加入精简版 `org.json`（JSONObject/JSONArray/JSONException），仅当游戏的 `classes.jar` 缺少时才编译。
- 第 60 版：新增 `run-bytecode.ps1 -DeviceId <id>`（`-Dpvtk.deviceid`），可发送取得令牌的手机的设备 ID；默认仍按本机生成。
- 第 59 版：游戏窗口和登录对话框标题改为 **Phong Vân Truyền Kỳ 2**，并使用 `data\icon.png` 作为图标（依次查找 `-Dpvtk.icon`、jar 内的 `icon.png`、`data\icon.png`）；`build-dist.ps1` 会把图标打入 jar 并为 exe 生成 `icon.ico`。可选脚本（`cleanup`、`build-release`、`upscale-assets`、`apply-hd`）移到 `scripts-extra\`，该目录已加入 `.gitignore`。
- 构建 58：修复登录菜单空白及许多缺失的精灵/动画：PVTK2 通过 `PipActivity.getClassLoader().getResourceAsStream("assets/...")` 读取资源，而脚本把 `assets` 内容直接放入 `resources\`。`GameLoader` 现在也加载 `PipActivity`，并在失败时去掉 `assets/` 前缀重试。
- 构建 57：针对登录菜单空白的诊断：游戏读取缺失资源时记录 `THIEU TAI NGUYEN: <路径>`；新增 `run-bytecode.ps1 -ExLog`，把所有异常（包括被游戏吞掉的）写入 `bytecode\exceptions.log`。
- 构建 56：游戏默认画面 320×568（与安卓版相同的 9:16；旧的 480×720 会使 320 像素背景两侧出现黑边），`run-bytecode` 默认 `-Scale 1.5`。粘贴的 token 会去除空白/换行，超过 1000 字符时返回 `E_BAD_TOKEN`；接受 token 后提示再按一次游戏内的登录按钮（游戏只在下一次点击时检查 token）。
- 构建 55：登录弹窗只保留 **账号 + 密码**（去掉 Facebook/Google），失败时显示 `错误 <代码>: <原因>`（E_EMPTY_USER、E_EMPTY_PASS、E_NO_API、E_EMPTY_TOKEN、E_BAD_TOKEN）。**粘贴 access token** 链接仍可用。SDK 认证 API（HTTPS 访问 id.cmn.vn / apisdk.cmn.vn）未知，因此登录按钮返回 `E_NO_API`（`CmnAuth` 类，待知道 API 后编写）。
- 构建 54：PVTK2 主服务器为 `103.68.254.52`（游戏端口 30000，HTTP 登录 8079；测试服 `123.30.133.164`），取代 Option → IP server 中 PVTK1 的 IP（`123.30.142.219`）。主服务器模式仍使用游戏自身的地址。
- 构建 53：游戏调用 `CMNManager.Login` 时显示仿 SDK 的登录对话框（账号 / Facebook / Google）；桌面版无法访问认证服务器，需粘贴 access token（取自安卓版），保存于 `~/.pvtk2/login.properties`，或用 `-Dpvtk.token=...` 预设。`getToken()`/`isLogin()` 返回真实结果；登出/切换账号会清除 token。支付显示 "Tính năng chưa khả dụng"。
- 构建 52：用户数据目录由 `~/.pvtk` 改为 `~/.pvtk2`（`C:\Users\<用户名>\.pvtk2`）：RMS、fs、font/server/guard.properties、截图、badimg、crash.log、hd。旧的 `.pvtk` 数据不会自动迁移；要保留请重命名文件夹。
- 构建 51：修复游戏自行退出：游戏的 `Tool.isEmulator()` 发现桌面 JDK 中的 `java.applet.Applet`，误判为模拟器而退出（阶段 99）。`GameLoader` 现在对游戏隐藏该类。
- 构建 50：更深入的诊断：每 1 毫秒采样游戏线程调用栈，并打印待处理的 `Control`，以找出把阶段 2 推向 99 的原因。
- 构建 49：诊断游戏自行退出：记录每次 `GameCanvas.gStage` 变化（99 = 游戏自行退出），并在游戏调用 `notifyDestroyed()` 时输出调用栈。
- 构建 48：`extract-apk.ps1` 现在递归解包 `assets\` 中的图片（此前 `ani`、`common`、`logo` 等文件夹是空的），并直接使用原始 APK，不再生成 `data\pvtk.apk` 副本；不带 `-Apk` 时使用 `data\` 中第一个 `.apk`。
- 构建 47：APK 中没有游戏图片（0 个 .png）时 `extract-apk.ps1` 会警告并列出 APK 顶层目录；`.gitignore` 新增 `release/`、`*.apks`、`*.xapk`、`*.aab`、`*.obb`、`*.so`、`.pvtk/`、`run.log`、`crash.log`。
- 构建 46：支持 PVTK2 新增的类：空的 `android.content.Context`/`android.app.Activity`、`PipActivity.context/cmnManager/disWidth/disHeight`，以及假的 `CMNManager`（不支持 Android 登录/支付 SDK，仅记录日志）。
- 构建 45：修补 enjarify（`scripts\patch-enjarify.ps1`，由 `extract-apk.ps1` 自动运行）：基本类型的 `const-class`（D8 为 `new byte[h][w]` 生成）改为 `getstatic Wrapper.TYPE`，修复 PVTK2 的 36 个失败类（`Escort`、`Model`、`GameMap` 等）。只输出失败类名而不是完整 traceback。
- 构建 44：`extract-apk.ps1` 支持多 dex 的 APK（`classes2.dex` 等：PVTK2 的游戏代码在副 dex 中）；修复 `resources\` 清理因 `|` 被写进注释而被跳过的问题。
- 构建 43：从 `resources\jad.properties` 读取 MIDlet 类（可用 `-MIDlet` 指定）；不匹配时列出 `classes.jar` 中的 MIDlet 类；exe/jar 支持 `-Dpvtk.midlet`。
- 构建 42：修复 APK 缺少 `CameraListener/GameListener/GooglePayListener`（PVTK2）导致的编译错误：`src\compat\java` 中的兼容类，仅当 `classes.jar` 缺少时由脚本加入。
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
- 打包：`scripts\build-dist.ps1` 生成内含全部游戏代码和资源的 `pvtk.jar` 与 `PVTK 2.exe`。缺少数据时，`Main` 写入 `%USERPROFILE%\.pvtk\crash.log` 并弹出对话框。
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
