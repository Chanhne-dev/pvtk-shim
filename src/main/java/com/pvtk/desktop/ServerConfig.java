package com.pvtk.desktop;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Chon server game: "server chinh" (IP co dinh) hoac mot IP tuy chinh trong danh sach (them/xoa duoc).
 * Luu o ~/.pvtk/server.properties (mode, selected, list). Dat truoc bang -Dpvtk.server=host[:port] (them + chon).
 * Che do chinh: giu nguyen dia chi game tu goi. Tuy chinh: moi socket://host:port bi doi host sang host da chon;
 * port chi bi doi neu muc da chon co kem port VA game dang noi vao cong vao (30000).
 */
public final class ServerConfig {
    /** IP server chinh, co dinh. */
    public static final String MAIN_HOST = "123.30.142.219";
    /** Cong vao cua server chinh. */
    public static final int MAIN_PORT = 30000;

    private static final File FILE = new File(Config.HOME, "server.properties");
    private static final List<String> LIST = new ArrayList<String>();
    private static String selected = ""; // "" = server chinh
    private static String selHost = "";
    private static int selPort;

    static {
        load();
    }

    private ServerConfig() {
    }

    public static synchronized boolean isCustom() {
        return selected.length() > 0;
    }

    /** Muc dang chon ("" = server chinh). */
    public static synchronized String selectedText() {
        return selected;
    }

    /** Danh sach IP tuy chinh (ban sao). */
    public static synchronized List<String> list() {
        return new ArrayList<String>(LIST);
    }

    /** Them mot IP vao danh sach. Tra ve null neu thanh cong, nguoc lai la thong bao loi. */
    public static synchronized String add(String text) {
        String[] e = parse(text);
        if (e == null) {
            return "IP/ten may hoac port khong hop le";
        }
        if (e[0].equals(MAIN_HOST) && e[1].length() == 0) {
            return "Day la server chinh (da co san)";
        }
        String norm = e[1].length() == 0 ? e[0] : e[0] + ":" + e[1];
        if (LIST.contains(norm)) {
            return "IP da co trong danh sach";
        }
        LIST.add(norm);
        save();
        return null;
    }

    /** Xoa mot IP; neu dang chon thi quay ve server chinh. */
    public static synchronized void remove(String text) {
        if (LIST.remove(text)) {
            if (text.equals(selected)) {
                select(null);
            } else {
                save();
            }
        }
    }

    /** Chon server: null = server chinh, nguoc lai phai co trong danh sach. */
    public static synchronized String select(String text) {
        if (text == null || text.length() == 0) {
            selected = "";
            selHost = "";
            selPort = 0;
        } else {
            if (!LIST.contains(text)) {
                return "IP chua co trong danh sach";
            }
            String[] e = parse(text);
            selected = text;
            selHost = e[0];
            selPort = e[1].length() == 0 ? 0 : Integer.parseInt(e[1]);
        }
        save();
        Debug.warn("SERVER: " + (selected.length() > 0 ? "tuy chinh " + selected : "chinh " + MAIN_HOST + ":" + MAIN_PORT));
        return null;
    }

    private static String loginHost;

    /** Doi dia chi dich cua mot socket theo cau hinh hien tai. */
    public static synchronized String[] resolve(String host, int port) {
        // chi doi may chu DANG NHAP (may chu chinh hoac ket noi dau tien); may chu khu vuc giu dung IP server gui
        if (loginHost == null) {
            loginHost = host;
        }
        if (selected.length() == 0 || !(host.equals(MAIN_HOST) || host.equals(loginHost))) {
            return new String[] {host, String.valueOf(port)};
        }
        int p = port;
        if (selPort > 0 && port == MAIN_PORT) {
            p = selPort;
        }
        return new String[] {selHost, String.valueOf(p)};
    }

    /** Tach "host" / "host:port" -> {host, port-hoac-rong}, null neu khong hop le. */
    private static String[] parse(String text) {
        String t = text == null ? "" : text.trim();
        if (t.toLowerCase().startsWith("socket://")) {
            t = t.substring(9);
        }
        String h = t;
        String p = "";
        int c = t.lastIndexOf(':');
        if (c >= 0 && t.indexOf(':') == c) {
            h = t.substring(0, c).trim();
            p = t.substring(c + 1).trim();
            try {
                int n = Integer.parseInt(p);
                if (n < 1 || n > 65535) {
                    return null;
                }
                p = String.valueOf(n);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        if (h.length() == 0 || h.matches(".*[\\s/\\\\,;].*")) {
            return null;
        }
        return new String[] {h, p};
    }

    private static void load() {
        Properties pr = new Properties();
        if (FILE.isFile()) {
            try (FileInputStream in = new FileInputStream(FILE)) {
                pr.load(in);
            } catch (IOException e) {
                // dung mac dinh
            }
        }
        String old = pr.getProperty("custom", ""); // dinh dang cu (mot IP)
        String all = pr.getProperty("list", "") + "," + old;
        for (String s : all.split(",")) {
            if (s.trim().length() > 0 && parse(s) != null) {
                String[] e = parse(s);
                String norm = e[1].length() == 0 ? e[0] : e[0] + ":" + e[1];
                if (!LIST.contains(norm)) {
                    LIST.add(norm);
                }
            }
        }
        String sel = pr.getProperty("selected", old);
        boolean custom = "custom".equals(pr.getProperty("mode"));
        String prop = System.getProperty("pvtk.server");
        if (prop != null && parse(prop) != null) {
            String[] e = parse(prop);
            sel = e[1].length() == 0 ? e[0] : e[0] + ":" + e[1];
            if (!LIST.contains(sel)) {
                LIST.add(sel);
            }
            custom = true;
        }
        if (custom && LIST.contains(sel)) {
            String[] e = parse(sel);
            selected = sel;
            selHost = e[0];
            selPort = e[1].length() == 0 ? 0 : Integer.parseInt(e[1]);
        }
    }

    private static void save() {
        Properties pr = new Properties();
        pr.setProperty("mode", selected.length() > 0 ? "custom" : "main");
        pr.setProperty("selected", selected);
        StringBuilder sb = new StringBuilder();
        for (String s : LIST) {
            sb.append(sb.length() > 0 ? "," : "").append(s);
        }
        pr.setProperty("list", sb.toString());
        try {
            Config.HOME.mkdirs();
            try (FileOutputStream out = new FileOutputStream(FILE)) {
                pr.store(out, "pvtk server");
            }
        } catch (IOException e) {
            Debug.warn("Khong luu duoc server.properties: " + e);
        }
    }
}
