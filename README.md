# pvtk-shim

## Tải về / Download / 下载

| Game | Version | Setup (Windows) | Portable | JAR | Checksum | Release |
|---|---|---|---|---|---|---|
| Phong Vân Truyền Kỳ 1 | 35.6.0 | [⬇ Setup](https://github.com/Chanhne-dev/pvtk-shim/releases/download/pvtk1-v35.6.0/PhongVanTruyenKy1-Setup-Windows10-x64.exe) | [ZIP](https://github.com/Chanhne-dev/pvtk-shim/releases/download/pvtk1-v35.6.0/PVTK_1-win64.zip) | [JAR](https://github.com/Chanhne-dev/pvtk-shim/releases/download/pvtk1-v35.6.0/PVTK_1.jar) | [SHA256](https://github.com/Chanhne-dev/pvtk-shim/releases/download/pvtk1-v35.6.0/SHA256.txt) | [pvtk1-v35.6.0](https://github.com/Chanhne-dev/pvtk-shim/releases/tag/pvtk1-v35.6.0) |
| Phong Vân Truyền Kỳ 2 | 1.4.0 | [⬇ Setup](https://github.com/Chanhne-dev/pvtk-shim/releases/download/v1.4.0/PVTK-2-1.4.0-setup.exe) | [ZIP](https://github.com/Chanhne-dev/pvtk-shim/releases/download/v1.4.0/PVTK-2-1.4.0-windows.zip) | [JAR](https://github.com/Chanhne-dev/pvtk-shim/releases/download/v1.4.0/PVTK-2-1.4.0.jar) | [SHA256](https://github.com/Chanhne-dev/pvtk-shim/releases/download/v1.4.0/SHA256SUMS.txt) | [v1.4.0](https://github.com/Chanhne-dev/pvtk-shim/releases/tag/v1.4.0) |

Tất cả bản phát hành / All releases / 全部版本: [https://github.com/Chanhne-dev/pvtk-shim/releases](https://github.com/Chanhne-dev/pvtk-shim/releases)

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
   ├─ build-release.ps1    release set
   ├─ publish-release.ps1  upload to GitHub Releases
   └─ cleanup.ps1          cleanup
```

## Commands

Run from the repo root. Parameters are described in the per-language READMEs.

```powershell
# extract
.\scripts\extract-apk.ps1 -Apk <pvtk.apk> [-Old <dir>] [-Enjarify <dir>] [-SkipJar] [-Force]

# run
.\scripts\run-bytecode.ps1 [-Width 480] [-Height 720] [-Scale 1|auto] [-Render 1..4]
    [-FontScale <n>] [-FontMin <px>] [-Font <name>] [-FontFile <ttf|otf>]
    [-HdDump] [-NoHd] [-HdDir <dir>] [-Icon <png>] [-Api] [-ApiPort <n>] [-Manager] [-Debug] [-Diag] [-NoVerify] [-Reconvert]
    [-Dest <dir>] [-Dex <file>] [-Dex2Jar <dir>] [-Enjarify <dir>]

# HD images (run run-bytecode.ps1 once first)
.\scripts\upscale-assets.ps1 [-FromResources] [-Resources <dir>] [-Model <name>] [-Factor 2|3|4]
    [-Tool <exe>] [-HdDir <dir>] [-OutDir <dir>] [-Force]
.\scripts\apply-hd.ps1 [-Run] [-NoBackup] [-Resources <dir>] [-HdDir <dir>] [-Backup <dir>]

# package and release
.\scripts\build-dist.ps1 [-Version 1.0.0] [-JarOnly] [-Console] [-Width] [-Height] [-Scale] [-Render]
    [-FontScale] [-FontMin] [-Font] [-FontFile] [-HdDir] [-NoHd] [-KeepOriginal] [-Icon <png>] [-NoSetup] [-Iscc <dir>]
.\scripts\build-release.ps1 [-Iscc <dir>] [-Tag PVTK_1] [-Apk <file>] [-NoSetup] [-Width] [-Height] [-Scale] [-Render]
    [-FontScale] [-FontMin] [-Font] [-FontFile] [-NoHd] [-Icon <png>]
.\scripts\publish-release.ps1 [-Publish] [-Notes <text>] [-NoHd] [-KeepOriginal]    # version from the VERSION file
java -jar dist\pvtk.jar

# tools
.\scripts\cleanup.ps1 [-Root <dir>] [-Run]    # -Run recycles everything in -Root except pvtk-shim and Java.rar
python find_msg.py <classes.jar> [codes...]
```
