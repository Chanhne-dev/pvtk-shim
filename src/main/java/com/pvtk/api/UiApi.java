package com.pvtk.api;

import javax.microedition.lcdui.DesktopScreen;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import java.util.concurrent.Callable;
import javax.imageio.ImageIO;

import static com.pvtk.api.GameApi.get;
import static com.pvtk.api.GameApi.invoke;

/**
 * Dieu khien bang giao dien: doc chu tren man hinh, bam, go phim, chup anh. Dung cho moi man hinh chua co API rieng
 * (chon nhan vat, menu NPC, nhiem vu, cua hang, kho, thu, to doi...). Toa do theo pixel logic cua game.
 */
public final class UiApi {
    private final GameApi game;

    UiApi(GameApi game) {
        this.game = game;
    }

    /** Cac o co chu dang hien: ui (lop giao dien, so lon nam tren), type, text, x, y, w, h. */
    public List<Map<String, Object>> widgets() throws Exception {
        return GameThread.call(new Callable<List<Map<String, Object>>>() {
            public List<Map<String, Object>> call() throws Exception {
                List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
                Vector<?> list = (Vector<?>) get(game.type("com.hz.ui.UIHandler"), "uiList");
                for (int i = 0; list != null && i < list.size(); i++) {
                    Object ui = list.elementAt(i);
                    if (ui != null) {
                        walk(get(ui, "uiFrame"), i, ((Number) invoke(ui, "getType")).intValue(), 0, out);
                    }
                }
                return out;
            }
        });
    }

    private static void walk(Object w, int ui, int type, int depth, List<Map<String, Object>> out) throws Exception {
        if (w == null || depth > 12 || !(Boolean) invoke(w, "isShow")) {
            return;
        }
        String text = null;
        try {
            text = (String) invoke(w, "getText");
        } catch (NoSuchMethodException e) {
            // o khong co chu
        }
        if (text != null && !text.trim().isEmpty()) {
            Map<String, Object> m = new LinkedHashMap<String, Object>();
            m.put("ui", ui);
            m.put("type", type);
            m.put("text", text);
            m.put("x", invoke(w, "getAbsX"));
            m.put("y", invoke(w, "getAbsY"));
            int[] vm = (int[]) get(w, "vmData");
            m.put("w", vm != null && vm.length > 5 ? vm[4] : 0);
            m.put("h", vm != null && vm.length > 5 ? vm[5] : 0);
            out.add(m);
        }
        Object children = null;
        try {
            children = get(w, "children");
        } catch (NoSuchFieldException e) {
            // o khong chua o con
        }
        if (children instanceof Vector) {
            for (Object child : (Vector<?>) children) {
                walk(child, ui, type, depth + 1, out);
            }
        }
    }

    /** Cac lua chon cua hop/menu tren cung (menu NPC...): index, text. */
    public List<Map<String, Object>> menu() throws Exception {
        List<Map<String, Object>> all = widgets();
        int top = -1;
        for (Map<String, Object> w : all) {
            top = Math.max(top, (Integer) w.get("ui"));
        }
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        for (Map<String, Object> w : all) {
            if ((Integer) w.get("ui") == top) {
                Map<String, Object> m = new LinkedHashMap<String, Object>(w);
                m.put("index", out.size());
                out.add(m);
            }
        }
        return out;
    }

    /** Chon muc thu index trong {@link #menu()}. */
    public void choose(int index) throws Exception {
        List<Map<String, Object>> items = menu();
        if (index < 0 || index >= items.size()) {
            throw new IllegalArgumentException("khong co muc " + index);
        }
        tapCenter(items.get(index));
    }

    /** Bam "Dong y" (yes) hoac nut con lai cua hop xac nhan. false neu khong co hop xac nhan. */
    public boolean confirm(boolean yes) throws Exception {
        String agree = (String) invoke(game.type("com.hz.main.GameText"), "getText", 23);
        String cancel = (String) invoke(game.type("com.hz.main.GameText"), "getText", 4);
        return click(yes ? agree : cancel);
    }

    private void tapCenter(Map<String, Object> w) throws Exception {
        tap((Integer) w.get("x") + (Integer) w.get("w") / 2, (Integer) w.get("y") + (Integer) w.get("h") / 2);
    }

    /** Bam vao diem (x, y). */
    public void tap(final int x, final int y) throws Exception {
        pointer(x, y, true);
        Thread.sleep(80);
        pointer(x, y, false);
    }

    private void pointer(final int x, final int y, final boolean press) throws Exception {
        GameThread.call(new Callable<Object>() {
            public Object call() {
                DesktopScreen.apiPointer(x, y, press);
                return null;
            }
        });
    }

    /** Bam vao o co chu text (khong phan biet hoa thuong), uu tien lop tren cung. false neu khong thay. */
    public boolean click(String text) throws Exception {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("thieu text");
        }
        Map<String, Object> found = null;
        for (Map<String, Object> w : widgets()) {
            if (text.trim().equalsIgnoreCase(String.valueOf(w.get("text")).trim())) {
                found = w;
            }
        }
        if (found == null) {
            return false;
        }
        tapCenter(found);
        return true;
    }

    /** Nhan roi nha phim J2ME (vi du -6 phim mem trai, -7 phim mem phai, 48..57 so). */
    public void key(final int code) throws Exception {
        GameThread.call(new Callable<Object>() {
            public Object call() {
                DesktopScreen.apiKey(code, true);
                return null;
            }
        });
        Thread.sleep(80);
        GameThread.call(new Callable<Object>() {
            public Object call() {
                DesktopScreen.apiKey(code, false);
                return null;
            }
        });
    }

    /** Dong lop giao dien tren cung. */
    public void close() throws Exception {
        GameThread.call(new Callable<Object>() {
            public Object call() throws Exception {
                return invoke(game.type("com.hz.ui.UIHandler"), "closeTopUI");
            }
        });
    }

    /** Anh man hinh game, PNG ma hoa base64. */
    public String screenshot() throws Exception {
        BufferedImage image = DesktopScreen.apiSnapshot();
        if (image == null) {
            throw new IllegalStateException("chua co man hinh");
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "png", out);
        return Base64.getEncoder().encodeToString(out.toByteArray());
    }
}
