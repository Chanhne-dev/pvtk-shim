# Nhật ký cập nhật

[English](en.md) | [中文](zh.md) | [README](../README.vi.md)

Phiên bản đánh số theo "Bản" nội bộ (11 → 62).

## Mới nhất
- Bản 62: tên bản dựng đổi thành **PVTK 2** phiên bản 1.2.0 (`dist\PVTK-2-1.2.0.jar`, `dist\PVTK 2\PVTK 2.exe`, `dist\PVTK-2-1.2.0-windows.zip`); bỏ hẳn tên "PvtkShim"/"pvtk-shim" khỏi dự án. `build-dist.ps1 -Setup` tạo thêm `PVTK-2-1.2.0-setup.exe` (Inno Setup 6, hoặc WiX 3). Nén zip thử lại tối đa 8 lần khi Windows/antivirus đang khóa file (lỗi `jrt-fs.jar ... being used by another process`).
- Bản 61: sửa đứng hình sau khi vào server (`NoClassDefFoundError: org/json/JSONException` ở `GameWorld.doGetIsOpen`): Android có sẵn `org.json` còn JDK desktop thì không, nên thêm bản rút gọn `org.json` (JSONObject/JSONArray/JSONException) vào `src/compat`; chỉ được biên dịch khi `classes.jar` của game không có.
- Bản 60: thêm `run-bytecode.ps1 -DeviceId <id>` (thuộc tính `-Dpvtk.deviceid`) để gửi lên server đúng ID thiết bị của điện thoại đã lấy token; mặc định vẫn tự sinh theo máy.
- Bản 59: cửa sổ game và hộp thoại đăng nhập mang tên **Phong Vân Truyền Kỳ 2** và dùng icon `data\icon.png` (tìm theo `-Dpvtk.icon`, `icon.png` trong jar, `data\icon.png`); `build-dist.ps1` đóng gói icon vào jar và tự tạo `icon.ico` cho exe. Script phụ (`cleanup`, `build-release`, `upscale-assets`, `apply-hd`) chuyển sang `scripts-extra\` và thư mục này nằm trong `.gitignore`.
- Bản 58: sửa menu đăng nhập trống và nhiều sprite/ani thiếu: PVTK2 đọc tài nguyên bằng `PipActivity.getClassLoader().getResourceAsStream("assets/...")`, nhưng script chỉ đặt nội dung `assets` thẳng vào `resources\`. `GameLoader` giờ cũng nạp `PipActivity` và tự thử lại đường dẫn bỏ tiền tố `assets/`.
- Bản 57: chẩn đoán menu đăng nhập trống: log `THIEU TAI NGUYEN: <đường dẫn>` khi game đọc tài nguyên không có; thêm `run-bytecode.ps1 -ExLog` ghi mọi exception (kể cả loại game đã nuốt) vào `bytecode\exceptions.log`.
- Bản 56: khung game mặc định 320×568 (tỉ lệ 9:16 như bản Android; trước đây 480×720 làm ảnh nền 320 px bị viền đen), `run-bytecode` mặc định `-Scale 1.5`. Token dán vào được bỏ khoảng trắng/xuống dòng, báo `E_BAD_TOKEN` nếu quá dài (>1000 ký tự); sau khi nhận token có thông báo "bấm lại nút Đăng nhập trong game" (game chỉ kiểm tra token ở lần bấm kế tiếp).
- Bản 55: popup đăng nhập chỉ còn **Tài khoản + Mật khẩu** (bỏ Facebook/Google), thất bại hiện `Lỗi <mã>: <nguyên nhân>` (E_EMPTY_USER, E_EMPTY_PASS, E_NO_API, E_EMPTY_TOKEN, E_BAD_TOKEN). Liên kết **Dán access token** vẫn dùng được. API xác thực SDK (HTTPS tới id.cmn.vn / apisdk.cmn.vn) chưa biết nên nút Đăng nhập trả `E_NO_API` (lớp `CmnAuth`, chỗ cần viết khi biết API).
- Bản 54: server chính của PVTK2 là `103.68.254.52` (cổng game 30000, đăng nhập HTTP 8079; server thử `123.30.133.164`), thay cho IP của PVTK1 (`123.30.142.219`) ở Option → IP server. Chế độ chính vẫn giữ nguyên địa chỉ game tự gọi.
- Bản 53: hộp thoại đăng nhập giống SDK (Tài khoản / Facebook / Google) khi game gọi `CMNManager.Login`; bản desktop không gọi được máy chủ xác thực nên cần dán access token (lấy từ bản Android), lưu ở `~/.pvtk2/login.properties`, hoặc đặt trước bằng `-Dpvtk.token=...`. `getToken()`/`isLogin()` trả đúng kết quả; Logout/Đổi tài khoản xóa token. Thanh toán hiện "Tính năng chưa khả dụng".
- Bản 52: thư mục dữ liệu người dùng đổi từ `~/.pvtk` sang `~/.pvtk2` (`C:\Users\<tên>\.pvtk2`): RMS, fs, font/server/guard.properties, screenshots, badimg, crash.log, hd. Dữ liệu cũ trong `.pvtk` không tự chuyển; muốn giữ thì đổi tên thư mục.
- Bản 51: sửa nguyên nhân game tự thoát: `Tool.isEmulator()` của game thấy `java.applet.Applet` (có trên JDK desktop) nên coi là máy giả lập và thoát (stage 99). `GameLoader` giờ ẩn lớp này khỏi game.
- Bản 50: chẩn đoán sâu hơn: lấy mẫu ngăn xếp luồng game mỗi 1 ms và in các `Control` đang chờ để biết điều kiện nào đưa stage 2 sang 99.
- Bản 49: chẩn đoán game tự thoát: ghi log mỗi lần `GameCanvas.gStage` đổi (99 = game tự thoát) và in vết gọi khi game gọi `notifyDestroyed()`.
- Bản 48: `extract-apk.ps1` giải nén đúng ảnh trong `assets\` (trước đây không đệ quy nên các thư mục `ani`, `common`, `logo`... rỗng) và dùng thẳng file APK gốc, không còn tạo bản sao `data\pvtk.apk`; không truyền `-Apk` thì dùng file `.apk` đầu tiên trong `data\`.
- Bản 47: `extract-apk.ps1` cảnh báo khi APK không có ảnh game (0 file .png) và liệt kê thư mục gốc của APK; `.gitignore` thêm `release/`, `*.apks`, `*.xapk`, `*.aab`, `*.obb`, `*.so`, `.pvtk/`, `run.log`, `crash.log`.
- Bản 46: hỗ trợ lớp mới của PVTK2: khung rỗng `android.content.Context`/`android.app.Activity`, `PipActivity.context/cmnManager/disWidth/disHeight`, và `CMNManager` giả (đăng nhập/thanh toán SDK Android chưa hỗ trợ, chỉ ghi log).
- Bản 45: vá enjarify (`scripts\patch-enjarify.ps1`, tự chạy trong `extract-apk.ps1`): `const-class` của kiểu nguyên thủy (D8 sinh ra cho `new byte[h][w]`) được dịch thành `getstatic Wrapper.TYPE`, sửa 36 lớp lỗi của PVTK2 (`Escort`, `Model`, `GameMap`...). Chỉ in tên lớp lỗi thay vì cả traceback.
- Bản 44: `extract-apk.ps1` hỗ trợ APK nhiều dex (`classes2.dex`...: PVTK2 để game ở dex phụ); sửa lỗi dọn `resources\` bị bỏ qua do dấu `|` nằm trong chú thích.
- Bản 43: tự đọc lớp MIDlet từ `resources\jad.properties` (`-MIDlet` để chỉ định); báo các lớp MIDlet có trong `classes.jar` nếu không khớp; exe/jar nhận `-Dpvtk.midlet`.
- Bản 42: sửa lỗi biên dịch với APK không có `CameraListener/GameListener/GooglePayListener` (PVTK2): thêm lớp tương thích `src\compat\java`, script tự thêm khi `classes.jar` thiếu.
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
- Đóng gói: `scripts\build-dist.ps1` tạo `pvtk.jar` và `PVTK 2.exe` chứa toàn bộ code và tài nguyên game. `Main` ghi `%USERPROFILE%\.pvtk\crash.log` và hiện hộp thoại khi thiếu dữ liệu.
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
