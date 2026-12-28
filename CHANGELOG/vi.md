# Nhật ký cập nhật

[English](en.md) | [中文](zh.md) | [README](../README.vi.md)

Nhật ký theo **số commit của nhánh PVTK_2** (commit trước là 22, phiên bản 1.4.0). Thay đổi mới được ghi từng dòng dưới mục "Commit 23 (đang soạn)"; khi bạn yêu cầu viết commit thì mục này trở thành commit 23 và dòng mới bắt đầu mục commit 24. Lịch sử của nhánh `main` (PVTK_1, Bản 11 → 41) không nằm trong nhật ký này.

## Commit 23 (đang soạn)
- `push-github.ps1 -Release` tự sinh nội dung Release (nội dung commit + bảng SHA-256 từng file) và đính kèm `SHA256SUMS.txt`.

## Commit 22 (phiên bản 1.4.0)
- Đổi phiên bản toàn dự án sang **1.4.0** (`PVTK-2-1.4.0.*`, `-Version`, `-Dpvtk.version`, README/docs, ví dụ `gh release create v1.4.0`).
- Đăng nhập tài khoản thật: `CmnAuth.login` gọi API của SDK gốc (lấy `config.html` rồi POST `URL_Login`; mật khẩu MD5, chữ ký HMAC-SHA256), lỗi hiển thị `Lỗi <mã>: <nguyên nhân>` (mã `e`/`m` của máy chủ, `E_NET`, `HTTP…`), token tự lưu vào `login.properties`; nhật ký request/response (đã che token). Khóa SDK đọc từ `userdata\sdk.properties`, tạo bằng `python scripts\extract-sdk-keys.py data\<apk>` (không nằm trong mã nguồn).
- Đóng gói: `build-dist.ps1` tạo `PVTK-2-1.4.0.jar`, `PVTK 2\PVTK 2.exe`, `PVTK-2-1.4.0-windows.zip` (nén thử lại tối đa 8 lần khi Windows/antivirus khóa file `jrt-fs.jar`).
- `build-dist.ps1 -Setup` tạo `PVTK-2-1.4.0-setup.exe` bằng Inno Setup (tự tìm `ISCC.exe` trong PATH/Program Files/AppData/registry, `-Iscc` chỉ đường dẫn; hỗ trợ Inno Setup 7, `x64compatible`) hoặc WiX; mặc định cài cho riêng người dùng (`PrivilegesRequired=lowest`).
- Bỏ tên "PvtkShim"/"pvtk-shim" khỏi dự án (script, README, docs, thông báo lỗi); README trỏ tới `pvtk_2`.
- Dữ liệu người chơi (token, RMS, cài đặt, ảnh, log) lưu ở `userdata` cạnh exe/jar; `-Dpvtk.home` để đổi; chạy từ mã nguồn hoặc thư mục không ghi được thì dùng `~/.pvtk2`; thêm `userdata/` vào `.gitignore`.
- Đổi cách ghi nhật ký: theo số commit, thay đổi mới ghi từng dòng dưới mục đang soạn.
- `run-bytecode.ps1` luôn đặt dữ liệu game (token, `sdk.properties`, RMS, cài đặt, ảnh HD) ở `<thư mục dự án>\userdata`, không dùng `~/.pvtk2`; `extract-sdk-keys.py` mặc định ghi vào đó.
- Ghi log URL khi game gọi `platformRequest` (nút "Update" khi server báo phiên bản mới) để biết server gửi địa chỉ nào.
- Thêm `scripts\push-github.ps1`: chuyển nhánh `PVTK_2`, chặn file bí mật (`userdata`, `sdk.properties`, token, APK, log...), commit (`-Message`/`-MessageFile`), push; `-Tag` + `-Release` tạo GitHub Release kèm file trong `dist\` (cần `gh`); `-DryRun` chỉ xem.
- Menu: **Option** gồm `IP` (IP chính / các IP thêm / `Edit ip...`), `Advanced` (các nút thêm: bảo vệ hộp thoại "Hãy đợi"/"Vận hành lỗi", in trạng thái luồng F12, thăm dò giao diện F11, mở thư mục `userdata`) và `Info...` (phiên bản, link GitHub, kiểm tra cập nhật theo tag Release); **View** gồm Tăng cỡ chữ, Giảm cỡ chữ, Font chữ. `build-dist.ps1` truyền `-Dpvtk.version`.

## Commit 21 (`b5c9184`)
- `run-bytecode.ps1 -DeviceId` (`-Dpvtk.deviceid`): gửi lên server ID thiết bị của điện thoại đã lấy token.
- Thêm `org.json` rút gọn (`JSONObject`/`JSONArray`/`JSONException`) vào `src\compat`, sửa đứng hình `NoClassDefFoundError` ở `GameWorld.doGetIsOpen`.

## Commit 20 (`1df5fc8`: bắt đầu dự án PVTK 2, gồm các Bản 42 → 59)
- Dự án PVTK 2 (APK `vn.cmn.bokinhvan`, server `103.68.254.52:30000`): `extract-apk.ps1` dùng thẳng APK gốc, hỗ trợ nhiều dex, giải nén đủ `assets\` (kể cả thư mục con); tự vá enjarify (`patch-enjarify.ps1`, sửa `const-class` kiểu nguyên thủy).
- Tự đọc lớp MIDlet từ `jad.properties` (`-MIDlet` để chỉ định, exe/jar nhận `-Dpvtk.midlet`); thêm lớp tương thích (`src\compat`, `Context`/`Activity`/`PipActivity`/`CMNManager` giả...) khi `classes.jar` thiếu.
- Sửa game tự thoát (`Tool.isEmulator` thấy `java.applet.Applet`), sửa đường dẫn tài nguyên `assets/...` (`GameLoader` nạp `PipActivity`, tự thử lại không tiền tố), thêm chẩn đoán (`gStage`, mẫu ngăn xếp, `THIEU TAI NGUYEN`, `-ExLog`).
- Đăng nhập: popup Tài khoản + Mật khẩu (báo `Lỗi <mã>: <nguyên nhân>`) và "Dán access token"; token lưu trong thư mục dữ liệu, đặt trước bằng `-Dpvtk.token`. API xác thực SDK chưa biết nên nút Đăng nhập trả `E_NO_API`.
- Server PVTK2 mặc định `103.68.254.52` (đăng nhập HTTP 8079, thử `123.30.133.164`); khung game mặc định 320×568, `run-bytecode` mặc định `-Scale 1.5`.
- Tên và icon **Phong Vân Truyền Kỳ 2**: tiêu đề cửa sổ/hộp thoại, icon từ `data\icon.png` (`-Dpvtk.icon`, trong jar, hoặc `data\icon.png`).
- Script phụ (`cleanup`, `build-release`, `upscale-assets`, `apply-hd`) chuyển sang `scripts-extra\` (nằm trong `.gitignore`).

## Commit 19 (`2e6906a`: tách PVTK_2 khỏi bản 41 của `main`)
- Gỡ khỏi nhánh những thứ chỉ của PVTK_1: `CHANGELOG.md` cũ, `ci-stubs\`, thư mục `fonts\`, `release\PVTK_1\`; chuyển `find_msg.py` vào `scripts\`.

## Commit 18 (`8764d0c`)
- Gỡ file nén phát hành dung lượng lớn khỏi kho mã.
