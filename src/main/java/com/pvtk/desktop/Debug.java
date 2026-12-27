package com.pvtk.desktop;

import java.util.Map;

/** Ghi log chan doan. Bat chi tiet bang -Dpvtk.debug=true (build-run.ps1 -Debug). */
public final class Debug {
    public static final boolean ON = Boolean.getBoolean("pvtk.debug");
    private static final long T0 = System.currentTimeMillis();
    private static final java.util.Set<String> ONCE = java.util.Collections.synchronizedSet(new java.util.HashSet<String>());

    private Debug() {
    }

    /** Luon in (ket noi, tai nguyen thieu...), moi noi dung chi in mot lan. */
    public static void warn(String msg) {
        if (ONCE.add(msg)) {
            System.err.println("[pvtk +" + (System.currentTimeMillis() - T0) + "ms] " + msg);
        }
    }

    /** Luon in, khong loai trung (su kien ket noi quan trong). */
    public static void info(String msg) {
        System.err.println("[pvtk +" + (System.currentTimeMillis() - T0) + "ms] " + msg);
    }

    public static String hex(byte[] b, int off, int len, int max) {
        StringBuilder sb = new StringBuilder();
        int n = Math.min(len, max);
        for (int i = 0; i < n; i++) {
            sb.append(String.format("%02x", b[off + i] & 0xff));
            if (i + 1 < n) {
                sb.append(' ');
            }
        }
        if (len > max) {
            sb.append(" ...");
        }
        return sb.toString();
    }

    /** Chi in khi bat -Dpvtk.debug=true. */
    public static void log(String msg) {
        if (ON) {
            System.err.println("[pvtk +" + (System.currentTimeMillis() - T0) + "ms] " + msg);
        }
    }

    /** In stack cua moi luong (phim F12) de biet game dang ket o dau. */
    public static void dumpThreads() {
        System.err.println("===== THREAD DUMP (F12) =====");
        for (Map.Entry<Thread, StackTraceElement[]> en : Thread.getAllStackTraces().entrySet()) {
            Thread t = en.getKey();
            if (t.getName().startsWith("AWT-") || t.getName().startsWith("Java2D")
                    || t.getName().equals("Signal Dispatcher") || t.getName().equals("Reference Handler")
                    || t.getName().equals("Finalizer") || t.getName().startsWith("Common-Cleaner")) {
                continue;
            }
            System.err.println("--- " + t.getName() + " (" + t.getState() + ")");
            int n = 0;
            for (StackTraceElement e : en.getValue()) {
                System.err.println("    at " + e);
                if (++n >= 14) {
                    break;
                }
            }
        }
        System.err.println("===== END =====");
    }

    private static int badCount = 0;

    /** Luu du lieu anh loi vao ~/.pvtk2/badimg de phan tich (toi da 30 file). */
    public static synchronized void dumpBad(byte[] d, int off, int len) {
        if (badCount >= 30) {
            return;
        }
        try {
            java.io.File dir = new java.io.File(Config.HOME, "badimg");
            dir.mkdirs();
            java.io.File f = new java.io.File(dir, "bad" + (badCount++) + "_" + len + ".bin");
            try (java.io.FileOutputStream o = new java.io.FileOutputStream(f)) {
                o.write(d, off, len);
            }
        } catch (Exception e) {
            // bo qua
        }
    }
}
