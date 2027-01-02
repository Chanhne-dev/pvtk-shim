# Nhật ký cập nhật

[English](en.md) | [中文](zh.md) | [README](../README.vi.md)

Nhật ký API của nhánh `api_1`. Chỉ ghi các thay đổi liên quan đến API.

## Commit 11 (`dba934c`)
- Sửa `combat/state` và `info/char` trả `hpMax`, `mpMax` = 0 cho nhân vật và pet (tính theo chỉ số như game).
- Bổ sung API theo yêu cầu: nhân vật (slot, lớp, map), máy chủ đang chọn và tên giai đoạn, kích thước cửa sổ, mở trình quản lý bằng `exe --manager`, menu NPC, nhiệm vụ (tiến độ, nhận, trả, tự đi), đi liên bản đồ, xác nhận/hủy hộp thoại, mã lỗi HTTP, lý do phiên tắt, kiểm tra/tắt trình quản lý.
- API mặc định không cần mã (`auth=true` để bắt buộc); API xem và chọn nhân vật, lệnh mở phiên nhận thêm `character`.
- API giao diện (đọc chữ, bấm, phím, đóng, chụp màn hình), thông tin nhân vật, trạng thái, nhiệm vụ, sự kiện; `combat/state` có thêm `enemy`.
- API ping server game, lấy danh sách máy chủ và chọn máy chủ; lệnh mở phiên nhận `server`, `account`, `password`, `line` để đăng nhập và vào máy đã chọn.

## Commit 9 (v35.6.0)
- Trình quản lý phiên (`run-bytecode.ps1 -Manager`): mở nhiều game từ ngoài với server và tài khoản chỉ định, mỗi phiên một ID, điều khiển riêng hoặc chung; thêm `/api/login/start`.
- API chiến đấu: trạng thái trận, kỹ năng, đánh, dùng kỹ năng/vật phẩm, bỏ chạy, tự đánh (`/api/combat/...`, `GameApi.combat()`).
- API điều khiển nhân vật: di chuyển, mở túi đồ, mặc/tháo/dùng/bán vật phẩm, NPC (`/api/game/...` và `GameApi` cho plugin); tài liệu `docs/API.md`.
- Thêm khung API cục bộ cho plugin (đăng nhập, tài khoản, di chuyển, chiến đấu, cày, nuôi acc), mặc định tắt; chưa kèm tính năng nào. Xem `docs/API.md`.
