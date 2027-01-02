# API cho plugin

Có sẵn nhóm **game** (di chuyển, túi đồ, vật phẩm, NPC). Chưa có tính năng tự động (AI chiến đấu, cày, nuôi acc...): người phát triển viết plugin để thêm.

## Bật API (mặc định tắt)
- Chạy từ mã nguồn: `.\scripts\run-bytecode.ps1 -Api` (đổi cổng: `-ApiPort 9000`).
- Bản exe/jar: tạo `userdata\api.properties` gồm `enabled=true` và (tùy chọn) `port=8765`.

API chỉ nghe trên `127.0.0.1` và chặn trình duyệt. **Mặc định không cần mã**: mọi chương trình trên máy này đều điều khiển được. Muốn bắt buộc mã thì thêm `auth=true` vào `api.properties` (hoặc `-Dpvtk.apiauth=true`), rồi gửi header `Authorization: Bearer <api-token.txt>`.

## Đường dẫn
| Yêu cầu | Ý nghĩa |
|---|---|
| `GET /api/status` | phiên bản và nhóm nào đã có plugin |
| `POST /api/game/{action}` | điều khiển nhân vật (xem dưới) |
| `POST /api/login/start` | đăng nhập (`account`, `password`), chỉ ở màn hình chính |
| `POST /api/account/{action}` | quản lý tài khoản |
| `POST /api/move/{action}` | di chuyển |
| `POST /api/combat/{action}` | chiến đấu (có sẵn, xem dưới) |
| `POST /api/farm/{action}` | cày |
| `POST /api/raise/{action}` | nuôi tài khoản |

Tham số gửi dạng form (`a=1&b=2`). Chưa có plugin thì trả `501`.

```powershell
$h = @{ Authorization = "Bearer $(Get-Content .\userdata\api-token.txt)" }
Invoke-RestMethod http://127.0.0.1:8765/api/status -Headers $h
```

## Viết plugin
1. Tạo lớp `implements com.pvtk.api.Feature`, `name()` trả một trong `login, account, move, combat, farm, raise`.
2. Ghi tên lớp đầy đủ vào file `META-INF/services/com.pvtk.api.Feature` trong jar.
3. Đặt jar vào `plugins\` trong thư mục dữ liệu rồi mở lại game.

`ApiContext.gameLoader()` cho phép truy cập lớp game đang chạy. Plugin có **toàn quyền** trên máy, chỉ dùng plugin bạn tin tưởng.
Không lưu mật khẩu dạng chữ thường. Tự động hóa có thể trái điều khoản của server game và làm tài khoản bị khóa.

## Điều khiển nhân vật

Chỉ dùng được sau khi đã vào game. Mỗi việc chạy trên luồng game, lần lượt từng việc.

| HTTP `POST /api/game/...` | Java `context.game()` | Tham số | Kết quả |
|---|---|---|---|
| `state` | `state()` | | `id, name, x, y, mapColumns, mapRows` |
| `move` | `moveTo(x, y)` | `x, y` (ô bản đồ) | `ok` |
| `stop` | `stop()` | | |
| `npcs` | `npcs()` | | danh sách `id, name, x, y` |
| `talk` | `talk(npcId)` | `npc` | `ok` |
| `open-bag` | `openBag()` | | `ok` |
| `bag` | `bag()` | | danh sách `slot, id, name, quantity, price` |
| `equipment` | `equipment()` | | đồ đang mặc |
| `equip` | `equip(slot)` | `slot` lấy từ `bag` | `ok` |
| `unequip` | `unequip(slot)` | `slot` lấy từ `equipment` | `ok` |
| `use` | `use(slot)` | `slot` | `ok` |
| `sell` | `sell(slot, quantity)` | `slot`, `quantity` (bỏ trống = cả chồng) | `ok` |

- `move` trả `ok` khi **bắt đầu** đi được; muốn biết đã tới chưa thì đọc `state`.
- Nên đi tới cạnh NPC rồi mới `talk`. Menu NPC hiện trên màn hình.
- `sell` và một số vật phẩm vẫn hiện **hộp xác nhận của game**; yêu cầu chờ đến khi bạn chọn.
- `ok = false`: game từ chối.

Mã lỗi: `400` tham số sai, `401` sai mã (khi bật `auth`), `409` chưa vào game hoặc game lỗi, `501` chưa có plugin.

### Ví dụ PowerShell
```powershell
$h = @{ Authorization = "Bearer $(Get-Content .\userdata\api-token.txt)" }
$u = "http://127.0.0.1:8765/api/game"
Invoke-RestMethod -Method Post "$u/bag" -Headers $h
Invoke-RestMethod -Method Post "$u/move" -Headers $h -Body @{ x = 10; y = 12 }
Invoke-RestMethod -Method Post "$u/equip" -Headers $h -Body @{ slot = 20 }
```

### Ví dụ plugin Java
```java
import com.pvtk.api.*;
import java.util.Map;

public class MoveFeature implements Feature {
    private GameApi game;
    public String name() { return "move"; }
    public void init(ApiContext context) { game = context.game(); }
    public String handle(String action, Map<String, String> p) throws Exception {
        return "{\"ok\":" + game.moveTo(Integer.parseInt(p.get("x")), Integer.parseInt(p.get("y"))) + "}";
    }
}
```
Biên dịch với `dist\pvtk.jar` trong classpath (`javac -cp dist\pvtk.jar MoveFeature.java`).

## Chiến đấu

| HTTP `POST /api/combat/...` | Java `context.game().combat()` | Tham số |
|---|---|---|
| `state` | `state()` | |
| `skills` | `skills()` | |
| `attack` | `attack(target)` | `target` |
| `skill` | `skill(skillId, target)` | `skill`, `target` |
| `item` | `item(slot, target)` | `slot` (từ `game/bag`), `target` |
| `escape` | `escape()` | |
| `auto` | `auto(on)` | `on=1` bật, `on=0` tắt |

- `state`: `inBattle`, `canOrder`, `round`, `auto`, `actor` (vị trí đang tới lượt), `units` (`position, name, hp, hpMax, mp, mpMax, dead, me`). `hpMax`/`mpMax` là `null` nếu game không cho biết: kiểm tra trước khi chia.
- `target` là `position` trong `units`.
- Chỉ ra lệnh khi `canOrder = true`, nếu không sẽ nhận `409`. Có pet thì sau lệnh của bạn là lượt ra lệnh cho pet.
- `ok` nghĩa là lệnh **đã gửi**; kết quả xem ở `state` lượt sau.
- Game không có lệnh phòng thủ nên không có API này.
- Plugin đăng ký tên `combat` sẽ **thay** nhóm có sẵn; bot AI nên dùng tên khác (ví dụ `farm`).

### Ví dụ một lượt (PowerShell)
`units` gồm cả đồng đội và pet, API chưa tự phân phe. Hãy xem `position` rồi mới chọn mục tiêu.

```powershell
$c = "http://127.0.0.1:8765/api/combat"
$s = Invoke-RestMethod -Method Post "$c/state" -Headers $h
$s.units | Format-Table position, name, hp, hpMax, dead, me
if ($s.canOrder) {
  Invoke-RestMethod -Method Post "$c/attack" -Headers $h -Body @{ target = 5 }   # thay 5 bằng position của địch
}
```

## Nhiều phiên: mở game từ ngoài

Chạy trình quản lý rồi giữ cửa sổ này mở (đóng nó sẽ đóng mọi phiên):

```powershell
.\scripts\run-bytecode.ps1 -Manager
# hoặc: java -cp dist\pvtk.jar com.pvtk.api.SessionManager
```

Địa chỉ `http://127.0.0.1:8760` (chỉ cần mã `manager-token.txt` khi bật `auth=true`).

| Yêu cầu | Ý nghĩa |
|---|---|
| `POST /ping` (`server`) | kiểm tra server game: `ok`, `ms` (cổng mặc định 30000) |
| `POST /sessions` (`id`, `server`, `account`, `password`, `line`, đều tùy chọn) | mở một phiên; có `account` thì đăng nhập, trả danh sách máy chủ; có `line` thì vào máy đó |
| `GET /sessions` | danh sách `id, server, alive, port` |
| `POST /sessions/{id}/{nhóm}/{action}` | điều khiển **riêng** một phiên |
| `POST /sessions/a,b/{nhóm}/{action}` | điều khiển vài phiên cùng lúc |
| `POST /sessions/all/{nhóm}/{action}` | điều khiển **tất cả** |
| `DELETE /sessions/{id}` (hoặc `all`) | đóng phiên |

- Mỗi phiên có dữ liệu riêng ở `sessions\<id>\`, log ở `session.log`. Mở lại cùng `id` sẽ dùng lại dữ liệu đó.
- Tối đa 8 phiên (`-Dpvtk.maxsessions`). Mỗi phiên là một game riêng, tốn RAM tương ứng.
- `server` là IP của server đăng nhập, `line` là máy chủ game, `character` là tên hoặc id nhân vật.
- Trình quản lý không ghi mật khẩu ra đĩa, nhưng game tự lưu tài khoản trong thư mục phiên như khi chơi bình thường. Đừng chia sẻ thư mục `sessions\`.
- Lệnh `move`, `attack`... gửi cho nhiều phiên dùng cùng tham số; `slot`, `target` mỗi phiên có thể khác nhau.

```powershell
$h = @{ Authorization = "Bearer $(Get-Content .\userdata\manager-token.txt)" }
$m = "http://127.0.0.1:8760/sessions"
$pw = (Get-Credential -UserName "taikhoan1" -Message "Mat khau").GetNetworkCredential().Password
Invoke-RestMethod -Method Post $m -Headers $h -Body @{ id = "acc1"; server = "123.30.142.219"; account = "taikhoan1"; password = $pw }
Invoke-RestMethod -Method Post "$m/acc1/game/state" -Headers $h
Invoke-RestMethod -Method Post "$m/all/combat/auto" -Headers $h -Body @{ on = 1 }
Invoke-RestMethod -Method Delete "$m/all" -Headers $h
```

## Ping và danh sách máy chủ

| Yêu cầu | Tham số | Kết quả |
|---|---|---|
| `POST /ping` (trình quản lý) hoặc `POST /api/login/ping` | `server` = `IP[:cổng]` | `server, ok, ms` |
| `POST /api/login/servers` | | danh sách `key, area, name, state, status` |
| `POST /api/login/select` | `line` = `key` hoặc tên máy | `ok` |

Ping chỉ đo thời gian mở kết nối TCP, không gửi dữ liệu. Danh sách máy chủ do server game gửi **sau khi đăng nhập**.

```powershell
Invoke-RestMethod -Method Post http://127.0.0.1:8760/ping -Headers $h -Body @{ server = "123.30.142.219" }
$r = Invoke-RestMethod -Method Post $m -Headers $h -Body @{ id = "acc1"; server = "123.30.142.219"; account = "taikhoan1"; password = $pw }
$r.servers | Format-Table key, area, name, status
Invoke-RestMethod -Method Post "$m/acc1/login/select" -Headers $h -Body @{ line = $r.servers[0].key }
```

## Giao diện: mọi màn hình chưa có API riêng

`POST /api/ui/{action}` (Java: `context.game().ui()`). Dùng cho chọn nhân vật, menu NPC, nhiệm vụ, cửa hàng, kho, thư, tổ đội...

| action | Tham số | Kết quả |
|---|---|---|
| `widgets` | | các ô có chữ: `ui, type, text, x, y, w, h` |
| `click` | `text` | bấm ô có đúng chữ đó; `ok=false` nếu không thấy |
| `tap` | `x, y` | bấm tại điểm |
| `key` | `code` | phím J2ME (`-6`, `-7`, `48`..`57`...) |
| `close` | | đóng lớp trên cùng |
| `screenshot` | | `png` (base64) |

Ô chỉ có hình (icon vật phẩm) không có trong `widgets`: xem `screenshot` rồi dùng `tap`.

```powershell
$u = "http://127.0.0.1:8765/api/ui"
Invoke-RestMethod -Method Post "$u/widgets" -Headers $h | Format-Table text, x, y
Invoke-RestMethod -Method Post "$u/click" -Headers $h -Body @{ text = "Trở về" }
$png = (Invoke-RestMethod -Method Post "$u/screenshot" -Headers $h).png
[IO.File]::WriteAllBytes("$PWD\man-hinh.png", [Convert]::FromBase64String($png))
```

## Thông tin và sự kiện

`POST /api/info/{action}` (Java: `context.game().info()`).

| action | Kết quả |
|---|---|
| `status` | `stage, connected, waiting, inBattle, inGame, windows` |
| `char` | `id, name, level, exp, hp, hpMax, mp, mpMax, knb, leaf, silver, pet` |
| `missions` | `id, name, status, complete` |
| `events` (`since`) | `seq, type, value`; `type` là `battle, connected, inGame, windows, dead` |

Gọi `events` lần đầu để bắt đầu theo dõi, các lần sau gửi `since` = `seq` lớn nhất đã nhận. Trong `combat/state`, mỗi đơn vị có thêm `enemy`.

## Chọn nhân vật

| Yêu cầu | Tham số | Kết quả |
|---|---|---|
| `POST /api/login/characters` | | danh sách `id, name, level` |
| `POST /api/login/character` | `character` = tên hoặc id | `ok` (đã gửi lệnh vào game) |

Chỉ dùng được ở màn chọn nhân vật (sau `login/select`). Xem đã vào game chưa bằng `info/status` (`inGame`).

```powershell
Invoke-RestMethod -Method Post $m -Body @{ id = "acc1"; account = "taikhoan1"; password = $pw; line = "1/2"; character = "TenNhanVat" }
Invoke-RestMethod -Method Post "$m/acc1/login/characters"
```

## Mở trình quản lý bằng file exe

```powershell
Start-Process "PhongVanTruyenKy1.exe" -ArgumentList "--manager"
# tuy chon: "-Dpvtk.managerport=8760" "-Dpvtk.apiauth=true"
```
Bản exe mở từng phiên bằng chính file exe, không cần `java.exe`. Dữ liệu ở `userdata` cạnh exe.

| Yêu cầu | Kết quả |
|---|---|
| `GET /manager/status` | `ok, version, sessions, max` |
| `POST /manager/shutdown` | đóng mọi phiên và thoát |
| `GET /sessions` | phiên đã tắt có thêm `exitCode`, `reason` (vài dòng cuối log) |

`POST /sessions` nhận thêm `width`, `height` (kích thước màn hình game) và `scale` (độ phóng cửa sổ, `auto` hoặc số).

## Định dạng trả về và mã lỗi

- Lệnh qua trình quản lý được **bọc theo ID phiên**: `{"acc1": {...}}`, kể cả khi chỉ có một phiên. Gọi thẳng vào phiên (`/api/...`) thì không bọc.
- Một phiên bị lỗi: mã HTTP là mã lỗi của phiên đó. Nhiều phiên và có phiên lỗi: `207`, xem từng mục.
- `POST /sessions`: `207` nếu phiên đã mở nhưng đăng nhập, chọn máy hoặc nhân vật thất bại.
- `400` tham số sai, `401` sai mã (khi bật `auth`), `403` bị chặn, `404` không có đường dẫn, `409` game chưa ở đúng màn, `410` phiên đã tắt, `501` chưa có plugin, `502` không gọi được phiên.

## Giai đoạn (`info/status`)

`stage` là số, `stageName` là tên. `line`, `lineId` là máy chủ đang chọn (kể cả khi chọn bằng tay trong game).

| stage | stageName | Ý nghĩa |
|---|---|---|
| 1, 2, 4 | `LOGO`, `INIT`, `TITLE_MOVIE` | đang khởi động |
| 5 | `MAIN_MENU` | màn hình chính, đăng nhập được |
| 8 | `GAME_AREA_LINE` | chọn máy chủ |
| 6 | `CHAR_LIST` | chọn nhân vật |
| 11, 12, 15, 16 | `LOGIN_WAIT`, `JUMP_MAP_WAIT`, `MAP_IMAGE`, `LOGIN_MAP_IMAGE` | đang tải |
| 20 | `WORLD` | trong game |
| 30, 31 | `BATTLE_START`, `BATTLE` | trong trận |
| 127 | `ERROR` | lỗi |

## Menu NPC, hộp xác nhận

| `POST /api/ui/...` | Tham số | Ý nghĩa |
|---|---|---|
| `menu` | | mục của cửa sổ trên cùng: `index, text, ...` |
| `choose` | `index` | chọn mục |
| `confirm` | `yes` = 1 hoặc 0 | đồng ý hoặc hủy hộp xác nhận; `ok=false` nếu không có hộp |

Lệnh làm hiện hộp xác nhận (bán đồ...) **chờ** đến khi hộp được trả lời: gửi `confirm` bằng một yêu cầu khác.

## Nhiệm vụ

| `POST /api/mission/...` | Tham số | Kết quả |
|---|---|---|
| `list` | | `id, name, desc, complete, mapId, npcId, goals[type, text, have, need]` |
| `offers` | `npc` | nhiệm vụ NPC đang giữ, thêm `status` (nên `game/talk` trước) |
| `accept` | `npc, mission` | `ok` |
| `submit` | `npc, mission, reward` | `ok`; `reward` chỉ cần khi có quà tự chọn |
| `path` | `mission` | tự đi tới mục tiêu |

## Bản đồ

`game/state` có thêm `mapId`, `map`. `POST /api/game/go` (`map`, `npc`) tự đi tới NPC ở bản đồ bất kỳ.

## Nhân vật

`login/characters` trả `slot, id, name, level, class, map`.

