# Nhật ký cập nhật

[English](en.md) | [中文](zh.md) | [README](../README.vi.md)

Nhật ký theo **số commit của nhánh main** (PVTK_1, commit hiện tại là 10). Thay đổi mới được ghi từng dòng dưới mục "Commit 11 (đang soạn)"; khi bạn yêu cầu viết commit thì mục này trở thành commit 11 và dòng mới bắt đầu mục commit 12. Số "Bản" là số nội bộ cũ.

## Commit 11 (đang soạn)
- Sửa `combat/state` và `info/char` trả `hpMax`, `mpMax` = 0 cho nhân vật và pet (tính theo chỉ số như game).
- Bổ sung API theo yêu cầu: nhân vật (slot, lớp, map), máy chủ đang chọn và tên giai đoạn, kích thước cửa sổ, mở trình quản lý bằng `exe --manager`, menu NPC, nhiệm vụ (tiến độ, nhận, trả, tự đi), đi liên bản đồ, xác nhận/hủy hộp thoại, mã lỗi HTTP, lý do phiên tắt, kiểm tra/tắt trình quản lý.
- Sửa: đổi IP server chỉ áp dụng cho máy chủ đăng nhập, không đổi IP máy chủ khu vực (lỗi cổng 10010).
- `build-dist.ps1` tạo luôn Setup.exe trong `dist\` (`-NoSetup` để bỏ); API mặc định không cần mã (`auth=true` để bắt buộc); API xem và chọn nhân vật, lệnh mở phiên nhận thêm `character`.
- API giao diện (đọc chữ, bấm, phím, đóng, chụp màn hình), thông tin nhân vật, trạng thái, nhiệm vụ, sự kiện; `combat/state` có thêm `enemy`.
- Mọi dữ liệu nằm trong `userdata` cạnh exe/jar (chạy bằng script: `userdata` của dự án), không dùng `.pvtk` nữa; dữ liệu cũ được chép sang một lần.
- API ping server game, lấy danh sách máy chủ và chọn máy chủ; lệnh mở phiên nhận `server`, `account`, `password`, `line` để đăng nhập và vào máy đã chọn.

## Commit 10 (`0ad900b`: build-dist thử nén lại)
- `build-dist.ps1` tự thử nén zip lại tối đa 8 lần khi file bị phần mềm khác khóa.

## Commit 9 (v35.6.0)
- Tăng phiên bản lên `35.6.0`, cập nhật link tải.
- Trình quản lý phiên (`run-bytecode.ps1 -Manager`): mở nhiều game từ ngoài với server và tài khoản chỉ định, mỗi phiên một ID, điều khiển riêng hoặc chung; thêm `/api/login/start`.
- API chiến đấu: trạng thái trận, kỹ năng, đánh, dùng kỹ năng/vật phẩm, bỏ chạy, tự đánh (`/api/combat/...`, `GameApi.combat()`).
- API điều khiển nhân vật: di chuyển, mở túi đồ, mặc/tháo/dùng/bán vật phẩm, NPC (`/api/game/...` và `GameApi` cho plugin); tài liệu `docs/API.md`.
- Thêm khung API cục bộ cho plugin (đăng nhập, tài khoản, di chuyển, chiến đấu, cày, nuôi acc), mặc định tắt; chưa kèm tính năng nào. Xem `docs/API.md`.
- Số KNB, Lá, Bạc (khung nhân vật, bảng tiền, màn quốc gia) có dấu chấm ngăn hàng nghìn; từ 1 triệu trở lên rút gọn dạng `1.23m`.
- Sửa nền/khung bị sọc dọc khi dùng ảnh HD: mảnh ảnh có cạnh ngắn từ 32px trở xuống (kể cả cắt từ tấm ảnh lớn) vẽ bằng ảnh gốc (`-Dpvtk.hdtile` để đổi, 0 = tắt).
- Server không trả lời quá 15 giây (trước là 90–180 giây): tắt hộp "Hãy đợi...", quay về màn trước và báo "Server không phản hồi" bằng hộp thông báo của game; chỉnh số giây (3–180, hoặc như game gốc) tại **Option → Thời gian chờ server**, áp dụng ngay.

## Commit 8 (`59d5bcc`: README, bảng link tải)
- `README.md` có bảng link tải PVTK 1 (v35.5.0) và PVTK 2 (v1.4.0) ở đầu trang.

## Commit 7 (v35.5.0)
- Đổi cách ghi nhật ký: theo số commit, thay đổi mới ghi từng dòng dưới mục đang soạn.
- Đồng bộ `en.md`, `zh.md` theo định dạng mới; xóa `CHANGELOG.md` ở gốc (dư thừa).
- README (gốc, vi, en, zh) liệt kê toàn bộ lệnh, thêm `build-release.ps1` và `find_msg.py`; bỏ tham số `pvtk.waitguard`/`runguard`/`waitsecs` (không có trong mã).
- Tên app là **Phong Vân Truyền Kỳ 1** (tiêu đề cửa sổ, hộp thoại, lối tắt, trình cài đặt); file exe là `PhongVanTruyenKy1.exe`.
- Icon app lấy từ `resources\icon.png` cho cửa sổ, exe và Setup (`-Icon` để đổi; thêm `IcoMaker`).
- `build-release.ps1` tạo `PhongVanTruyenKy1-Setup-Windows10-x64.exe` bằng Inno Setup 6.3+ (Windows 10 x64 trở lên), bỏ đường WiX.
- `run-bytecode.ps1` ưu tiên ảnh HD trong `resources\hd\`, ảnh nào không có thì dùng ảnh thường; bản build mặc định kèm ảnh HD (`-NoHd` để bỏ).
- `.gitignore` chặn `release/**/*.exe`.
- Sửa nút/khung bị hắt sáng: `Image.createImage(w, h)` tạo ảnh trong suốt như bản Android gốc (trước đây tô trắng).
- Menu **Option** gồm **IP** (IP chính, IP đã thêm, Edit IP...), **Advanced** (F11, F12, mở thư mục dữ liệu) và **Info** (phiên bản, GitHub, kiểm tra cập nhật); menu **View** gồm cỡ chữ và font. Bỏ nút A-/A+.
- Kiểm tra cập nhật theo tag release `pvtk1-vX.Y.Z`; số phiên bản lấy từ file `VERSION`.
- Thêm `scripts\publish-release.ps1` để đưa bản mới lên GitHub Releases.
- Dữ liệu người chơi lưu ở `userdata` cạnh exe/jar (`-Dpvtk.home` để đổi); lần đầu tự chép từ `~/.pvtk`. Chạy từ mã nguồn hoặc thư mục không ghi được vẫn dùng `~/.pvtk`.
- Setup cài cho riêng người dùng (`%LOCALAPPDATA%\Programs`), không đóng gói `userdata`; build lại không xóa `userdata` trong `dist\`.
- Phiên bản `35.5.0`; `build-release.ps1` in nội dung `SHA256.txt`, `publish-release.ps1` chèn SHA256 vào ghi chú release.
- `build-release.ps1` tự tìm Inno Setup qua registry (cài ở ổ bất kỳ), thêm `-Iscc`.
- Bản build thay ảnh thường bằng ảnh HD (không giữ cả hai); `resources\` không đổi. Ảnh bảng màu trong `ani\` được giữ để game vẫn đổi màu được; `-KeepOriginal` để giữ như cũ.

## Commit 6 (`7fac128`: gỡ file nén phát hành khỏi kho mã)
- `.gitignore` chặn `release/*.zip` và `release/**/*.zip`.

## Commit 5 (`8e4916a`: bộ phát hành PVTK_1, gồm Bản 38 → 41)
- `scripts\build-release.ps1` tạo bộ phát hành gắn nhãn (mặc định `PVTK_1`) trong `release\`: jar, exe (zip), Setup.exe (Inno Setup 6 hoặc WiX), `SHA256.txt`; `-Tag` đổi nhãn, `-Apk` chép kèm APK gốc, `-NoSetup` bỏ Setup.exe.
- **Option → Giảm/Tăng/Mặc định cỡ chữ** và nút **A-/A+** trên thanh menu; menu Option gọn hơn (chữ 11px).
- **Option → Font chữ...**: chọn font hệ thống hoặc file `.ttf`/`.otf` ngay khi đang chạy (lưu ở `~/.pvtk/font.properties`).
- Sửa hình vỡ nét: bộ đệm cảnh lớn được vẽ ở độ phân giải cao (`pvtk.offrender`) rồi mới thu nhỏ, phóng to bằng nội suy mượt.
- README liệt kê toàn bộ lệnh; sắp xếp lại thư mục `fonts\`.
- Bản 40 (hộp thoại "Hãy đợi..." quá 10 giây, chặn Form "Vận hành lỗi", `guard.properties`): có trong nhật ký cũ nhưng **mã không có trong commit này**.

## Commit 4 (`c51a030`: Bản 37)
- `scripts\apply-hd.ps1` thay PNG gốc trong `resources\` bằng bản HD (xem trước, `-Run` để thực hiện, tự sao lưu).
- Shim nhận PNG HD qua chunk đánh dấu và giữ kích thước logic cũ (thêm `HdApply`, `HdMark`).

## Commit 3 (`27f7b8f`: Bản 36)
- Ảnh HD lưu trong `resources\hd\` (trước là `%USERPROFILE%\.pvtk\hd\out`); ảnh cũ được tự nhập vào.
- `extract-apk.ps1` không xóa `hd\`; `build-dist.ps1` đóng gói ảnh HD cùng tài nguyên.

## Commit 2 (`ebb0ec2`: Bản 25 → 35)
- Tách tài liệu: `README`, `docs\` và nhật ký cập nhật riêng từng ngôn ngữ (vi, en, zh).
- Chọn server: chính (`123.30.142.219`) hoặc IP tùy chỉnh trong **Option → IP server** / **Edit IP...**; lưu ở `~/.pvtk/server.properties`, đặt trước bằng `-Dpvtk.server`.
- Vẽ ở độ phân giải thật (`-Render`): chữ vector sắc nét, hình vẽ mượt.
- Ảnh HD bằng AI: `-HdDump` xuất ảnh, `upscale-assets.ps1` phóng to bằng Real-ESRGAN (`-FromResources` xuất PNG không cần chơi); thu nhỏ bằng lọc chất lượng cao; `-NoHd` để tắt.
- Đổi font: `-Font`, `-FontFile` (đóng gói được vào exe/jar), `-FontMin`; ký tự thiếu tự dùng font hệ thống.
- Mặc định 480x720, `-Scale 1`; cửa sổ tự co vừa màn hình, thêm `-Scale auto`.
- Chuyển các file `.ps1` vào `scripts\`.

## Commit 1 (`6ee22e6`: v35.0.0.261217, gồm Bản 11 → 24)
- Shim Java2D/Swing thay `javax.microedition.*` và `com.lori.*`, chạy bytecode gốc (dex → jar bằng enjarify hoặc dex2jar) thay cho mã jadx; thêm `-Diag`.
- Mạng: log `SEND`/`RECV` với `-Debug`; socket theo MIDP (đóng stream không đóng kết nối); sửa luồng gửi thoát sớm trên đường jadx cũ.
- Sửa lỗi ảnh và hoạt ảnh nhân vật (`GameLoader` làm `skip` bỏ qua đủ byte); `drawRegion` cắt vùng ngoài ảnh như Android.
- Ảnh lỗi được ghi log, lưu vào `~/.pvtk/badimg` và tự bỏ header thừa; stack trace lặp chỉ in một lần.
- Chữ nét hơn: cỡ chữ tự động theo độ phân giải, `-FontScale`, nội suy bicubic/bilinear.
- Gom dự án thành một thư mục: `extract-apk.ps1`, `cleanup.ps1`, `build-dist.ps1` (JAR + EXE độc lập, ghi `crash.log` và hiện hộp thoại khi lỗi).
- Repo không chứa dữ liệu game (thư mục trống kèm ghi chú); build trên máy rồi `gh release create`; thêm cấu hình VS Code.
