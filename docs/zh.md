# 更新日志

[Tiếng Việt](vi.md) | [English](en.md) | [README](../README.zh.md)

`api_1` 分支的 API 更新日志，仅记录与 API 相关的改动。

## 提交 11（`dba934c`）
- 修复 `combat/state` 和 `info/char` 中角色与宠物的 `hpMax`、`mpMax` 为 0 的问题（现按游戏方式由属性计算）。
- 按需求补充 API：角色（槽位、职业、地图）、当前服务器与阶段名、窗口大小、用 `exe --manager` 启动管理器、NPC 菜单、任务（进度、接取、提交、自动寻路）、跨地图移动、确认/取消对话框、HTTP 错误码、会话退出原因、管理器状态/关闭。
- API 默认无需令牌（`auth=true` 开启验证）；新增角色列表与选择 API，开启会话支持 `character`。
- 界面 API（读取文字、点击、按键、关闭、截图）、角色信息、状态、任务、事件；`combat/state` 新增 `enemy`。
- 新增 ping 游戏服务器、获取服务器列表和选择服务器的 API；开启会话时可用 `server`、`account`、`password`、`line` 登录并进入指定服务器。

## 提交 9（v35.6.0）
- 会话管理器（`run-bytecode.ps1 -Manager`）：从外部按指定服务器和账号启动多个游戏实例，各有独立 ID，可单独或统一控制；新增 `/api/login/start`。
- 战斗 API：战斗状态、技能、普攻、使用技能/物品、逃跑、自动战斗（`/api/combat/...`、`GameApi.combat()`）。
- 角色控制 API：移动、打开背包、穿戴/卸下/使用/出售物品、NPC（`/api/game/...` 及插件用 `GameApi`）；见 `docs/API.md`。
- 新增本地插件 API 框架（登录、账号、移动、战斗、挂机、养号），默认关闭，未包含任何功能。见 `docs/API.md`。
