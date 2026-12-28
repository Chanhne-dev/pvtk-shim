# PVTK 2

[English](README.en.md) | [中文](README.zh.md) | [Tài liệu](docs/vi.md) | [Nhật ký cập nhật](CHANGELOG/vi.md)

Chạy game Android gốc J2ME **WorldOL** trên Java desktop (Java2D/Swing). Dự án dùng bytecode gốc trong APK và chỉ thay lớp tương thích `javax.microedition.*`.

> Repo **không** chứa code hay tài nguyên của game. Bạn cần tự chuẩn bị file `pvtk.apk` hợp lệ.

## Cần chuẩn bị
- `pvtk.apk` hợp lệ của WorldOL
- JDK 17 trở lên
- Python 3 và git (hoặc kết nối mạng)
- Windows PowerShell

## Bắt đầu nhanh
```powershell
.\scripts\extract-apk.ps1 -Apk "C:\duong\dan\pvtk.apk"
.\scripts\run-bytecode.ps1 -Width 480 -Height 720 -Scale 1
.\scripts\build-dist.ps1 -Version 1.4.0
```
Kết quả đóng gói nằm trong `dist\` (`pvtk.jar`, `PVTK 2.exe`).

Chi tiết xem [docs/vi.md](docs/vi.md).

## Danh sách lệnh

Chạy tất cả lệnh từ thư mục gốc `pvtk_2`.

### Script (`scripts\`)

| Lệnh | Tham số | Công dụng |
|---|---|---|
| `.\scripts\extract-apk.ps1` | `-Apk` file APK · `-Old` thư mục cũ · `-Enjarify` đường dẫn · `-SkipJar` bỏ bước dex→jar · `-Force` | Trích xuất dữ liệu từ APK (`data\`, `resources\`, `bytecode\classes.jar`) |
| `.\scripts\run-bytecode.ps1` | `-Width -Height -Scale` (số hoặc `auto`) · `-Render` · `-FontScale -FontMin -Font -FontFile` · `-HdDump -NoHd -HdDir` · `-Debug -Diag -NoVerify -Reconvert` · `-Dest -Dex -Dex2Jar -Enjarify` | Chạy game từ bytecode gốc |
| `.\scripts\build-dist.ps1` | `-Version` · `-JarOnly` · `-Setup` · `-Console` · `-Width -Height -Scale -Render` · `-FontScale -FontMin -Font -FontFile` · `-HdDir` | Đóng gói `dist\PVTK-2-1.4.0.jar`, `PVTK 2.exe` (kèm toàn bộ dữ liệu) |
| `.\scripts-extra\upscale-assets.ps1` | `-FromResources -Resources` xuất PNG · `-Model -Factor -Tool` · `-HdDir -OutDir` · `-Force` | Xuất PNG, phóng to ảnh bằng AI (Real-ESRGAN) vào `resources\hd\` |
| `.\scripts-extra\apply-hd.ps1` | `-Run` · `-NoBackup` · `-Resources -HdDir -Backup` | Thay PNG gốc trong `resources\` bằng bản HD (xem trước, `-Run` để thực hiện) |
| `.\scripts-extra\cleanup.ps1` | `-Root` · `-Run` | Liệt kê / xóa thư mục cũ (Thùng rác) |

### Ví dụ
```powershell
.\scripts\extract-apk.ps1 -Apk "C:\path\pvtk.apk"
.\scripts\run-bytecode.ps1 -Width 480 -Height 720 -Scale auto
.\scripts\run-bytecode.ps1 -FontFile "F:\fonts\BarlowCondensed-Medium.ttf" -FontMin 15
.\scripts\run-bytecode.ps1 -HdDump                         # export images from the game
.\scripts-extra\upscale-assets.ps1 -FromResources                # export PNGs + AI upscale
.\scripts-extra\apply-hd.ps1 ; .\scripts-extra\apply-hd.ps1 -Run       # preview / replace original PNGs
.\scripts\build-dist.ps1 -Version 1.4.0 -FontFile "F:\fonts\BarlowCondensed-Medium.ttf"
.\scripts-extra\cleanup.ps1 ; .\scripts-extra\cleanup.ps1 -Run
```

### Tham số Java (`-D`, dùng khi chạy `java` trực tiếp)

| `-D` | |
|---|---|
| `pvtk.width` `pvtk.height` | 320 × 568 |
| `pvtk.scale` | `1`, `1.5`, `auto` · `pvtk.fit=false` |
| `pvtk.render` `pvtk.offrender` | 1–4 · 1–4 |
| `pvtk.waitguard` `pvtk.runguard` `pvtk.waitsecs` | true · true · 10 |
| `pvtk.fontscale` `pvtk.fontmin` `pvtk.font` `pvtk.fontfile` | font |
| `pvtk.smooth` `pvtk.imgsmooth` | interpolation |
| `pvtk.hd` `pvtk.hddump` `pvtk.hddir` | HD images |
| `pvtk.server` | `IP[:port]` |
| `pvtk.loader` `pvtk.dedup` `pvtk.debug` | `false` / `true` |

```powershell
java -Dpvtk.width=480 -Dpvtk.height=720 -Dpvtk.scale=auto -jar dist\PVTK-2-1.4.0.jar
```

### Git và Release
```powershell
git add .
git commit -m "message"
git branch -M main
git remote add origin https://github.com/Chanhne-dev/pvtk_2.git
git push -u origin main
gh release create v1.4.0 dist\PVTK-2-1.4.0.jar dist\PVTK-2-1.4.0-windows.zip --title "v1.4.0" --notes "Shim JAR + EXE" --target PVTK_2
```

### Menu trong game

**Option → IP server** chọn server chính (103.68.254.52) hoặc IP tùy chỉnh · **Option → Edit IP...** thêm/xóa IP · **Option → Giảm/Tăng cỡ chữ**, **Font chữ...** (hoặc nút **A-/A+** trên thanh menu) · phím **F12** in trạng thái các luồng.

#### Phát hành (Bản 41)
`.\scripts-extra\build-release.ps1` tạo `release\PVTK_1\` gồm `PVTK_1.jar`, `PVTK_1-win64.zip` (exe), `PVTK_1-Setup.exe` (cần Inno Setup 6 hoặc WiX) và `SHA256.txt`; `-Tag PVTK_2` đổi nhãn, `-Apk file.apk` chép kèm APK gốc của game (bản port là Java Swing nên không có APK riêng), `-NoSetup` bỏ Setup.exe.
