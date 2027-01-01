package com.pvtk.desktop;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;

/**
 * Anh HD do AI phong to (Real-ESRGAN...). Moi anh game giai ma duoc dinh danh bang ma bam noi dung pixel:
 *   HD_DIR/src/&lt;key&gt;.png : anh goc xuat ra (khi -Dpvtk.hddump=true)
 *   HD_DIR/out/&lt;key&gt;.png : anh da phong to (cung ten) - hoac /hd/&lt;key&gt;.png trong classpath (dong goi trong jar)
 * Anh HD phai la boi so nguyen kich thuoc cua anh goc (2x, 3x, 4x). Kich thuoc logic cua game khong doi.
 */
public final class HdStore {
    private static final File OUT = new File(Config.HD_DIR, "out");
    private static final File SRC = new File(Config.HD_DIR, "src");
    private static final boolean CLASSPATH = HdStore.class.getResource("/hd/hd.marker") != null;
    /** Co can bam anh hay khong (khong bam thi khong ton CPU). */
    public static final boolean ACTIVE = Config.HD_DUMP || (Config.HD_USE && (OUT.isDirectory() || CLASSPATH));

    private static final Map<String, BufferedImage> CACHE = new HashMap<String, BufferedImage>();
    private static final Set<String> MISS = new HashSet<String>();
    private static final Set<String> DUMPED = new HashSet<String>();

    private HdStore() {
    }

    /** Ma bam noi dung (kich thuoc + pixel ARGB). */
    public static String key(BufferedImage argb) {
        try {
            int w = argb.getWidth();
            int h = argb.getHeight();
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            md.update((byte) (w >> 8));
            md.update((byte) w);
            md.update((byte) (h >> 8));
            md.update((byte) h);
            int[] row = new int[w];
            byte[] b = new byte[w * 4];
            for (int y = 0; y < h; y++) {
                argb.getRGB(0, y, w, 1, row, 0, w);
                for (int x = 0; x < w; x++) {
                    int p = row[x];
                    if ((p >>> 24) == 0) {
                        p = 0; // pixel trong suot: bo qua gia tri RGB
                    }
                    b[x * 4] = (byte) (p >> 24);
                    b[x * 4 + 1] = (byte) (p >> 16);
                    b[x * 4 + 2] = (byte) (p >> 8);
                    b[x * 4 + 3] = (byte) p;
                }
                md.update(b);
            }
            byte[] d = md.digest();
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 10; i++) {
                sb.append(String.format("%02x", d[i] & 0xff));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /** Xuat anh nguon (chi mot lan moi anh). Bo qua anh rong / qua lon. */
    public static void dump(String key, BufferedImage argb) {
        if (!Config.HD_DUMP) {
            return;
        }
        export(key, argb);
    }

    /** Ghi anh nguon vao HD_DIR/src (bo qua neu da co, rong hoac qua lon). Tra ve true neu ghi moi. */
    static boolean export(String key, BufferedImage argb) {
        if (argb.getWidth() > 2048 || argb.getHeight() > 2048) {
            return false;
        }
        synchronized (DUMPED) {
            if (!DUMPED.add(key)) {
                return false;
            }
        }
        File f = new File(SRC, key + ".png");
        if (f.exists()) {
            return false;
        }
        int w = argb.getWidth();
        int h = argb.getHeight();
        int[] px = argb.getRGB(0, 0, w, h, null, 0, w);
        boolean any = false;
        for (int i = 0; i < px.length && !any; i++) {
            any = (px[i] >>> 24) != 0;
        }
        if (!any) {
            return false;
        }
        try {
            SRC.mkdirs();
            ImageIO.write(argb, "png", f);
            return true;
        } catch (IOException e) {
            Debug.warn("HD: khong ghi duoc " + f + ": " + e);
            return false;
        }
    }

    /**
     * Anh co canh ngan <= -Dpvtk.hdtile (mac dinh 32, 0 = tat) la manh ghep nen/khung: AI phong to tung manh lam
     * lech mau o mep, ghep lien nhau thanh soc. Cac anh nay luon dung ban goc.
     */
    public static boolean isTile(int w, int h) {
        return Math.min(w, h) <= Integer.getInteger("pvtk.hdtile", 32);
    }

    /** Anh HD tuong ung (boi so nguyen cua w x h) hoac null. */
    public static BufferedImage lookup(String key, int w, int h) {
        if (isTile(w, h)) {
            return null;
        }
        BufferedImage hd;
        synchronized (CACHE) {
            if (MISS.contains(key)) {
                return null;
            }
            hd = CACHE.get(key);
        }
        if (hd == null) {
            hd = load(key);
            synchronized (CACHE) {
                if (hd == null) {
                    MISS.add(key);
                    return null;
                }
                CACHE.put(key, hd);
            }
        }
        int hw = hd.getWidth();
        int hh = hd.getHeight();
        if (hw < w || hh < h || hw % w != 0 || hh % h != 0 || hw / w != hh / h) {
            Debug.warn("HD: bo qua " + key + " (" + hw + "x" + hh + " khong phai boi so nguyen cua " + w + "x" + h + ")");
            synchronized (CACHE) {
                CACHE.remove(key);
                MISS.add(key);
            }
            return null;
        }
        return hd;
    }

    private static BufferedImage load(String key) {
        try {
            // uu tien anh HD cua du an (resources\\hd hoac trong jar); -Dpvtk.hddir thi uu tien thu muc do
            File f = new File(OUT, key + ".png");
            if (f.isFile() && (System.getProperty("pvtk.hddir") != null || !CLASSPATH
                    || HdStore.class.getResource("/hd/" + key + ".png") == null)) {
                return ImageIO.read(f);
            }
            if (CLASSPATH) {
                InputStream in = HdStore.class.getResourceAsStream("/hd/" + key + ".png");
                if (in != null) {
                    try {
                        return ImageIO.read(in);
                    } finally {
                        in.close();
                    }
                }
            }
        } catch (IOException e) {
            Debug.warn("HD: loi doc " + key + ": " + e);
        }
        return null;
    }
}
