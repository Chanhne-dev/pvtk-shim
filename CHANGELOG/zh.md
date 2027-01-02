# 更新日志

[Tiếng Việt](vi.md) | [English](en.md) | [README](../README.zh.md)

按 **main 分支的提交序号**记录（PVTK_1，当前提交为 10）。新改动逐行写在“提交 11（编写中）”下；当您要求提交时，该部分成为提交 11，之后的新行进入提交 12。“构建”号是旧的内部编号。

## 提交 11（编写中）
- 修复 `combat/state` 和 `info/char` 中角色与宠物的 `hpMax`、`mpMax` 为 0 的问题（现按游戏方式由属性计算）。
- 按需求补充 API：角色（槽位、职业、地图）、当前服务器与阶段名、窗口大小、用 `exe --manager` 启动管理器、NPC 菜单、任务（进度、接取、提交、自动寻路）、跨地图移动、确认/取消对话框、HTTP 错误码、会话退出原因、管理器状态/关闭。
- 修复：自定义服务器 IP 只替换登录服务器，不再替换分区服务器 IP（10010 端口错误）。
- `build-dist.ps1` 同时在 `dist\` 生成 Setup.exe（`-NoSetup` 跳过）；API 默认无需令牌（`auth=true` 开启验证）；新增角色列表与选择 API，开启会话支持 `character`。
- 界面 API（读取文字、点击、按键、关闭、截图）、角色信息、状态、任务、事件；`combat/state` 新增 `enemy`。
- 所有数据保存在 exe/jar 旁的 `userdata`（脚本运行时为项目内的 `userdata`），不再使用 `.pvtk`；旧数据仅复制一次。
- 新增 ping 游戏服务器、获取服务器列表和选择服务器的 API；开启会话时可用 `server`、`account`、`password`、`line` 登录并进入指定服务器。

## 提交 10（`0ad900b`：build-dist 压缩重试）
- `build-dist.ps1` 在文件被其他程序占用时最多重试压缩 8 次。

## 提交 9（v35.6.0）
- 版本升至 `35.6.0`，更新下载链接。
- 会话管理器（`run-bytecode.ps1 -Manager`）：从外部按指定服务器和账号启动多个游戏实例，各有独立 ID，可单独或统一控制；新增 `/api/login/start`。
- 战斗 API：战斗状态、技能、普攻、使用技能/物品、逃跑、自动战斗（`/api/combat/...`、`GameApi.combat()`）。
- 角色控制 API：移动、打开背包、穿戴/卸下/使用/出售物品、NPC（`/api/game/...` 及插件用 `GameApi`）；见 `docs/API.md`。
- 新增本地插件 API 框架（登录、账号、移动、战斗、挂机、养号），默认关闭，未包含任何功能。见 `docs/API.md`。
- KNB、叶子、银两数值（角色面板、货币栏、国家界面）用点分隔千位；100 万及以上缩写为 `1.23m`。
- 修复使用 HD 图片时背景/边框出现竖条纹：短边不超过 32px 的图块（包括从大图中裁出的图块）使用原图绘制（`-Dpvtk.hdtile` 可修改，0 = 关闭）。
- 服务器超过 15 秒无响应（原为 90–180 秒）：关闭“请稍候”框，返回上一界面并用游戏自带的提示框显示 “Server không phản hồi”；可在 **Option → Thời gian chờ server** 中设置秒数（3–180，或游戏原行为），立即生效。

## 提交 8 （`59d5bcc`：README 下载表格）
- `README.md` 顶部添加 PVTK 1（v35.5.0）和 PVTK 2（v1.4.0）下载表格。

## 提交 7（v35.5.0）
- 更新日志改为按提交序号记录，新改动逐行写在编写中的部分。
- `en.md`、`zh.md` 按新格式同步；删除根目录多余的 `CHANGELOG.md`。
- README（根目录、vi、en、zh）列出全部命令，补充 `build-release.ps1` 和 `find_msg.py`；删除代码中不存在的参数 `pvtk.waitguard`/`runguard`/`waitsecs`。
- 应用名称改为 **Phong Vân Truyền Kỳ 1**（窗口标题、对话框、快捷方式、安装程序）；exe 文件名为 `PhongVanTruyenKy1.exe`。
- 应用图标取自 `resources\icon.png`，用于窗口、exe 和安装程序（`-Icon` 可更改；新增 `IcoMaker`）。
- `build-release.ps1` 使用 Inno Setup 6.3+ 生成 `PhongVanTruyenKy1-Setup-Windows10-x64.exe`（Windows 10 x64 及以上），移除 WiX 方式。
- `run-bytecode.ps1` 优先使用 `resources\hd\` 中的 HD 图片，没有 HD 版本的使用普通图片；构建默认包含 HD 图片（`-NoHd` 可排除）。
- `.gitignore` 排除 `release/**/*.exe`。
- 修复按钮和边框发白：`Image.createImage(w, h)` 像原 Android 版本一样创建透明图像（此前填充为白色）。
- **Option** 菜单包含 **IP**（主 IP、已添加的 IP、Edit IP...）、**Advanced**（F11、F12、打开数据目录）和 **Info**（版本、GitHub、检查更新）；**View** 菜单包含字号和字体。移除 A-/A+ 按钮。
- 按发布标签 `pvtk1-vX.Y.Z` 检查更新；版本号取自 `VERSION` 文件。
- 新增 `scripts\publish-release.ps1`，用于将新版本上传到 GitHub Releases。
- 玩家数据保存在 exe/jar 旁的 `userdata`（可用 `-Dpvtk.home` 更改）；首次运行时从 `~/.pvtk` 复制。从源码运行或目录不可写时仍使用 `~/.pvtk`。
- 安装程序按当前用户安装（`%LOCALAPPDATA%\Programs`），不打包 `userdata`；重新构建会保留 `dist\` 中的 `userdata`。
- 版本 `35.5.0`；`build-release.ps1` 输出 `SHA256.txt` 内容，`publish-release.ps1` 将 SHA256 写入发布说明。
- `build-release.ps1` 通过注册表查找 Inno Setup（任意磁盘），新增 `-Iscc`。
- 构建时用 HD 图片替换普通图片（不再保留两份），`resources\` 不变。`ani\` 中的索引色图片予以保留，以便游戏继续换色；`-KeepOriginal` 可恢复旧行为。

## 提交 6（`7fac128`：从仓库移除发布压缩包）
- `.gitignore` 排除 `release/*.zip` 和 `release/**/*.zip`。

## 提交 5（`8e4916a`：PVTK_1 发布包，构建 38 → 41）
- `scripts\build-release.ps1` 在 `release\` 中生成带标签的发布包（默认 `PVTK_1`）：jar、exe（zip）、Setup.exe（Inno Setup 6 或 WiX）、`SHA256.txt`；`-Tag` 更改标签，`-Apk` 附带原始 APK，`-NoSetup` 跳过 Setup.exe。
- **Option → 缩小/放大/默认字号**，菜单栏增加 **A-/A+** 按钮；Option 菜单更紧凑（11px 文字）。
- **Option → 字体...**：运行时选择系统字体或 `.ttf`/`.otf` 文件（保存在 `~/.pvtk/font.properties`）。
- 修复画面锯齿：大型场景缓冲区先以高分辨率绘制（`pvtk.offrender`）再缩小，放大时使用平滑插值。
- README 列出全部命令；整理 `fonts\` 目录。
- 构建 40（超过 10 秒的“请稍候”对话框、拦截“操作错误”Form、`guard.properties`）：旧日志中有记录，但**本提交中没有相应代码**。

## 提交 4（`c51a030`：构建 37）
- `scripts\apply-hd.ps1` 用 HD 版本替换 `resources\` 中的原始 PNG（预览，`-Run` 执行，自动备份）。
- shim 通过标记数据块识别 HD PNG，并保持原逻辑尺寸（新增 `HdApply`、`HdMark`）。

## 提交 3（`27f7b8f`：构建 36）
- HD 图片保存在 `resources\hd\`（此前为 `%USERPROFILE%\.pvtk\hd\out`），旧图片自动导入。
- `extract-apk.ps1` 不删除 `hd\`；`build-dist.ps1` 将 HD 图片与资源一起打包。

## 提交 2（`ebb0ec2`：构建 25 → 35）
- 拆分文档：`README`、`docs\` 和更新日志按语言分开（vi、en、zh）。
- 服务器选择：主服务器（`123.30.142.219`）或自定义 IP，位于 **Option → IP server** / **Edit IP...**；保存在 `~/.pvtk/server.properties`，可用 `-Dpvtk.server` 预设。
- 按真实分辨率绘制（`-Render`）：矢量文字清晰，图形平滑。
- AI 高清图片：`-HdDump` 导出图片，`upscale-assets.ps1` 用 Real-ESRGAN 放大（`-FromResources` 无需玩游戏即可导出 PNG）；高质量缩小；`-NoHd` 关闭。
- 自定义字体：`-Font`、`-FontFile`（可打包进 exe/jar）、`-FontMin`；缺失字形使用系统字体。
- 默认 480x720、`-Scale 1`；窗口自动适应屏幕，新增 `-Scale auto`。
- `.ps1` 文件移入 `scripts\`。

## 提交 1（`6ee22e6`：v35.0.0.261217，构建 11 → 24）
- 用 Java2D/Swing shim 替换 `javax.microedition.*` 和 `com.lori.*`，运行原始字节码（用 enjarify 或 dex2jar 将 dex 转为 jar），不再使用 jadx 源码；新增 `-Diag`。
- 网络：`-Debug` 记录 `SEND`/`RECV`；套接字遵循 MIDP 语义（关闭流不关闭连接）；修复旧 jadx 路线中发送线程提前退出。
- 修复图片和角色动画损坏（`GameLoader` 使 `skip` 跳过完整字节数）；`drawRegion` 像 Android 一样裁剪超出图片的区域。
- 坏图记录日志并保存到 `~/.pvtk/badimg`，自动跳过多余头部；重复的堆栈只打印一次。
- 文字更清晰：按分辨率自动设置字号、`-FontScale`、双三次/双线性插值。
- 项目合并到一个目录：`extract-apk.ps1`、`cleanup.ps1`、`build-dist.ps1`（独立 JAR + EXE，写入 `crash.log` 并弹出错误对话框）。
- 仓库不含游戏数据（仅带说明的空目录）；本机构建后执行 `gh release create`；新增 VS Code 配置。
