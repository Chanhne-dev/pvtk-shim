# PVTK 2: Tài liệu tiếng Việt

[English](en.md) | [中文](zh.md) | [README](../README.vi.md) | [Nhật ký cập nhật](../CHANGELOG/vi.md)

## 1. Giới thiệu
Chạy game WorldOL (MIDlet `com.hz.GameMIDlet`) trên Java desktop. Bytecode gốc trong APK (`classes.dex` chuyển sang jar bằng enjarify) chạy trên lớp "shim" Java2D/Swing thay cho `javax.microedition.*`, `com.lori.*`.

## 2. Cần chuẩn bị
Repo không chứa code/tài nguyên game. Các thư mục `data\`, `resources\`, `bytecode\`, `tools\` để trống (chỉ có README). Bạn cần:
1. File `pvtk.apk` hợp lệ của WorldOL (tự chuẩn bị).
2. JDK 17+ (javac, jar, jpackage) trong PATH.
3. Python 3 (cho enjarify) và git hoặc mạng (lần đầu tự tải enjarify).
4. Windows PowerShell.

## 3. Các bước
1. Trích xuất: `.\scripts\extract-apk.ps1 -Apk "C:\duong\dan\pvtk.apk"` tạo `data\`, `resources\`, `bytecode\classes.jar`.
2. Chạy thử: `.\scripts\run-bytecode.ps1 -Width 480 -Height 720 -Scale 1`
   - `-Debug`: ghi log vào `bytecode\run.log`.
   - `-FontScale 1.1`: chỉnh cỡ chữ (1 = cỡ gốc).
   - `-NoVerify`: dùng khi gặp `VerifyError`.
   - `-Diag`: xuất bảng ngoại lệ của `GameView.drawFragmentBox`.
3. Đóng gói: `.\scripts\build-dist.ps1 -Version 1.4.0` cho ra `dist\PVTK-2-1.4.0.jar` (`java -jar PVTK-2-1.4.0.jar`), `dist\PVTK 2\PVTK 2.exe` và `dist\PVTK-2-1.4.0-windows.zip`. JAR/EXE chứa TOÀN BỘ code + tài nguyên game, chạy độc lập.
4. Release (build trên máy, không build tự động trên GitHub): commit và push `main` trước, rồi
   `gh release create v1.4.0 dist\PVTK-2-1.4.0.jar dist\PVTK-2-1.4.0-windows.zip --title "v1.4.0" --target PVTK_2`
   Bản Release chứa code và tài nguyên game, nên để `--draft`/private nếu bạn không có quyền phân phối.
5. Dọn thư mục cũ: `.\scripts-extra\cleanup.ps1` (xem trước) rồi `.\scripts-extra\cleanup.ps1 -Run`.

Lỗi khởi động EXE được ghi ở `%USERPROFILE%\.pvtk2\crash.log`.

## 4. Phím
| Bàn phím | J2ME |
|---|---|
| Mũi tên | UP/DOWN/LEFT/RIGHT (-1..-4) |
| Enter | FIRE (-5) |
| F1 | Soft trái (-6) |
| F2 hoặc Esc | Soft phải (-7) |
| Backspace hoặc F3 | Clear (-8) |
| 0-9, numpad, `*`, `#` | Phím số |
| Chữ cái khác | Mã ký tự |

Chuột = chạm màn hình. F12 = in stack các luồng (chẩn đoán).

## 5. Cấu hình (`-D`)
| Tham số | Ý nghĩa |
|---|---|
| `pvtk.width`, `pvtk.height` | Màn hình logic (mặc định 480x720; có thể dùng 540x960) |
| `pvtk.scale` | Phóng to cửa sổ; `auto` = lớn nhất vẫn vừa màn hình. Giá trị lớn hơn màn hình tự bị thu lại (tắt: `-Dpvtk.fit=false`) |
| `pvtk.smooth=true` | Phóng to mượt |
| `pvtk.fontscale` | Hệ số chữ (mặc định tự động theo độ phân giải) |
| `pvtk.font` | Tên font (mặc định Dialog; chữ Hán nên dùng "Microsoft YaHei") |
| `pvtk.loader=false` | Tắt `GameLoader` (sửa lỗi `skip`) |
| `pvtk.dedup=false` | Tắt gộp stack trace lặp |

## 5b. Chọn server
Mặc định ẩn. Mở menu **Option** ở đầu cửa sổ game:
- **Option → IP server**: hiện danh sách để chọn: *Server chính (103.68.254.52)* (cố định) hoặc một IP tùy chỉnh đã lưu.
- **Option → Edit IP...**: **Thêm...** (nhập `IP` hoặc `IP:cổng`) hoặc **Xoá** một IP tùy chỉnh. Server chính không xóa được.
- **Option → Giảm/Tăng/Mặc định cỡ chữ** và nút **A-/A+** (hiện % ở giữa) trên thanh menu: đổi cỡ chữ khi đang chạy, mỗi bước 5% (50%–250%).
- **Option → Font chữ...**: chọn font hệ thống hoặc **Chọn file .ttf/.otf...**, có xem trước. Lưu ở `~/.pvtk2/font.properties`. Một số màn hình game cache bố cục nên có thể cần mở lại màn hình để áp dụng đầy đủ.
- **Option → Hộp thoại "Hãy đợi..."** / **Lỗi "Vận hành lỗi"** (hộp kiểm, mặc định bật): xem Bản 40. Chờ server quá `-Dpvtk.waitsecs` giây (mặc định 10) thì hiện thông báo "Tính năng chưa khả dụng" rồi thoát chờ; lỗi "Vận hành lỗi" của vòng lặp game không đổi sang màn hình lỗi mà báo thông báo và ở lại màn hình trước. Tắt cứng: `-Dpvtk.waitguard=false`, `-Dpvtk.runguard=false`. Lưu ở `~/.pvtk2/guard.properties`.
- Server chính giữ nguyên địa chỉ game tự gọi. IP tùy chỉnh: mọi kết nối socket chuyển sang IP đó; cổng chỉ đổi khi IP có kèm cổng và game đang nối vào cổng 30000.
- Áp dụng cho kết nối MỚI: đổi xong hãy về màn đăng nhập hoặc mở lại game. Lưu ở `~/.pvtk2/server.properties`; đặt trước bằng `-Dpvtk.server=IP[:cổng]`.

## 5c. Chữ và icon sắc nét (vẽ ở độ phân giải thật + AI)
- **Chữ**: mặc định game được vẽ ở độ phân giải thật của cửa sổ (`pvtk.render` = làm tròn lên của `-Scale`; ví dụ `-Scale 1.5` vẽ ở 2x rồi thu nhỏ). Chữ là font vector nên rất nét. Chỉnh tay: `-Render 1..4`. Ảnh không có bản HD được nội suy mượt (tắt: `-Dpvtk.imgsmooth=false`).
- **Icon/ảnh bằng AI (Real-ESRGAN)**: ảnh game là bitmap nhỏ nên cần AI phóng to. Chạy trên máy bạn (cần GPU hỗ trợ Vulkan):
  0. (Tùy chọn, không cần chơi game) `.\scripts-extra\upscale-assets.ps1 -FromResources` xuất sẵn mọi file `.png` trong `resources\` sang `hd\src` (cần chạy `scripts\run-bytecode.ps1` một lần trước). Ảnh nằm trong gói `.pd` thì chỉ xuất được ở bước 1.
  1. `.\scripts\run-bytecode.ps1 -HdDump` rồi chơi, vào nhiều màn hình: mỗi ảnh game giải mã được xuất ra `%USERPROFILE%\.pvtk2\hd\src`.
  2. `.\scripts-extra\upscale-assets.ps1` tự tải Real-ESRGAN (model `realesrgan-x4plus-anime`, x4) và phóng to ảnh mới vào `resources\hd\` (cùng thư mục tài nguyên; ảnh HD cũ ở `%USERPROFILE%\.pvtk2\hd\out` được tự nhập vào). Chạy lại được, chỉ xử lý ảnh mới (`-Force` để làm lại).
  3. `.\scripts\run-bytecode.ps1 -Scale 1.5`: game tự dùng ảnh HD nếu có (tắt: `-NoHd`).
  4. `.\scripts\build-dist.ps1`: đóng gói ảnh HD vào `pvtk.jar` / `PVTK 2.exe` (`-HdDir` để chỉ thư mục khác).
- **Thay hẳn PNG gốc bằng bản HD** (không giữ song song): `.\scripts-extra\apply-hd.ps1` xem trước, `.\scripts-extra\apply-hd.ps1 -Run` thực hiện (sao lưu ảnh gốc vào `data\resources-backup`). Game vẫn thấy kích thước logic cũ, shim tự chia và vẽ nét. Chỉ áp dụng cho file `.png` rời; ảnh trong gói `.pd` vẫn dùng `resources\hd\`.
- Vì sao vào game nhìn không nét bằng file ảnh HD: game vẽ icon ở kích thước logic nhỏ (khoảng 40-50px). Ở `-Scale 1` cửa sổ chỉ có đúng chừng đó điểm ảnh nên ảnh HD bị thu nhỏ lại. Muốn thấy độ nét HD cần nhiều điểm ảnh hơn: `-Scale 1.5` hoặc `-Scale 2` (cửa sổ to hơn). Từ Bản 33 ảnh HD được thu nhỏ bằng lọc chất lượng cao (không còn răng cưa/viền đen).
- Chỉ ảnh game đã được xuất mới có bản HD; ảnh chưa gặp khi chơi sẽ không có. Chữ vẽ bằng font vẫn là vector, không cần AI.

## 5d. Đổi font chữ
Áp dụng cho TOÀN BỘ chữ trong game (chữ vẽ bằng font; chữ nằm trong ảnh thì không đổi).
- Font hệ thống: `.\scripts\run-bytecode.ps1 -Font "Segoe UI"` (hoặc `-Dpvtk.font`).
- File font: `.\scripts\run-bytecode.ps1 -FontFile "C:\fonts\BeVietnamPro-Regular.ttf"` (.ttf/.otf, ưu tiên hơn `-Font`).
- Đóng gói vào exe/jar: `.\scripts\build-dist.ps1 -FontFile "C:\fonts\BeVietnamPro-Regular.ttf"` (hoặc đặt sẵn `resources\fonts\game.ttf`).
- Ký tự mà font không có (ví dụ ◄ ► ở ô "Máy chủ") tự động được vẽ bằng font hệ thống thay vì hiện ô vuông.
- Chữ nhỏ khó đọc (nhất là font hẹp): `-FontMin 15` đặt cỡ chữ tối thiểu, hoặc tăng `-FontScale 1.15`.
- Font phải có glyph tiếng Việt (ă â ê ô ơ ư đ và dấu), nếu thiếu sẽ hiện ô vuông (có cảnh báo trong log). Font rộng/hẹp khác nhau làm lệch bố cục; chỉnh thêm bằng `-FontScale`.
- Hình vỡ nét do game vẽ cảnh vào bộ đệm 320x480 rồi phóng to: bộ đệm này được vẽ ở độ phân giải cao theo `pvtk.offrender` (mặc định theo cỡ cửa sổ; `-Dpvtk.offrender=1` để tắt, dùng khi quá chậm).

## 6. Dữ liệu lưu
`~/.pvtk2/rms` (RecordStore), `~/.pvtk2/fs` (FileConnection), `~/.pvtk2/screenshots`, `~/.pvtk2/badimg`, `~/.pvtk2/crash.log`.

## 7. Giới hạn đã biết
- Không hỗ trợ: âm thanh (`javax.microedition.media`), SMS, camera, PIM, quảng cáo, thanh toán.
- HTTP không tự theo redirect (đúng chuẩn MIDP).
- `setColor(int)` coi alpha = 0 là màu đặc (đúng chuẩn MIDP).
- `Graphics.drawZoomImage` là hàm mở rộng của bản Android; bản này vẽ tại (0,0) của hệ tọa độ hiện tại.

## 8. Chẩn đoán
- Dùng `-Debug`, xem `bytecode\run.log`: log phím/chuột, kết nối mạng, ảnh thiếu.
- Nhấn F12 khi game chạy để xem luồng đang chờ ở đâu.
- Log chứa tên tài khoản (dạng hex) và địa chỉ server, không chia sẻ công khai.
- Ảnh lỗi được lưu ở `~/.pvtk2/badimg`.
