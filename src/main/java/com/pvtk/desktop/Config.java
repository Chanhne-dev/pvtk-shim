package com.pvtk.desktop;

import java.io.File;

/** Cau hinh chung cua ban desktop. Doi bang -D tren dong lenh. */
public final class Config {

    /**
     * Thu muc du lieu (token, ban luu RMS, cai dat...). Thu tu: -Dpvtk.home=...; thu muc "userdata" canh file
     * exe/jar (ban da dong goi, chay o dau luu o do); neu thu muc do khong ghi duoc (vd. Program Files) hoac dang
     * chay tu ma nguon thi dung ~/.pvtk2.
     */
    public static final File HOME = resolveHome();

    private static File resolveHome() {
        File fallback = new File(System.getProperty("user.home"), ".pvtk2");
        try {
            String forced = System.getProperty("pvtk.home", "").trim();
            if (forced.length() > 0) {
                return new File(forced);
            }
            File appDir = null;
            String exe = System.getProperty("jpackage.app-path");
            if (exe != null && exe.length() > 0) {
                appDir = new File(exe).getAbsoluteFile().getParentFile();
            } else {
                java.security.CodeSource cs = Config.class.getProtectionDomain().getCodeSource();
                if (cs != null && cs.getLocation() != null) {
                    File f = new File(cs.getLocation().toURI());
                    if (f.isFile() && f.getName().toLowerCase().endsWith(".jar")) {
                        appDir = f.getAbsoluteFile().getParentFile();
                    }
                }
            }
            if (appDir != null) {
                File d = new File(appDir, "userdata");
                if ((d.isDirectory() || d.mkdirs()) && d.canWrite()) {
                    return d;
                }
            }
        } catch (Throwable ignore) {
            // roi xuong thu muc nguoi dung
        }
        return fallback;
    }

    /** Kich thuoc man hinh logic cua game (px). */
    public static final int WIDTH = Integer.getInteger("pvtk.width", 320);
    public static final int HEIGHT = Integer.getInteger("pvtk.height", 568);
    /**
     * He so phong to cua so luc mo. "auto" = to nhat co the ma van vua man hinh. Gia tri so bi gioi han de cua so
     * khong tran man hinh (tat: -Dpvtk.fit=false).
     */
    public static final double SCALE = scale();
    /** true = phong to muot (bilinear), false = giu pixel ro net. */
    public static final boolean SMOOTH = Boolean.getBoolean("pvtk.smooth");
    /** Font dung de ve chu (de trong = Dialog, ho tro CJK tuy he dieu hanh). */
    public static final String FONT = System.getProperty("pvtk.font", "Dialog");
    /** File font (.ttf/.otf) dung cho TOAN BO chu trong game; uu tien hon FONT. Hoac dat file vao resources/fonts/game.ttf (.otf). */
    /** Co chu toi thieu (px logic) - tang de nhan nho de doc hon voi font hep (-Dpvtk.fontmin=15). */
    public static final int FONT_MIN = Math.max(0, Integer.getInteger("pvtk.fontmin", 0));
    public static final String FONT_FILE = System.getProperty("pvtk.fontfile", "");
    /**
     * He so phong chu theo do phan giai (mac dinh tu dong: man 320x480 -> 1.0, 720x1280 -> 2.25).
     * Dat -Dpvtk.fontscale=1.5 de chinh tay; 1 = giu co chu goc.
     */
    public static final double FONT_SCALE = fontScale();
    /**
     * He so ve o do phan giai that: back buffer = WIDTH*RENDER x HEIGHT*RENDER, chu va hinh ve bang vector
     * o do phan giai that (net hon nhieu so voi phong to anh nho). Mac dinh = lam tron len cua SCALE
     * (SCALE 1 -> 1, 1.5 -> 2, 2 -> 2). Dat -Dpvtk.render=N (1..4) de chinh tay.
     */
    public static final int RENDER = render();
    /**
     * He so do phan giai cho cac bo dem ngoai man hinh lon (Image.createImage(w,h) >= ~320x312, vd bo dem 320x480 cua game
     * truoc khi phong to len man hinh). > 1: chu va hinh ve net o do phan giai cao roi moi thu nho, thay vi ve 320x480
     * roi phong to (vo net). Mac dinh theo WIDTH*SCALE/320; dat -Dpvtk.offrender=1 de tat.
     */
    public static final int OFFSCREEN_RS = offscreen();
    /** Anh khong co ban HD: noi suy muot khi RENDER > 1 (tat: -Dpvtk.imgsmooth=false). */
    public static final boolean IMG_SMOOTH = !"false".equalsIgnoreCase(System.getProperty("pvtk.imgsmooth"));
    /** Thu muc anh HD (do AI phong to): src = anh nguon da xuat, out = anh da phong to. */
    public static final File HD_DIR = new File(System.getProperty("pvtk.hddir",
            new File(HOME, "hd").getPath()));
    /** true = xuat moi anh game giai ma ra HD_DIR/src de dem di phong to. */
    public static final boolean HD_DUMP = Boolean.getBoolean("pvtk.hddump");
    /** false = khong dung anh HD (-Dpvtk.hd=false). */
    public static final boolean HD_USE = !"false".equalsIgnoreCase(System.getProperty("pvtk.hd"));
    public static final File RMS_DIR = new File(HOME, "rms");
    public static final File FS_DIR = new File(HOME, "fs");

    private static double scale() {
        String p = System.getProperty("pvtk.scale", "1").trim();
        boolean auto = p.equalsIgnoreCase("auto");
        double want = auto ? 4 : Double.parseDouble(p);
        if (!auto && "false".equalsIgnoreCase(System.getProperty("pvtk.fit"))) {
            return want;
        }
        if (java.awt.GraphicsEnvironment.isHeadless()) {
            return auto ? 1 : want;
        }
        try {
            java.awt.Rectangle b = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            // tru vien cua so + thanh tieu de + thanh menu
            double fit = Math.min((b.width - 24) / (double) WIDTH, (b.height - 100) / (double) HEIGHT);
            fit = Math.floor(fit * 20) / 20; // lam tron xuong 0.05
            double s = Math.max(0.5, Math.min(want, fit));
            if (s < want) {
                System.out.println("[pvtk] Scale " + (auto ? "auto" : want) + " -> " + s + " (vua man hinh " + b.width + "x" + b.height + ")");
            }
            return s;
        } catch (Throwable t) {
            return auto ? 1 : want;
        }
    }

    private static int offscreen() {
        Integer v = Integer.getInteger("pvtk.offrender");
        if (v != null) {
            return Math.max(1, Math.min(4, v.intValue()));
        }
        return Math.max(1, Math.min(3, (int) Math.ceil(WIDTH * SCALE / 320.0 - 0.01)));
    }

    private static int render() {
        Integer v = Integer.getInteger("pvtk.render");
        if (v != null) {
            return Math.max(1, Math.min(4, v.intValue()));
        }
        return Math.max(1, Math.min(4, (int) Math.ceil(SCALE - 0.01)));
    }

    private static double fontScale() {
        String v = System.getProperty("pvtk.fontscale");
        if (v != null && v.length() > 0) {
            try {
                return Math.max(0.5, Double.parseDouble(v));
            } catch (NumberFormatException e) {
                // dung tu dong
            }
        }
        double base = WIDTH >= HEIGHT ? Math.min(WIDTH / 480.0, HEIGHT / 320.0) : Math.min(WIDTH / 320.0, HEIGHT / 480.0);
        // co chu tang cham hon ti le man hinh (480x720 -> ~1.27, 720x1280 -> ~1.63); chinh tay bang -FontScale
        return Math.max(1.0, Math.pow(base, 0.6));
    }

    private Config() {
    }
}
