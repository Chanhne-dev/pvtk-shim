package com.pvtk.desktop;

import java.io.File;

/** Cau hinh chung cua ban desktop. Doi bang -D tren dong lenh. */
public final class Config {
    /** Kich thuoc man hinh logic cua game (px). */
    public static final int WIDTH = Integer.getInteger("pvtk.width", 480);
    public static final int HEIGHT = Integer.getInteger("pvtk.height", 320);
    /** He so phong to cua so luc mo. */
    public static final double SCALE = Double.parseDouble(System.getProperty("pvtk.scale", "2"));
    /** true = phong to muot (bilinear), false = giu pixel ro net. */
    public static final boolean SMOOTH = Boolean.getBoolean("pvtk.smooth");
    /** Font dung de ve chu (de trong = Dialog, ho tro CJK tuy he dieu hanh). */
    public static final String FONT = System.getProperty("pvtk.font", "Dialog");
    /**
     * He so phong chu theo do phan giai (mac dinh tu dong: man 320x480 -> 1.0, 720x1280 -> 2.25).
     * Dat -Dpvtk.fontscale=1.5 de chinh tay; 1 = giu co chu goc.
     */
    public static final double FONT_SCALE = fontScale();
    public static final File HOME = new File(System.getProperty("user.home"), ".pvtk");
    public static final File RMS_DIR = new File(HOME, "rms");
    public static final File FS_DIR = new File(HOME, "fs");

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
