package com.pvtk.desktop;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;

/**
 * Hop "Hay doi..." cho server: game goc cho 90-180 giay. Cho phep chinh so giay (menu Option); het gio game tu
 * bo yeu cau (van giu ket noi), quay ve man truoc, va bao "Server khong phan hoi" bang hop thong bao cua game.
 */
public final class ServerWait {
    static final String CLASS_NAME = "com.hz.main.MsgHandler";

    private ServerWait() {
    }

    public static final int DEFAULT = 15;
    public static final int MIN = 3;
    public static final int MAX = 180;
    private static final File FILE = new File(Config.HOME, "wait.properties");
    private static volatile int seconds = load();

    /** So giay cho dang dung; 0 = theo game goc (90-180 giay). */
    public static int seconds() {
        return seconds;
    }

    /** Doi so giay (menu Option), co hieu luc tu yeu cau tiep theo va duoc luu lai. */
    public static void setSeconds(int s) {
        seconds = clamp(s);
        Properties p = new Properties();
        p.setProperty("seconds", String.valueOf(seconds));
        try {
            Config.HOME.mkdirs();
            try (OutputStream out = new FileOutputStream(FILE)) {
                p.store(out, null);
            }
        } catch (IOException e) {
            Debug.warn("Khong luu duoc " + FILE + ": " + e);
        }
    }

    /** Duoc ma game da va goi: doi so giay cua game thanh mili giay cho that su. */
    public static int millis(int gameSeconds) {
        int s = seconds;
        return (s == 0 ? gameSeconds : s) * 1000;
    }

    private static volatile ClassLoader game;

    /**
     * Ma game da va goi khi het gio (tren luong cua game), thay cho WorldMessage.addSystemChat: van ghi dong
     * chat nhu goc roi hien hop thong bao cua game.
     */
    public static void onTimeout(String chatLine) {
        Debug.warn("Server khong phan hoi (het thoi gian cho)");
        callGame("com.hz.main.WorldMessage", "addSystemChat", chatLine);
        callGame("com.hz.ui.UIHandler", "errorMessage", "Server không phản hồi");
    }

    private static void callGame(String className, String method, String arg) {
        try {
            Class.forName(className, true, game).getMethod(method, String.class).invoke(null, arg);
        } catch (Exception e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            Debug.warn("Khong goi duoc " + method + ": " + cause);
        }
    }

    private static int clamp(int s) {
        return s <= 0 ? 0 : Math.max(MIN, Math.min(MAX, s));
    }

    /** -Dpvtk.waitsecs, roi den file da luu, roi mac dinh. */
    private static int load() {
        String v = System.getProperty("pvtk.waitsecs");
        if (v == null && FILE.isFile()) {
            Properties p = new Properties();
            try (InputStream in = new FileInputStream(FILE)) {
                p.load(in);
                v = p.getProperty("seconds");
            } catch (IOException e) {
                Debug.warn("Khong doc duoc " + FILE + ": " + e);
            }
        }
        try {
            return v == null ? DEFAULT : clamp(Integer.parseInt(v.trim()));
        } catch (NumberFormatException e) {
            return DEFAULT;
        }
    }

    /**
     * Va MsgHandler.waitForRequest(Message, int, int): "giay * 1000" thanh loi goi {@link #millis}, va dong chat
     * luc het gio thanh {@link #onTimeout}. Giu nguyen do dai ma lenh nen khong phai tinh lai StackMap. Khong
     * khop (ban game khac) thi de nguyen.
     */
    static byte[] patch(byte[] b, ClassLoader loader) {
        game = loader;
        int count = u2(b, 8);
        int[] at = new int[count]; // vi tri byte tag cua tung muc constant pool
        int end = 10;
        for (int i = 1; i < count; i++) {
            at[i] = end;
            int tag = b[end] & 0xff;
            if (tag == 1) { // Utf8
                end += 3 + u2(b, end + 1);
            } else if (tag == 5 || tag == 6) { // long, double chiem 2 muc
                end += 9;
                i++;
            } else if (tag == 7 || tag == 8 || tag == 16 || tag == 19 || tag == 20) {
                end += 3;
            } else if (tag == 15) {
                end += 4;
            } else {
                end += 5;
            }
        }
        int chat = methodRef(b, at, "com/hz/main/WorldMessage", "addSystemChat", "(Ljava/lang/String;)V");
        byte[] out;
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream o = new DataOutputStream(bytes);
            o.write(b, 0, 8);
            o.writeShort(count + 10);
            o.write(b, 10, end - 10);
            o.writeByte(1);
            o.writeUTF(ServerWait.class.getName().replace('.', '/')); // count
            o.writeByte(7);
            o.writeShort(count); // count+1: Class
            addRef(o, count + 1, count + 2, "millis", "(I)I"); // count+2..5
            addRef(o, count + 1, count + 6, "onTimeout", "(Ljava/lang/String;)V"); // count+6..9
            o.write(b, end, b.length - end);
            out = bytes.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        // iload_1; sipush 1000; imul; i2l; lstore 7   va   iload_2; sipush 1000; imul; istore 11
        int a = find(out, new int[] {0x1b, 0x11, 0x03, 0xe8, 0x68, 0x85, 0x37, 0x07});
        int c = find(out, new int[] {0x1c, 0x11, 0x03, 0xe8, 0x68, 0x36, 0x0b});
        // hai loi goi addSystemChat cua hai nhanh het gio nam ngay sau do trong cung phuong thuc
        java.util.List<Integer> chats = new java.util.ArrayList<Integer>();
        for (int i = Math.max(a, 0); chat > 0 && a >= 0 && i < Math.min(a + 480, out.length - 2); i++) {
            if ((out[i] & 0xff) == 0xb8 && u2(out, i + 1) == chat) {
                chats.add(i);
            }
        }
        if (a < 0 || c < 0 || chats.size() != 2) {
            Debug.warn("Khong chinh duoc thoi gian cho server (ban game khac)");
            return b;
        }
        for (int p : new int[] {a, c}) {
            out[p + 1] = (byte) 0xb8; // invokestatic millis(I)I
            put2(out, p + 2, count + 5);
            out[p + 4] = 0; // nop
        }
        for (int p : chats) {
            put2(out, p + 1, count + 9);
        }
        return out;
    }

    /** Them 4 muc (ten, kieu, NameAndType, Methodref), muc dau co chi so first. */
    private static void addRef(DataOutputStream o, int owner, int first, String name, String type)
            throws IOException {
        o.writeByte(1);
        o.writeUTF(name);
        o.writeByte(1);
        o.writeUTF(type);
        o.writeByte(12);
        o.writeShort(first);
        o.writeShort(first + 1);
        o.writeByte(10);
        o.writeShort(owner);
        o.writeShort(first + 2);
    }

    /** Chi so Methodref owner.name(type) trong constant pool; -1 neu khong co. */
    private static int methodRef(byte[] b, int[] at, String owner, String name, String type) {
        for (int i = 1; i < at.length; i++) {
            if (at[i] != 0 && b[at[i]] == 10) {
                int clazz = u2(b, at[i] + 1);
                int nameType = u2(b, at[i] + 3);
                if (utf(b, at[u2(b, at[clazz] + 1)]).equals(owner)
                        && utf(b, at[u2(b, at[nameType] + 1)]).equals(name)
                        && utf(b, at[u2(b, at[nameType] + 3)]).equals(type)) {
                    return i;
                }
            }
        }
        return -1;
    }

    private static String utf(byte[] b, int at) {
        return new String(b, at + 3, u2(b, at + 1), java.nio.charset.StandardCharsets.UTF_8);
    }

    private static int u2(byte[] b, int at) {
        return (b[at] & 0xff) << 8 | (b[at + 1] & 0xff);
    }

    private static void put2(byte[] b, int at, int v) {
        b[at] = (byte) (v >> 8);
        b[at + 1] = (byte) v;
    }

    /** Vi tri duy nhat cua mau; -1 neu khong co hoac co nhieu hon mot. */
    private static int find(byte[] b, int[] pattern) {
        int found = -1;
        for (int i = 0; i + pattern.length <= b.length; i++) {
            int j = 0;
            while (j < pattern.length && (b[i + j] & 0xff) == pattern[j]) {
                j++;
            }
            if (j == pattern.length) {
                if (found >= 0) {
                    return -1;
                }
                found = i;
            }
        }
        return found;
    }
}
