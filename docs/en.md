# Changelog

[Tiếng Việt](vi.md) | [中文](zh.md) | [README](../README.en.md)

API changelog for the `api_1` branch. Only API-related changes are listed.

## Commit 11 (`dba934c`)
- Fixed `combat/state` and `info/char` reporting `hpMax`, `mpMax` = 0 for the player and pet (now computed from attributes like the game does).
- Requested API additions: characters (slot, class, map), selected line and stage name, window size, manager via `exe --manager`, NPC menu, missions (progress, accept, submit, auto path), cross-map travel, confirm/cancel dialogs, HTTP error codes, why a session died, manager status/shutdown.
- The API needs no token by default (`auth=true` to require it); APIs to list and select characters, and opening a session accepts `character`.
- UI API (read texts, click, keys, close, screenshot), character info, status, missions, events; `combat/state` now reports `enemy`.
- APIs to ping the game server, list game servers and select one; opening a session accepts `server`, `account`, `password`, `line` to log in and enter the chosen server.

## Commit 9 (v35.6.0)
- Session manager (`run-bytecode.ps1 -Manager`): launch several game instances with a given server and account, each with its own ID, controlled individually or together; added `/api/login/start`.
- Combat API: battle state, skills, attack, skill/item use, escape, auto fight (`/api/combat/...`, `GameApi.combat()`).
- Character control API: movement, open bag, equip/unequip/use/sell items, NPCs (`/api/game/...` and `GameApi` for plugins); see `docs/API.md`.
- Added a local plugin API skeleton (login, accounts, movement, combat, farming, account raising), off by default; no features included. See `docs/API.md`.
