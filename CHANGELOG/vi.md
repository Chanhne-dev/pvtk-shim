# Nhật ký cập nhật

[English](en.md) | [中文](zh.md) | [README](../README.vi.md)

Phiên bản đánh số theo "Bản" nội bộ (11 → 41).

## Mới nhất
- Bản 41: `scripts\build-release.ps1` tạo bộ phát hành gắn nhãn (mặc định `PVTK_1`): jar, exe (zip), Setup.exe, SHA256.
- Bản 40: hai tùy chọn mới ở **Option** (mặc định BẬT): hộp thoại "Hãy đợi..." chờ quá 10 giây thì báo "Tính năng chưa khả dụng" và thoát chờ; Form "Vận hành lỗi" bị chặn, báo "Tính năng chưa khả dụng" và giữ nguyên màn hình trước. Lưu ở `~/.pvtk/guard.properties`.
- Bản 39: menu Option gọn hơn (chữ 11px); thêm nút **A-/A+** trên thanh menu và mục Giảm/Tăng/Mặc định cỡ chữ; **Option → Font chữ...** chọn font hệ thống hoặc file .ttf/.otf ngay khi đang chạy (lưu ở `~/.pvtk/font.properties`).
- Bản 38: sửa hình vỡ nét: bộ đệm cảnh lớn của game được vẽ ở độ phân giải cao (`pvtk.offrender`) rồi mới thu nhỏ lên màn hình, và phóng to bằng nội suy mượt thay vì lấy điểm gần nhất. README liệt kê toàn bộ lệnh.
- Bản 37: `scripts\apply-hd.ps1` thay hẳn PNG gốc trong `resources\` bằng bản HD (xem trước, `-Run` để thực hiện, tự sao lưu). Shim nhận PNG HD qua chunk đánh dấu và giữ kích thước logic cũ (thêm `HdApply`, `HdMark`).
- Bản 36: ảnh HD đã phóng to lưu trong `resources\hd\` (trước là `%USERPROFILE%\.pvtk\hd\out`); ảnh cũ được tự nhập vào, `extract-apk.ps1` giữ lại `hd\`, `build-dist.ps1` đóng gói cùng tài nguyên.
- Bản 35: sắp xếp lại thư mục: `CHANGELOG/` chứa nhật ký cập nhật, `scripts/` chứa các file `.ps1` (chạy từ thư mục gốc: `.\scripts\run-bytecode.ps1`).
- Bản 34: cửa sổ tự co vừa màn hình (hết tràn khi `-Scale 1.5`); `-Scale auto` chọn cỡ lớn nhất vừa màn hình.
- Bản 33: ảnh HD được thu nhỏ bằng lọc chất lượng cao (trung bình vùng, alpha nhân sẵn) thay vì thu nhỏ thẳng gây răng cưa và viền đen.
- Bản 32: ký tự thiếu trong font tùy chỉnh tự dùng font hệ thống (hết ô vuông ở "Máy chủ"); thêm `-FontMin` (cỡ chữ tối thiểu).
- Bản 31: đổi font toàn bộ game: `-Font <tên>` hoặc `-FontFile <ttf/otf>`; `scripts\build-dist.ps1 -FontFile` đóng gói font vào exe/jar.
- Bản 30: `scripts\upscale-assets.ps1 -FromResources` xuất sẵn mọi `.png` trong `resources\` để AI phóng to, không cần chơi game (thêm `HdExport`).
- Bản 29: mặc định đổi thành 480x720, `-Scale 1` (trước là 480x320, Scale 2 làm một số nút không hiện).
- Bản 28: chọn server chuyển vào menu **Option** (ẩn mặc định): *Option → IP server* để chọn, *Option → Edit IP...* để thêm/xoá IP tùy chỉnh.
- Bản 27: vẽ ở độ phân giải thật (`-Render`, mặc định theo `-Scale`): chữ vector sắc nét, hình vẽ mượt. Ảnh/icon HD bằng AI: `-HdDump` xuất ảnh, `scripts\upscale-assets.ps1` phóng to bằng Real-ESRGAN, game và `scripts\build-dist.ps1` tự dùng/đóng gói ảnh HD (`-NoHd` để tắt).
- Bản 26: thanh chọn server ở đầu cửa sổ: Server chính (123.30.142.219 cố định) hoặc IP tùy chỉnh (`IP` hoặc `IP:cổng`). Lưu ở `~/.pvtk/server.properties`, đặt trước bằng `-Dpvtk.server`. Chỉ áp dụng cho kết nối mới.
- Tách tài liệu: `README` riêng từng ngôn ngữ, `docs/` riêng từng ngôn ngữ, nhật ký cập nhật riêng từng ngôn ngữ.
- Đóng gói: `scripts\build-dist.ps1` tạo `pvtk.jar` và `PvtkShim.exe` chứa toàn bộ code và tài nguyên game. `Main` ghi `%USERPROFILE%\.pvtk\crash.log` và hiện hộp thoại khi thiếu dữ liệu.
- `scripts\extract-apk.ps1`: trích xuất `data\`, `resources\`, `bytecode\classes.jar` từ APK (thay `setup.ps1`).
- Các thư mục `data\`, `resources\`, `bytecode\`, `tools\` để trống, chỉ có ghi chú. `.gitignore` chặn tài sản game.
- Không build tự động trên GitHub: đã xóa workflow, build trên máy rồi `gh release create`.
- `scripts\cleanup.ps1`: xem trước, `-Run` chuyển vào Thùng rác. Đã xóa `apply.ps1`, `build-run.ps1`, `fix-jadx.ps1`, `fix-worker.ps1`, `pom.xml`.
- VS Code: `.vscode/settings.json` thêm `bytecode/classes.jar` vào `referencedLibraries`, hết lỗi không phân giải được `GameListener`, `GooglePayListener`, `CameraListener`.

## Bản 19
- Cỡ chữ tự động giảm (`base^0.6`); thêm tham số `-FontScale`.

## Bản 18 (chữ nét hơn)
- `Config.FONT_SCALE` tự động theo độ phân giải; chỉnh tay bằng `-Dpvtk.fontscale`.
- Nội suy bicubic/bilinear khi tỉ lệ lẻ hoặc thu nhỏ; tỉ lệ nguyên giữ pixel nét.
- Khuyên dùng `-Scale 1`, ví dụ `-Width 540 -Height 960 -Scale 1`.

## Bản 17
- Sửa gốc lỗi ảnh và hoạt ảnh nhân vật: `BufferedInputStream.skip` có thể bỏ qua ít byte hơn yêu cầu. Thêm `GameLoader` (tắt bằng `-Dpvtk.loader=false`).
- `Graphics.drawRegion`: vùng nguồn nằm ngoài ảnh được cắt lặng lẽ như Android.

## Bản 16
- Ảnh lỗi in 24 byte đầu và lý do, lưu vào `~/.pvtk/badimg/*.bin`; tự bỏ phần header thừa trước PNG/JPEG/GIF.
- Ví dụ HD: `-Width 720 -Height 1280 -Scale 0.75`.

## Bản 15
- `DedupStream`: stack trace lặp chỉ in một lần (tắt bằng `-Dpvtk.dedup=false`).
- `-Enjarify` (chuyển dex sang jar chính xác hơn dex2jar với try/catch) và `-Diag`.

## Bản 14: chạy bytecode gốc
- Thay mã jadx (có thể sai logic) bằng `classes.dex` chuyển sang jar. Đã đối chiếu 2164 tham chiếu hàm/field với shim.

## Bản 13
- Bỏ `break;` thừa trong `com.hz.net.OutPut.run()` (luồng gửi thoát sớm). Thuộc đường jadx cũ.

## Bản 12
- Socket theo ngữ nghĩa MIDP: đóng stream không đóng kết nối, chỉ `SocketConnection.close()` mới đóng.

## Bản 11
- Log mạng với `-Debug`: `SEND`/`RECV`, kết nối, EOF, lỗi đọc/ghi.
