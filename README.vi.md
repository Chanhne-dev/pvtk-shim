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
Kết quả đóng gói nằm trong `dist\` (`pvtk.jar`, `PvtkShim.exe`).

Chi tiết xem [docs/vi.md](docs/vi.md).
