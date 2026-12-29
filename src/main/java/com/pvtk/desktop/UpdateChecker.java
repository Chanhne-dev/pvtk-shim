package com.pvtk.desktop;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Tim ban moi qua GitHub Releases. Chi xet tag dang pvtk1-vX.Y.Z: repo con chua release cua
 * du an khac (PVTK 2, tag v1.x) nen khong duoc dung "release moi nhat".
 */
public final class UpdateChecker {
    public static final String TAG_PREFIX = "pvtk1-v";
    private static final String API = "https://api.github.com/repos/Chanhne-dev/pvtk-shim/releases?per_page=100";
    private static final Pattern TAG = Pattern.compile("\"tag_name\"\\s*:\\s*\"" + TAG_PREFIX + "(\\d+(?:\\.\\d+){0,2})\"");

    private UpdateChecker() {
    }

    /** Phien ban cao nhat da phat hanh (khong tinh ban nhap); null neu chua co. */
    public static String latest() throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(API).openConnection();
        c.setConnectTimeout(10000);
        c.setReadTimeout(10000);
        c.setRequestProperty("User-Agent", "PVTK1");
        c.setRequestProperty("Accept", "application/vnd.github+json");
        try {
            int code = c.getResponseCode();
            if (code == 403 || code == 429) {
                throw new IOException("GitHub tam gioi han so lan kiem tra, thu lai sau.");
            }
            if (code != 200) {
                throw new IOException("GitHub tra ve HTTP " + code);
            }
            try (InputStream in = c.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                for (int n; (n = in.read(buf)) > 0; ) {
                    out.write(buf, 0, n);
                }
                return highest(out.toString("UTF-8"));
            }
        } finally {
            c.disconnect();
        }
    }

    static String highest(String json) {
        String best = null;
        for (Matcher m = TAG.matcher(json); m.find(); ) {
            if (best == null || compare(m.group(1), best) > 0) {
                best = m.group(1);
            }
        }
        return best;
    }

    /** So sanh "1.10.0" voi "1.9" theo tung so. */
    public static int compare(String a, String b) {
        String[] x = a.split("\\.");
        String[] y = b.split("\\.");
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int p = i < x.length ? Integer.parseInt(x[i]) : 0;
            int q = i < y.length ? Integer.parseInt(y[i]) : 0;
            if (p != q) {
                return p < q ? -1 : 1;
            }
        }
        return 0;
    }
}
