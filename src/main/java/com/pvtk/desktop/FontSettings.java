package com.pvtk.desktop;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Cai dat font co the doi luc dang chay (menu Option): he so co chu, ten font he thong hoac file font.
 * Luu o ~/.pvtk2/font.properties; ghi de gia tri -Dpvtk.font / -Dpvtk.fontfile / -Dpvtk.fontscale khi da dat.
 */
public final class FontSettings {
    private static final File FILE = new File(Config.HOME, "font.properties");
    private static volatile int gen;
    private static double mult = 1.0;
    private static String family = "";
    private static String file = "";

    static {
        load();
    }

    private FontSettings() {
    }

    /** Tang moi khi cai dat doi: Font tu tao lai khi thay so nay doi. */
    public static int generation() {
        return gen;
    }

    /** He so co chu hieu dung (he so tu dong/-FontScale nhan he so nguoi dung chinh). */
    public static double scale() {
        return Config.FONT_SCALE * mult;
    }

    /** He so nguoi dung chinh (1.0 = mac dinh). */
    public static synchronized double multiplier() {
        return mult;
    }

    public static synchronized String family() {
        return family.length() > 0 ? family : Config.FONT;
    }

    /** Duong dan file font dang dung ("" = khong). */
    public static synchronized String file() {
        return file.length() > 0 ? file : Config.FONT_FILE;
    }

    /** Ten font he thong nguoi dung chon ("" = mac dinh). */
    public static synchronized String chosenFamily() {
        return family;
    }

    public static synchronized String chosenFile() {
        return file;
    }

    /** Tang/giam he so (moi buoc 0.05), gioi han 0.5 .. 2.5. */
    public static synchronized void step(int steps) {
        mult = Math.max(0.5, Math.min(2.5, Math.round((mult + 0.05 * steps) * 100) / 100.0));
        changed();
    }

    public static synchronized void setFamily(String f) {
        family = f == null ? "" : f;
        file = "";
        changed();
    }

    public static synchronized void setFile(String path) {
        file = path == null ? "" : path;
        family = "";
        changed();
    }

    /** Ve mac dinh (co chu, font). */
    public static synchronized void reset() {
        mult = 1.0;
        family = "";
        file = "";
        changed();
    }

    public static synchronized void resetSize() {
        mult = 1.0;
        changed();
    }

    private static void changed() {
        gen++;
        Properties pr = new Properties();
        pr.setProperty("multiplier", Double.toString(mult));
        pr.setProperty("family", family);
        pr.setProperty("file", file);
        try {
            Config.HOME.mkdirs();
            try (FileOutputStream out = new FileOutputStream(FILE)) {
                pr.store(out, "pvtk font");
            }
        } catch (IOException e) {
            Debug.warn("Khong luu duoc font.properties: " + e);
        }
    }

    private static void load() {
        if (!FILE.isFile()) {
            return;
        }
        Properties pr = new Properties();
        try (FileInputStream in = new FileInputStream(FILE)) {
            pr.load(in);
            mult = Math.max(0.5, Math.min(2.5, Double.parseDouble(pr.getProperty("multiplier", "1.0"))));
            family = pr.getProperty("family", "");
            file = pr.getProperty("file", "");
            if (file.length() > 0 && !new File(file).isFile()) {
                file = "";
            }
        } catch (IOException | NumberFormatException e) {
            mult = 1.0;
        }
    }
}
