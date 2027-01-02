# pvtk-shim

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
.\scripts\build-dist.ps1 -Version 1.0.0
```
Kết quả đóng gói nằm trong `dist\` (`pvtk.jar`, `PhongVanTruyenKy1.exe`).

Chi tiết xem [docs/vi.md](docs/vi.md).

## Danh sách lệnh

Chạy tất cả lệnh từ thư mục gốc `pvtk-shim`.

### Script (`scripts\`)

| Lệnh | Tham số | Công dụng |
|---|---|---|
| `.\scripts\extract-apk.ps1` | `-Apk` file APK · `-Old` thư mục cũ · `-Enjarify` đường dẫn · `-SkipJar` bỏ bước dex→jar · `-Force` | Trích xuất dữ liệu từ APK (`data\`, `resources\`, `bytecode\classes.jar`) |
| `.\scripts\run-bytecode.ps1` | `-Width -Height -Scale` (số hoặc `auto`) · `-Render` · `-FontScale -FontMin -Font -FontFile` · `-HdDump -NoHd -HdDir` · `-Icon` · `-Debug -Diag -NoVerify -Reconvert` · `-Dest -Dex -Dex2Jar -Enjarify` | Chạy game từ bytecode gốc |
| `.\scripts\build-dist.ps1` | `-Version` · `-JarOnly` · `-Console` · `-Width -Height -Scale -Render` · `-FontScale -FontMin -Font -FontFile` · `-HdDir -NoHd` `-KeepOriginal -Icon` `-NoSetup` `-Iscc` | Đóng gói `dist\pvtk.jar`, `PhongVanTruyenKy1.exe` (kèm toàn bộ dữ liệu) |
| `.\scripts\upscale-assets.ps1` | `-FromResources -Resources` xuất PNG · `-Model -Factor -Tool` · `-HdDir -OutDir` · `-Force` | Xuất PNG, phóng to ảnh bằng AI (Real-ESRGAN) vào `resources\hd\` |
| `.\scripts\apply-hd.ps1` | `-Run` · `-NoBackup` · `-Resources -HdDir -Backup` | Thay PNG gốc trong `resources\` bằng bản HD (xem trước, `-Run` để thực hiện) |
| `.\scripts\cleanup.ps1` | `-Root` · `-Run` | Liệt kê / xóa thư mục cũ (Thùng rác) |
| `.\scripts\build-release.ps1` | `-Tag` · `-Apk` · `-NoSetup` · `-Iscc` · `-NoHd` `-KeepOriginal -Icon` · `-Width -Height -Scale -Render` · `-FontScale -FontMin -Font -FontFile` | Tạo bộ phát hành `release\<Tag>\` (jar, zip, Setup.exe, SHA256) |
| `.\scripts\publish-release.ps1` | `-Publish` · `-Notes` · `-Iscc` · `-NoHd` | Đưa bản theo file `VERSION` lên GitHub Releases (tag `pvtk1-v…`, mặc định bản nháp) |
| `python find_msg.py` | `<classes.jar>` · `[mã...]` (mặc định 14001–14009) | Tìm hàm game dùng mã thông báo, ghi `find_msg_out.txt` |

> **Cẩn thận:** `cleanup.ps1 -Run` chuyển vào Thùng rác mọi thứ trong `-Root` (mặc định `F:\source-code\Java`), trừ `pvtk-shim` và `Java.rar`. Luôn xem trước.

### Ví dụ
```powershell
.\scripts\extract-apk.ps1 -Apk "C:\path\pvtk.apk"
.\scripts\run-bytecode.ps1 -Width 480 -Height 720 -Scale auto
.\scripts\run-bytecode.ps1 -FontFile "F:\fonts\BarlowCondensed-Medium.ttf" -FontMin 15
.\scripts\run-bytecode.ps1 -HdDump                         # export images from the game
.\scripts\upscale-assets.ps1 -FromResources                # export PNGs + AI upscale
.\scripts\apply-hd.ps1 ; .\scripts\apply-hd.ps1 -Run       # preview / replace original PNGs
.\scripts\build-dist.ps1 -Version 1.0.0 -FontFile "F:\fonts\BarlowCondensed-Medium.ttf"
.\scripts\cleanup.ps1 ; .\scripts\cleanup.ps1 -Run
.\scripts\build-release.ps1 -Tag PVTK_2 -NoSetup
python find_msg.py bytecode\classes.jar 14001 14004
```

### Tham số Java (`-D`, dùng khi chạy `java` trực tiếp)

| `-D` | |
|---|---|
| `pvtk.width` `pvtk.height` | 480 × 720 |
| `pvtk.scale` | `1`, `1.5`, `auto` · `pvtk.fit=false` |
| `pvtk.render` `pvtk.offrender` | 1–4 · 1–4 |
| `pvtk.fontscale` `pvtk.fontmin` `pvtk.font` `pvtk.fontfile` | font |
| `pvtk.smooth` `pvtk.imgsmooth` | interpolation |
| `pvtk.hd` `pvtk.hddump` `pvtk.hddir` | HD images |
| `pvtk.waitsecs` | 15 (3–180, 0 = off), Option menu |
| `pvtk.hdtile` | 32 (0 = off) |
| `pvtk.server` | `IP[:port]` |
| `pvtk.loader` `pvtk.dedup` `pvtk.debug` | `false` / `true` |

```powershell
java -Dpvtk.width=480 -Dpvtk.height=720 -Dpvtk.scale=auto -jar dist\pvtk.jar
```

### Git và Release
```powershell
git add .
git commit -m "message"
git branch -M main
git remote add origin https://github.com/Chanhne-dev/pvtk-shim.git
git push -u origin main
gh release create v1.0.0 dist\pvtk.jar dist\PhongVanTruyenKy1-win64.zip --title "v1.0.0" --notes "Shim JAR + EXE" --target main
# phát hành bộ PVTK_1 (bản nháp)
gh release create PVTK_1 (Get-ChildItem release\PVTK_1\*) --draft --title PVTK_1 --notes "PVTK_1" --target main
```

### Menu trong game

**Option → IP** chọn IP chính hoặc IP tùy chỉnh, **Edit IP...** để thêm/xóa · **Option → Advanced**: ghi cây giao diện (F11), trạng thái luồng (F12), mở thư mục dữ liệu · **Option → Info...**: phiên bản, GitHub, kiểm tra cập nhật · **View**: tăng/giảm/mặc định cỡ chữ, **Font chữ...**.

#### Phát hành (Bản 41)
`.\scripts\build-release.ps1` tạo `release\PVTK_1\` gồm `PVTK_1.jar`, `PVTK_1-win64.zip` (exe), `PhongVanTruyenKy1-Setup-Windows10-x64.exe` (cần Inno Setup 6.3+) và `SHA256.txt`; `-Tag PVTK_2` đổi nhãn, `-Apk file.apk` chép kèm APK gốc của game (bản port là Java Swing nên không có APK riêng), `-NoSetup` bỏ Setup.exe.
