# Changelog / Nhật ký cập nhật / 更新日志

Phiên bản shim đánh số theo "Bản" nội bộ (11 → 25). / 内部版本号 11 → 25。 / Internal build numbers 11 → 25.

## Mới nhất / 最新 / Latest
- **Repo layout**: `README.md` song ngữ gọn, tài liệu riêng từng ngôn ngữ trong `docs/` (vi, en, zh), changelog tách ra file này. / README 精简三语，分语言文档置于 `docs/`，更新日志独立。 / Short trilingual README, per-language docs in `docs/`, changelog split out.
- **Đóng gói / 打包 / Packaging**: `build-dist.ps1` tạo `pvtk.jar` + `PvtkShim.exe` chứa toàn bộ code và tài nguyên game; `Main` ghi `%USERPROFILE%\.pvtk\crash.log` và hiện hộp thoại khi thiếu dữ liệu. / 生成内含全部代码与资源的 JAR/EXE；启动失败时写 crash.log 并弹窗。 / Builds a self-contained JAR/EXE; startup failures are logged and shown in a dialog.
- **`extract-apk.ps1`**: trích xuất `data\`, `resources\`, `bytecode\classes.jar` từ APK; thay `setup.ps1`. / 从 APK 解包，取代 `setup.ps1`。 / Extracts from the APK; replaces `setup.ps1`.
- **Thư mục trống / 空目录 / Empty folders**: `data\ resources\ bytecode\ tools\` chỉ có README; `.gitignore` chặn tài sản game. / 仅含说明文件，`.gitignore` 排除游戏资产。 / README only; `.gitignore` excludes game assets.
- **Không build trên GitHub / 不在 GitHub 构建 / No GitHub CI**: đã xóa workflow; build trên máy rồi `gh release create`. / 已删除 workflow，本机构建后发布。 / Workflow removed; build locally, then `gh release create`.
- **Dọn dẹp / 清理 / Cleanup**: `cleanup.ps1` (xem trước, `-Run` chuyển vào Thùng rác). Đã xóa `apply.ps1`, `build-run.ps1`, `fix-jadx.ps1`, `fix-worker.ps1`, `pom.xml`. / 预览后 `-Run` 移入回收站；已删除旧脚本。 / Dry run, `-Run` sends to Recycle Bin; old scripts removed.
- **VS Code**: `.vscode/settings.json` thêm `bytecode/classes.jar` vào `referencedLibraries` (hết lỗi `GameListener` / `GooglePayListener` / `CameraListener`). / 添加 referencedLibraries，消除类型无法解析的报错。 / Adds referencedLibraries, fixing the unresolved-type errors.

## Bản 19
- Cỡ chữ tự động giảm (`base^0.6`); thêm `-FontScale`. / 自动字号减小，新增 `-FontScale`。 / Smaller automatic font scale; added `-FontScale`.

## Bản 18 (chữ nét hơn / 字更清晰 / sharper text)
- `Config.FONT_SCALE` tự động theo độ phân giải; chỉnh tay `-Dpvtk.fontscale`. / 按分辨率自动字号。 / Automatic font scale.
- Nội suy bicubic/bilinear khi tỉ lệ lẻ hoặc thu nhỏ; tỉ lệ nguyên giữ pixel nét. / 非整数缩放使用双三次/双线性插值。 / Bicubic/bilinear for fractional or shrink scales.
- Khuyên dùng `-Scale 1`, ví dụ `-Width 540 -Height 960 -Scale 1`. / 推荐 `-Scale 1`。 / `-Scale 1` recommended.

## Bản 17
- Sửa gốc lỗi ảnh/hoạt ảnh nhân vật: `BufferedInputStream.skip` có thể bỏ qua ít byte hơn yêu cầu. Thêm `GameLoader` (tắt: `-Dpvtk.loader=false`). / 修复图片/角色动画损坏：`skip` 可能少跳字节，新增 `GameLoader`。 / Fixed corrupted images/animations: `skip` could skip fewer bytes; added `GameLoader`.
- `Graphics.drawRegion`: vùng nguồn ngoài ảnh được cắt lặng lẽ như Android. / 超出图片的源区域静默裁剪。 / Out-of-image source regions are silently clipped.

## Bản 16
- Ảnh lỗi in 24 byte đầu + lý do, lưu `~/.pvtk/badimg/*.bin`; tự bỏ header thừa trước PNG/JPEG/GIF. / 坏图记录前 24 字节并保存，自动跳过多余头部。 / Bad images log head bytes and are dumped; stray prefixes are skipped.
- HD: `-Width 720 -Height 1280 -Scale 0.75` (hoặc 540x960 scale 1). / 高清分辨率示例。 / HD examples.

## Bản 15
- `DedupStream`: stack trace lặp chỉ in một lần (tắt: `-Dpvtk.dedup=false`). / 重复堆栈只打印一次。 / Repeated stack traces printed once.
- `-Enjarify` (chuyển dex→jar chính xác hơn dex2jar với try/catch) và `-Diag`. / 使用 enjarify 转换，新增 `-Diag`。 / enjarify conversion and `-Diag`.

## Bản 14: chạy bytecode gốc / 运行原始字节码 / original bytecode
- Thay mã jadx (có thể sai logic) bằng `classes.dex` → jar. Đã đối chiếu 2164 tham chiếu hàm/field với shim. / 弃用 jadx 源码，改用 dex→jar；2164 个引用已与 shim 核对。 / Replaces jadx source with dex→jar; 2164 references checked against the shim.

## Bản 13
- Bỏ `break;` thừa trong `com.hz.net.OutPut.run()` (luồng gửi thoát sớm). / 移除多余 `break;`。 / Removed a stray `break;`. *(đường jadx cũ / 旧 jadx 路线 / legacy jadx path)*

## Bản 12
- Socket theo ngữ nghĩa MIDP: đóng stream không đóng kết nối; chỉ `SocketConnection.close()`. / 关闭流不关闭连接。 / Closing streams does not close the connection.

## Bản 11
- Log mạng với `-Debug`: `SEND`/`RECV`, kết nối, EOF, lỗi đọc/ghi. / 网络日志。 / Network logging.
