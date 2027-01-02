package com.pvtk.api;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.Queue;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Chay viec cua API tren luong game: trong GameCanvas.run() va vong lap hop xac nhan cua UIHandler, loi goi
 * logic() duoc doi thanh {@link #tick}
 * (cung do dai ma lenh nen khong phai tinh lai StackMap).
 */
public final class GameThread {
    public static final String CLASS_NAME = "com.hz.main.GameCanvas";
    private static final Queue<FutureTask<?>> QUEUE = new ConcurrentLinkedQueue<FutureTask<?>>();
    private static volatile Thread thread;
    private static Method logic;

    private GameThread() {
    }

    /** Duoc ma game da va goi moi khung hinh. */
    public static void tick(Object canvas) throws Throwable {
        thread = Thread.currentThread();
        if (logic == null) {
            logic = canvas.getClass().getDeclaredMethod("logic");
            logic.setAccessible(true);
        }
        try {
            logic.invoke(canvas);
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw e.getCause();
        }
        FutureTask<?> task = QUEUE.poll(); // moi khung mot viec
        if (task != null) {
            task.run();
        }
    }

    /** Xep viec vao hang va cho ket qua; goi ngay neu dang o luong game. */
    static <T> T call(Callable<T> job) throws Exception {
        FutureTask<T> task = new FutureTask<T>(job);
        if (Thread.currentThread() == thread) {
            task.run();
        } else {
            QUEUE.add(task);
        }
        try {
            return task.get(200, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            QUEUE.remove(task);
            task.cancel(false);
            throw new IllegalStateException("game khong phan hoi");
        } catch (ExecutionException e) {
            Throwable c = e.getCause();
            throw c instanceof Exception ? (Exception) c : new IllegalStateException(c);
        }
    }

    /** Chi doi loi goi logic() nam trong run(); khong khop thi giu nguyen. */
    public static byte[] patch(byte[] b, String method) {
        try {
            byte[] out = redirect(b, method);
            if (out != null) {
                return out;
            }
        } catch (IOException | RuntimeException e) {
            com.pvtk.desktop.Debug.warn("Loi va vong lap game: " + e);
        }
        com.pvtk.desktop.Debug.warn("API khong dieu khien duoc game (ban game khac)");
        return b;
    }

    private static byte[] redirect(byte[] b, String method) throws IOException {
        DataInputStream in = new DataInputStream(new java.io.ByteArrayInputStream(b));
        skip(in, 8);
        int count = in.readUnsignedShort();
        String[] utf = new String[count];
        int[] tags = new int[count];
        int[][] refs = new int[count][2];
        for (int i = 1; i < count; i++) {
            int tag = tags[i] = in.readUnsignedByte();
            if (tag == 1) {
                utf[i] = in.readUTF();
            } else if (tag == 5 || tag == 6) {
                skip(in, 8);
                i++;
            } else if (tag == 7 || tag == 8 || tag == 16 || tag == 19 || tag == 20) {
                refs[i][0] = in.readUnsignedShort();
            } else if (tag == 15) {
                skip(in, 3);
            } else {
                refs[i][0] = in.readUnsignedShort();
                refs[i][1] = in.readUnsignedShort();
            }
        }
        int poolEnd = b.length - in.available();
        int target = -1;
        for (int i = 1; i < count; i++) {
            if (tags[i] == 10 && "logic".equals(utf[refs[refs[i][1]][0]]) && "()V".equals(utf[refs[refs[i][1]][1]])
                    && "com/hz/main/GameCanvas".equals(utf[refs[refs[i][0]][0]])) {
                target = i;
            }
        }
        skip(in, 6);
        skip(in, 2 * in.readUnsignedShort());
        for (int f = in.readUnsignedShort(); f > 0; f--) {
            skip(in, 6);
            for (int a = in.readUnsignedShort(); a > 0; a--) {
                skip(in, 2);
                skip(in, in.readInt());
            }
        }
        java.util.List<int[]> ranges = new java.util.ArrayList<int[]>(); // ma cua cac ham trung ten
        for (int m = in.readUnsignedShort(); m > 0; m--) {
            skip(in, 2);
            boolean match = method.equals(utf[in.readUnsignedShort()]);
            skip(in, 2);
            for (int a = in.readUnsignedShort(); a > 0; a--) {
                String attr = utf[in.readUnsignedShort()];
                int length = in.readInt();
                int start = b.length - in.available();
                skip(in, length);
                if (match && "Code".equals(attr)) {
                    ranges.add(new int[] {start + 8, start + length});
                }
            }
        }
        return target > 0 ? replace(b, count, poolEnd, ranges, target) : null;
    }

    private static byte[] replace(byte[] b, int count, int poolEnd, java.util.List<int[]> ranges, int target)
            throws IOException {
        byte[] code = b.clone();
        int found = 0;
        for (int[] r : ranges) {
            for (int i = r[0]; i + 2 < r[1]; i++) {
                if ((b[i] & 0xff) == 0xb6 && ((b[i + 1] & 0xff) << 8 | (b[i + 2] & 0xff)) == target) {
                    code[i] = (byte) 0xb8; // invokestatic
                    code[i + 1] = (byte) ((count + 5) >> 8);
                    code[i + 2] = (byte) (count + 5);
                    found++;
                }
            }
        }
        if (found == 0) {
            return null;
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream o = new DataOutputStream(bytes);
        o.write(code, 0, 8);
        o.writeShort(count + 6);
        o.write(code, 10, poolEnd - 10);
        o.writeByte(1);
        o.writeUTF(GameThread.class.getName().replace('.', '/')); // count
        o.writeByte(7);
        o.writeShort(count); // count+1
        o.writeByte(1);
        o.writeUTF("tick"); // count+2
        o.writeByte(1);
        o.writeUTF("(Ljava/lang/Object;)V"); // count+3
        o.writeByte(12);
        o.writeShort(count + 2);
        o.writeShort(count + 3); // count+4
        o.writeByte(10);
        o.writeShort(count + 1);
        o.writeShort(count + 4); // count+5
        o.write(code, poolEnd, code.length - poolEnd);
        return bytes.toByteArray();
    }

    private static void skip(DataInputStream in, int n) throws IOException {
        in.readFully(new byte[n]);
    }
}
