package com.pvtk.desktop;

import java.lang.reflect.Method;

/**
 * Chay MIDlet tren desktop.
 *   java -cp ... com.pvtk.desktop.Main [lop MIDlet]
 * Mac dinh: com.hz.GameMIDlet. Tuy chon: -Dpvtk.width=480 -Dpvtk.height=320 -Dpvtk.scale=2
 */
public final class Main {
    /** Loader chua code game (null neu tat bang -Dpvtk.loader=false). */
    public static volatile ClassLoader gameLoader;

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        // tham so "-Dkhoa=gia-tri" cho file exe (jpackage khong nhan tuy chon JVM); phai dat truoc khi nap Config
        java.util.List<String> rest = new java.util.ArrayList<String>();
        for (String a : args) {
            int eq = a.indexOf('=');
            if (a.startsWith("-Dpvtk.") && eq > 0) {
                System.setProperty(a.substring(2, eq), a.substring(eq + 1));
            } else {
                rest.add(a);
            }
        }
        args = rest.toArray(new String[0]);
        if (args.length > 0 && args[0].equals("--manager")) {
            com.pvtk.api.SessionManager.main(new String[0]);
            return;
        }
        DedupStream.install();
        String cls = args.length > 0 ? args[0] : "com.hz.GameMIDlet";
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            public void uncaughtException(Thread t, Throwable e) {
                System.err.println("[uncaught] thread " + t.getName());
                e.printStackTrace();
            }
        });
        System.out.println("MIDlet: " + cls + "  man hinh: " + Config.WIDTH + "x" + Config.HEIGHT
                + "  du lieu: " + Config.HOME);
        System.out.println("Phim F12 = in trang thai cac luong (de biet game dang ket o dau). "
                + "Log chi tiet: them -Debug cho build-run.ps1.");
        ClassLoader loader = Main.class.getClassLoader();
        if (!"false".equals(System.getProperty("pvtk.loader"))) {
            loader = new GameLoader(loader);
        }
        gameLoader = loader;
        com.pvtk.api.ApiServer.startIfEnabled(loader);
        Thread.currentThread().setContextClassLoader(loader);
        Class<?> c;
        try {
            c = Class.forName(cls, true, loader);
        } catch (ClassNotFoundException e) {
            fatal("Thieu code game (khong tim thay lop " + cls + ").\n\n"
                    + "Ban dong goi nay khong kem du lieu. Build lai: .\\extract-apk.ps1 -Apk pvtk.apk roi .\\build-dist.ps1\n"
                    + "(hoac khi chay tu IDE/jar roi: dat classes.jar + resources vao classpath).", e);
            return;
        }
        try {
            Object midlet = c.getDeclaredConstructor().newInstance();
            Method start = javax.microedition.midlet.MIDlet.class.getDeclaredMethod("startApp");
            start.setAccessible(true);
            start.invoke(midlet);
        } catch (Throwable t) {
            fatal("Khong khoi dong duoc game: " + t, t);
        }
    }

    private static String appDir() {
        try {
            java.io.File f = new java.io.File(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            return (f.isFile() ? f.getParentFile() : f).getAbsolutePath();
        } catch (Exception e) {
            return ".";
        }
    }

    /** Ghi log loi va hien hop thoai (exe khong co console nen khong co hop thoai thi chi thay "Failed to launch JVM"). */
    private static void fatal(String msg, Throwable t) {
        System.err.println(msg);
        t.printStackTrace();
        try {
            java.io.File dir = Config.HOME;
            dir.mkdirs();
            try (java.io.PrintWriter w = new java.io.PrintWriter(new java.io.File(dir, "crash.log"), "UTF-8")) {
                w.println(msg);
                t.printStackTrace(w);
            }
        } catch (Exception e) {
            // bo qua
        }
        if (!java.awt.GraphicsEnvironment.isHeadless()) {
            javax.swing.JOptionPane.showMessageDialog(null, msg + "\n\nChi tiet: " + new java.io.File(Config.HOME, "crash.log"),
                    AppInfo.NAME, javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        System.exit(1);
    }
}
