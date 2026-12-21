# pvtk-shim

WorldOL · Java2D/Swing · J2ME shim

| Language | README | Docs | Changelog |
|---|---|---|---|
| Tiếng Việt | [README.vi.md](README.vi.md) | [docs/vi.md](docs/vi.md) | [CHANGELOG/vi.md](CHANGELOG/vi.md) |
| English | [README.en.md](README.en.md) | [docs/en.md](docs/en.md) | [CHANGELOG/en.md](CHANGELOG/en.md) |
| 中文 | [README.zh.md](README.zh.md) | [docs/zh.md](docs/zh.md) | [CHANGELOG/zh.md](CHANGELOG/zh.md) |

```
pvtk-shim/
├─ src/                 shim source
├─ data/                (empty) pvtk.apk, classes.dex
├─ resources/           (empty) game assets
├─ bytecode/            (empty) classes.jar
├─ tools/               (empty) enjarify
├─ docs/                vi.md · en.md · zh.md
├─ CHANGELOG/           vi.md · en.md · zh.md
└─ scripts/
   ├─ extract-apk.ps1      APK -> data, resources, bytecode
   ├─ run-bytecode.ps1     run
   ├─ upscale-assets.ps1   AI upscale (HD images)
   ├─ apply-hd.ps1         replace original PNGs with HD
   ├─ build-dist.ps1       JAR + EXE
   └─ cleanup.ps1          cleanup
```
