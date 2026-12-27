package com.pvtk.desktop;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Hai tuy chon "bao loi roi quay ve man hinh truoc" (menu Option, mac dinh BAT):
 * <ol>
 * <li>waitGuard: hop thoai "Hay doi..." (MsgHandler.waitForRequest) cho qua lau -> bao loi, thoat cho cho.</li>
 * <li>runGuard: Form "Van hanh loi" (GameCanvas.run bat Exception) -> bao loi, giu nguyen man hinh truoc.</li>
 * </ol>
 * Luu o ~/.pvtk2/guard.properties. Tat bang -Dpvtk.waitguard=false / -Dpvtk.runguard=false (menu Option ghi de).
 */
public final class GameGuard {
    public static final String MESSAGE = "Tính năng chưa khả dụng";
    public static final String RUN_ERROR_TITLE = "Vận hành lỗi";

    /** Nem vao luong game de thoat vong cho; GameCanvas.run bat roi hien Form "Van hanh loi". */
    public static final class Abort extends RuntimeException {
        private static final long serialVersionUID = 1L;

        Abort() {
            super(MESSAGE, null, false, false);
        }
    }

    private static final File FILE = new File(Config.HOME, "guard.properties");
    private static final long WAIT_MS = Math.max(2, Long.getLong("pvtk.waitsecs", 10L)) * 1000L;
    private static volatile boolean waitOn = !"false".equals(System.getProperty("pvtk.waitguard"));
    private static volatile boolean runOn = !"false".equals(System.getProperty("pvtk.runguard"));
    private static final AtomicBoolean armed = new AtomicBoolean();
    private static volatile Consumer<String> notifier;
    private static volatile long lastToast;
    private static volatile long lastArm;
    private static volatile boolean started;
    private static volatile boolean pendingReset;

    static {
        load();
    }

    private GameGuard() {
    }

    public static boolean waitGuard() {
        return waitOn;
    }

    public static boolean runGuard() {
        return runOn;
    }

    public static void setWaitGuard(boolean v) {
        waitOn = v;
        save();
    }

    public static void setRunGuard(boolean v) {
        runOn = v;
        save();
    }

    public static void setNotifier(Consumer<String> n) {
        notifier = n;
    }

    private static void load() {
        if (!FILE.isFile()) {
            return;
        }
        try (FileInputStream in = new FileInputStream(FILE)) {
            Properties p = new Properties();
            p.load(in);
            if (p.getProperty("wait") != null) {
                waitOn = !"false".equals(p.getProperty("wait"));
            }
            if (p.getProperty("run") != null) {
                runOn = !"false".equals(p.getProperty("run"));
            }
        } catch (IOException e) {
            // bo qua
        }
    }

    private static void save() {
        try {
            Config.HOME.mkdirs();
            Properties p = new Properties();
            p.setProperty("wait", String.valueOf(waitOn));
            p.setProperty("run", String.valueOf(runOn));
            try (FileOutputStream out = new FileOutputStream(FILE)) {
                p.store(out, "pvtk guard");
            }
        } catch (IOException e) {
            // bo qua
        }
    }

    /** Thong bao ngan (khong chan), toi da 1 lan / 4 giay. */
    public static void notice(String msg) {
        long now = System.currentTimeMillis();
        if (now - lastToast < 4000) {
            return;
        }
        lastToast = now;
        Consumer<String> n = notifier;
        if (n != null) {
            n.accept(msg);
        }
    }

    /** Goi tu Canvas.serviceRepaints (luong game): ne vao vong cho, thoat bang Abort mot lan. */
    public static void checkAbort() {
        if (armed.get() && !java.awt.EventQueue.isDispatchThread() && armed.compareAndSet(true, false)) {
            pendingReset = true;
            throw new Abort();
        }
    }

    /** Goi tu Display.setCurrent: true = da chan Form "Van hanh loi", giu nguyen man hinh truoc. */
    public static boolean swallowRunError(String title, String text) {
        if (!runOn || !RUN_ERROR_TITLE.equals(title)) {
            return false;
        }
        Debug.info("GameGuard: chan Form \"" + RUN_ERROR_TITLE + "\" (" + text + "), quay ve man hinh truoc");
        notice(MESSAGE);
        return true;
    }

    /** Bat luong canh gac vong cho "Hay doi..." (goi sau khi co gameLoader). */
    public static synchronized void start(final ClassLoader loader) {
        if (started || loader == null) {
            return;
        }
        started = true;
        Thread t = new Thread("pvtk-guard") {
            public void run() {
                try {
                    Class<?> mh = Class.forName("com.hz.main.MsgHandler", false, loader);
                    Field waiting = field(mh, "isRequestWaiting");
                    Field start = field(mh, "waitingStartTime");
                    Field tag = field(mh, "msgReceiveTag");
                    Field none = field(mh, "MSG_RECEIVE_NONE");
                    Field cnt = field(mh, "waitTimeOutCount");
                    Field text = field(mh, "loadingText");
                    while (true) {
                        Thread.sleep(300);
                        if (pendingReset) {
                            pendingReset = false;
                            waiting.setBoolean(null, false);
                            cnt.setByte(null, (byte) 0);
                            tag.setByte(null, none.getByte(null));
                            text.set(null, "Hãy đợi...");
                        }
                        if (!waitOn || !waiting.getBoolean(null)) {
                            continue;
                        }
                        long now = System.currentTimeMillis();
                        if (now - start.getLong(null) < WAIT_MS || now - lastArm < 2000) {
                            continue;
                        }
                        lastArm = now;
                        Debug.info("GameGuard: \"Hay doi...\" qua " + (WAIT_MS / 1000) + "s, thoat cho");
                        notice(MESSAGE);
                        armed.set(true);
                        // ep vong cho goi doRepaint -> serviceRepaints (noi ne Abort)
                        tag.setByte(null, (byte) (none.getByte(null) + 1));
                    }
                } catch (Throwable e) {
                    Debug.info("GameGuard: khong gan duoc vao MsgHandler (" + e + "), bo qua tuy chon Hay doi");
                }
            }
        };
        t.setDaemon(true);
        t.start();
        startStageWatch(loader);
    }

    private static volatile int lastStage = Integer.MIN_VALUE;

    /** Ghi log moi lan GameCanvas.gStage doi (de biet game thoat/chuyen man o dau). */
    private static void startStageWatch(final ClassLoader loader) {
        Thread w = new Thread("pvtk-stage") {
            public void run() {
                try {
                    Class<?> gc = Class.forName("com.hz.main.GameCanvas", false, loader);
                    Field st = field(gc, "gStage");
                    Class<?> gw = Class.forName("com.hz.main.GameWorld", false, loader);
                    Field gcl = field(gw, "globalControlList");
                    java.util.HashSet<String> seenStacks = new java.util.HashSet<String>();
                    java.util.HashSet<String> seenCtl = new java.util.HashSet<String>();
                    while (true) {
                        int v = st.getInt(null);
                        if (v != lastStage) {
                            Debug.info("gStage: " + (lastStage == Integer.MIN_VALUE ? "?" : String.valueOf(lastStage)) + " -> " + v
                                    + (v == 99 ? "  (99 = game tu thoat)" : ""));
                            lastStage = v;
                        }
                        // Chan doan: lay mau ngan xep cua luong game + cac Control dang cho
                        try {
                            java.util.List<?> l = (java.util.List<?>) gcl.get(null);
                            if (l != null) {
                                Object[] arr = l.toArray();
                                for (Object c : arr) {
                                    StringBuilder sb = new StringBuilder("Control{");
                                    for (Field f : c.getClass().getDeclaredFields()) {
                                        if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                                        f.setAccessible(true);
                                        Object o = f.get(c);
                                        if (o instanceof Number || o instanceof Boolean || o instanceof String)
                                            sb.append(f.getName()).append('=').append(o).append(' ');
                                    }
                                    String k = sb.append('}').toString();
                                    if (seenCtl.add(k)) Debug.info("gStage=" + v + " globalControl: " + k);
                                }
                            }
                            for (java.util.Map.Entry<Thread, StackTraceElement[]> e : Thread.getAllStackTraces().entrySet()) {
                                StackTraceElement[] ste = e.getValue();
                                boolean game = false;
                                for (StackTraceElement x : ste) if (x.getClassName().equals("com.hz.main.GameCanvas") && x.getMethodName().equals("run")) game = true;
                                if (!game) continue;
                                StringBuilder sb = new StringBuilder();
                                int n = 0;
                                for (StackTraceElement x : ste) {
                                    String cn = x.getClassName();
                                    if (cn.startsWith("com.hz.") || cn.startsWith("com.lori.") || cn.startsWith("cmn.")) {
                                        sb.append("\n    ").append(cn).append('.').append(x.getMethodName()).append(':').append(x.getLineNumber());
                                        if (++n >= 6) break;
                                    }
                                }
                                String k = v + sb.toString();
                                if (v >= 2 && seenStacks.add(k)) Debug.info("[mau] gStage=" + v + " dang chay:" + sb);
                            }
                        } catch (Throwable ignore) { }
                        Thread.sleep(1);
                    }
                } catch (Throwable e) {
                    Debug.info("GameGuard: khong theo doi duoc gStage (" + e + ")");
                }
            }
        };
        w.setDaemon(true);
        w.start();
    }

    public static int lastStage() {
        return lastStage;
    }

    private static Field field(Class<?> c, String name) throws NoSuchFieldException {
        Field f = c.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }
}
