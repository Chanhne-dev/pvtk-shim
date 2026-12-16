# pvtk-desktop: lop J2ME chay tren Java desktop

Thay phan "cau noi Android" cua game (javax.microedition.*, com.lori.*) bang ban chay tren Java2D/Swing.
Code game (com.hz.*) giu nguyen.

## Cai dat
1. Giai nen goi nay, mo PowerShell tai thu muc vua giai nen.
2. `powershell -ExecutionPolicy Bypass -File .\apply.ps1 -Dest "F:\source-code\Java\pvtk-desktop"`
3. Chep tai nguyen game vao `src\main\resources` (ani, common, logo, map, ui, jad.properties, p.ini...).
4. Chay:
   - Khong can Maven: `powershell -ExecutionPolicy Bypass -File .\build-run.ps1 -Dest "F:\source-code\Java\pvtk-desktop"`
     (them `-Width 800 -Height 480 -Scale 1.5` de doi kich thuoc; `-BuildOnly` chi bien dich).
   - Maven: `cd F:\source-code\Java\pvtk-desktop` roi `mvn compile exec:exec` (pom.xml chua chay thu).

## Phim
| Phim may tinh | Phim J2ME |
|---|---|
| Mui ten | UP/DOWN/LEFT/RIGHT (-1..-4) |
| Enter | FIRE (-5) |
| F1 | Soft trai (-6) |
| F2 hoac Esc | Soft phai (-7) |
| Backspace hoac F3 | Clear (-8) |
| 0-9, numpad 0-9, * , # | phim so |
| Chu cai khac | ma ky tu |
Chuot = cham man hinh (pointerPressed/Released/Dragged).

## Cau hinh (-D)
pvtk.width, pvtk.height (man hinh logic, mac dinh 480x320), pvtk.scale (phong to cua so, mac dinh 2),
pvtk.smooth=true (phong to muot), pvtk.font=<ten font> (mac dinh Dialog; chu Han nen dung "Microsoft YaHei").

## Du lieu luu
~/.pvtk/rms (RecordStore), ~/.pvtk/fs (FileConnection: file:///root1/..., file:///SDCard/...),
~/.pvtk/screenshots, ~/.pvtk/sjolani.

## Da biet / gia dinh
- Graphics.drawZoomImage(image, w, h, isRate) la ham mo rong cua ban Android; ban nay ve tai (0,0) cua he toa do hien tai.
  Neu ban goc ve o vi tri khac, sua trong Graphics.java.
- Alpha: setColor(int) coi alpha = 0 la mau dac (dung chuan MIDP); alpha != 0 duoc ton trong.
- HTTP khong tu theo redirect (dung chuan MIDP). Doi trong HttpConnectionImpl neu game can.
- Khong ho tro: am thanh (javax.microedition.media), SMS, camera, PIM, quang cao, thanh toan.
- ViewCompat/InputDeviceCompat/HTTP la lop chi chua hang so, co the thay bang gia tri truc tiep trong code game.

## Chan doan khi game khong hien nut / khong dang nhap duoc
- `build-run.ps1 -Debug` : in them log phim/chuot, `setCurrent`, moi ket noi mang (`MO KET NOI`, `KET NOI LOI`), anh thieu (`THIEU ANH`). Log ghi vao `<Dest>\run.log`.
- Trong luc game chay nhan **F12** de in stack cac luong (game dang cho server, dang ket o dau).
- Thu man hinh doc: `-Width 320 -Height 480 -Scale 1` (hoac `-Scale 2`).

## Cap nhat shim vao du an (QUAN TRONG)
build-run.ps1 bien dich ma nguon trong <Dest>\src\main\java, KHONG phai trong thu muc pvtk-shim. Khi nhan ban shim moi, chep de len du an:
    Copy-Item -Recurse -Force .\src\main\java\* "F:\source-code\Java\pvtk-desktop\src\main\java\"
Sau do chay fix-worker.ps1 (viet lai Worker.run) roi build-run.ps1.

## Log mang (ban 11)
Voi -Debug: moi socket in `dang ket noi` / `DA KET NOI` / `KET NOI THAT BAI`, tung goi `SEND`/`RECV` (hex 48 byte dau), `SERVER DONG KET NOI (EOF)`, `LOI DOC/GHI`, `dong (game goi close)`.
fix-worker.ps1 nay vua viet lai Worker.run() vua Tool.urlDecode(String).

## Ban 12
Socket theo ngu nghia MIDP: dong InputStream/OutputStream KHONG dong socket; chi `SocketConnection.close()` moi dong.

## Ban 13
fix-worker.ps1 them: bo `break;` thua trong com.hz.net.OutPut.run() (luong gui thoat ngay, dong stream truoc khi ghi goi dau tien).

## Ban 14: chay BYTECODE goc (khong dung ma jadx)
Ma jadx bien dich duoc nhung co the sai logic o nhieu cho (mat i++, break thua...). Cach chac hon: chuyen classes.dex -> jar bang dex2jar roi chay thang bytecode goc tren shim.
    powershell -ExecutionPolicy Bypass -File .\run-bytecode.ps1 -Dest "F:\source-code\Java\pvtk-desktop" `
        -Dex2Jar "F:\tools\dex-tools" -Dex "F:\source-code\Java\pvtk\apk_raw\classes.dex" -Width 320 -Height 480 -Scale 1 -Debug
Lan sau khong can -Dex2Jar / -Dex (jar nam o <Dest>\bytecode\classes.jar). -NoVerify neu gap VerifyError.
Da kiem tra tren classes.dex that: 2164 tham chieu ham/field cua bytecode game toi lop ngoai game deu khop shim (chi AndAdvertisement lay tu jar).

## Ban 15
- Them `DedupStream`: stack trace lap lai chi in 1 lan (+ "lap lai y het N lan"). Tat: `-Dpvtk.dedup=false`.
- `run-bytecode.ps1`: them `-Enjarify <thu muc google/enjarify>` (chuyen dex->jar bang enjarify, xu ly try/catch chinh xac hon dex2jar) va `-Diag` (in bang ngoai le cua GameView.drawFragmentBox ra bytecode\GameView.javap.txt).

## Ban 16
- Anh loi (`DU LIEU ANH KHONG HOP LE`) nay in 24 byte dau + ly do, luu vao `~/.pvtk/badimg/*.bin`; neu du lieu co header thua truoc PNG/JPEG/GIF thi tu bo qua header.
- Do phan giai HD: `-Width 720 -Height 1280 -Scale 0.75` (hoac 540x960 scale 1). Giao dien .ui tu co gian theo SCREEN_WIDTH/HEIGHT.

## Ban 17
- Sua loi goc anh/hoat anh nhan vat: game doc goi `.pd` bang `DataInputStream.skip(n)+readFully`; tren Java SE stream tai nguyen la BufferedInputStream nen `skip` co the bo qua it hon n byte -> du lieu lech -> "DU LIEU ANH KHONG HOP LE". Them `GameLoader` (boc stream de skip luon du n byte). Tat: `-Dpvtk.loader=false`.
- `Graphics.drawRegion`: vung nguon ngoai anh khong con nem loi, ma cat lang le nhu Android.

## Ban 18 (chu net hon)
- Co chu tu dong theo do phan giai (`Config.FONT_SCALE`: 320x480 -> 1.0, 720x1280 -> 2.25). Chinh tay: `-Dpvtk.fontscale=1.5`.
- Thu nho / ti le le dung noi suy muot (bicubic/bilinear) thay vi nearest; ti le nguyen van giu pixel net.
- Khuyen nghi: de cua so dung 1:1 (`-Scale 1`) vi chu ve o do phan giai that: vi du `-Width 540 -Height 960 -Scale 1`.
- Ban 19: co chu tu dong giam (base^0.6). Them tham so `-FontScale <so>` cho run-bytecode.ps1 / build-run.ps1 (vd 1.1 = nho hon, 1.5 = to hon; 1 = co goc).

## Can chuan bi de tu build
Repo KHONG chua code/tai nguyen game: cac thu muc `data\`, `resources\`, `bytecode\`, `tools\` de trong (chi co README).
Ban can:
1. **File `pvtk.apk` hop le** cua game WorldOL (tu chuan bi).
2. **JDK 17+** (javac, jar, jpackage) trong PATH.
3. **Python 3** (cho enjarify) va **git hoac mang** (lan dau tu tai enjarify).
4. Windows PowerShell.

## Cac buoc
1. `.\extract-apk.ps1 -Apk "C:\duong\dan\pvtk.apk"` : tao `data\`, `resources\`, `bytecode\classes.jar`.
2. Chay thu: `.\run-bytecode.ps1 -Width 480 -Height 720 -Scale 1` (them `-Debug` de co log, `-FontScale 1.1` chinh co chu).
3. Dong goi: `.\build-dist.ps1 -Version 1.0.0` -> `dist\pvtk.jar` (chay `java -jar pvtk.jar`) va `dist\PvtkShim\PvtkShim.exe` (+ `dist\PvtkShim-win64.zip`). JAR/EXE chua TOAN BO code game + tai nguyen, chay doc lap.
4. Release (build tren may, khong tu dong tren GitHub):
   `gh release create v1.0.0 dist\pvtk.jar dist\PvtkShim-win64.zip --title "v1.0.0"`
   Luu y: ban Release chua code va tai nguyen cua game -> dang cong khai co the vi pham ban quyen; nen de Release o che do private/draft neu khong co quyen phan phoi.
5. Don thu muc cu: `.\cleanup.ps1` (xem truoc) roi `.\cleanup.ps1 -Run`.
Loi khoi dong EXE duoc ghi o `%USERPROFILE%\.pvtk\crash.log`.
