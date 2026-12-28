# 更新日志

[Tiếng Việt](vi.md) | [English](en.md) | [README](../README.zh.md)

更新日志按 **PVTK_2 分支的提交编号**记录（上一次提交是 22，版本 1.4.0）。新改动逐行写在“提交 23（编写中）”下；当你要求写提交信息时，该部分即成为提交 23，新的改动从提交 24 开始。`main` 分支（PVTK_1，第 11 至 41 版）的历史不在此日志中。

## 提交 23（编写中）
- `push-github.ps1 -Release` 自动生成 Release 说明（提交内容 + 各文件 SHA-256 表），并附带 `SHA256SUMS.txt`。

## 提交 22（版本 1.4.0）
- 全项目版本改为 **1.4.0**（`PVTK-2-1.4.0.*`、`-Version`、`-Dpvtk.version`、README/文档、`gh release create v1.4.0` 示例）。
- 真实账号登录：`CmnAuth.login` 调用原版 SDK 接口（获取 `config.html` 后 POST `URL_Login`；密码 MD5，签名 HMAC-SHA256），失败显示 `Lỗi <代码>: <原因>`（服务器 `e`/`m`、`E_NET`、`HTTP…`），令牌自动保存到 `login.properties`；记录请求/响应日志（令牌已隐藏）。SDK 密钥从 `userdata\sdk.properties` 读取，用 `python scripts\extract-sdk-keys.py data\<apk>` 生成（不在源码中）。
- 打包：`build-dist.ps1` 生成 `PVTK-2-1.4.0.jar`、`PVTK 2\PVTK 2.exe`、`PVTK-2-1.4.0-windows.zip`（Windows/杀毒软件占用 `jrt-fs.jar` 时压缩最多重试 8 次）。
- `build-dist.ps1 -Setup` 用 Inno Setup 生成 `PVTK-2-1.4.0-setup.exe`（在 PATH/Program Files/AppData/注册表中查找 `ISCC.exe`，`-Iscc` 指定路径；支持 Inno Setup 7，`x64compatible`）或 WiX；默认按当前用户安装（`PrivilegesRequired=lowest`）。
- 项目中不再出现 “PvtkShim”/“pvtk-shim”（脚本、README、文档、错误对话框）；README 指向 `pvtk_2`。
- 玩家数据（令牌、RMS、设置、截图、日志）保存在 exe/jar 旁的 `userdata`；可用 `-Dpvtk.home` 修改；从源码运行或目录不可写时使用 `~/.pvtk2`；`.gitignore` 加入 `userdata/`。
- 更新日志改为按提交编号记录；新改动逐行写在编写中的部分。
- `run-bytecode.ps1` 始终把游戏数据（令牌、`sdk.properties`、RMS、设置、HD 图片）放在 `<项目文件夹>\userdata`，不再用 `~/.pvtk2`；`extract-sdk-keys.py` 默认写入该处。
- 游戏调用 `platformRequest`（服务器提示新版本时的“Update”按钮）时记录 URL，便于查看服务器发来的地址。
- 新增 `scripts\push-github.ps1`：切换到 `PVTK_2`，拦截敏感文件（`userdata`、`sdk.properties`、令牌、APK、日志等），提交（`-Message`/`-MessageFile`）并推送；`-Tag` + `-Release` 创建带 `dist\` 文件的 GitHub Release（需 `gh`）；`-DryRun` 仅预览。
- 菜单：**Option** 含 `IP`（主 IP / 额外 IP / `Edit ip...`）、`Advanced`（附加按钮：“Hãy đợi”/“Vận hành lỗi”保护、线程状态 F12、界面探测 F11、打开 `userdata`）和 `Info...`（版本、GitHub 链接、按 Release 标签检查更新）；**View** 含增大字号、减小字号、字体。`build-dist.ps1` 传入 `-Dpvtk.version`。

## 提交 21（`b5c9184`）
- `run-bytecode.ps1 -DeviceId`（`-Dpvtk.deviceid`）：发送取得令牌的手机的设备 ID。
- 在 `src\compat` 加入精简版 `org.json`（`JSONObject`/`JSONArray`/`JSONException`），修复 `GameWorld.doGetIsOpen` 的 `NoClassDefFoundError` 卡死。

## 提交 20（`1df5fc8`：PVTK 2 项目起点，包含第 42 至 59 版）
- PVTK 2 项目（APK `vn.cmn.bokinhvan`，服务器 `103.68.254.52:30000`）：`extract-apk.ps1` 直接使用原始 APK，支持多 dex，完整解出 `assets\`（含子目录）；自动修补 enjarify（`patch-enjarify.ps1`，基本类型 `const-class`）。
- 从 `jad.properties` 读取 MIDlet 类（`-MIDlet` 可指定，exe/jar 接受 `-Dpvtk.midlet`）；`classes.jar` 缺少时加入兼容类（`src\compat`，`Context`/`Activity`/`PipActivity`/`CMNManager` 桩等）。
- 修复游戏自行退出（`Tool.isEmulator` 检测到 `java.applet.Applet`）和 `assets/...` 资源路径（`GameLoader` 加载 `PipActivity`，去前缀重试）；新增诊断（`gStage`、栈采样、`THIEU TAI NGUYEN`、`-ExLog`）。
- 登录：账号 + 密码弹窗（错误显示为 `Lỗi <代码>: <原因>`）和“粘贴 access token”；令牌保存在数据目录，可用 `-Dpvtk.token` 预设。SDK 认证 API 未知，登录按钮返回 `E_NO_API`。
- PVTK2 默认服务器 `103.68.254.52`（登录 HTTP 8079，测试 `123.30.133.164`）；游戏窗口默认 320×568，`run-bytecode` 默认 `-Scale 1.5`。
- 名称和图标 **Phong Vân Truyền Kỳ 2**：窗口/对话框标题，图标取自 `data\icon.png`（`-Dpvtk.icon`、jar 内或 `data\icon.png`）。
- 可选脚本（`cleanup`、`build-release`、`upscale-assets`、`apply-hd`）移到 `scripts-extra\`（已加入 `.gitignore`）。

## 提交 19（`2e6906a`：PVTK_2 从 `main` 第 41 版分出）
- 从分支中移除仅属于 PVTK_1 的内容：旧的 `CHANGELOG.md`、`ci-stubs\`、`fonts\`、`release\PVTK_1\`；`find_msg.py` 移到 `scripts\`。

## 提交 18（`8764d0c`）
- 从仓库移除体积很大的发布压缩包。
