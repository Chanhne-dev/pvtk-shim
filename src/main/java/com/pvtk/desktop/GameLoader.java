package com.pvtk.desktop;

import java.io.ByteArrayOutputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * ClassLoader cho code game (com.hz.*, cmn.*).
 * Ly do: game goi Class.getResourceAsStream(...) roi DataInputStream.skip(n) + readFully.
 * Tren Java SE stream cua file resource la BufferedInputStream, skip() co the bo qua IT HON n byte
 * (chi bo qua phan dang nam trong bo dem) -> du lieu .pd (goi anh/sprite) bi lech byte -> anh loi.
 * Tren Android skip() bo qua du n byte. Loader nay boc stream de skip() luon bo qua du n byte.
 */
public final class GameLoader extends ClassLoader {
    public GameLoader(ClassLoader parent) {
        super(parent);
    }

    private static boolean isGame(String n) {
        return n.startsWith("com.hz.") || n.startsWith("cmn.");
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        if (!isGame(name)) {
            return super.loadClass(name, resolve);
        }
        synchronized (getClassLoadingLock(name)) {
            Class<?> c = findLoadedClass(name);
            if (c == null) {
                byte[] b = null;
                try (InputStream in = getParent().getResourceAsStream(name.replace('.', '/') + ".class")) {
                    if (in != null) {
                        ByteArrayOutputStream o = new ByteArrayOutputStream();
                        byte[] buf = new byte[8192];
                        int n;
                        while ((n = in.read(buf)) > 0) {
                            o.write(buf, 0, n);
                        }
                        b = o.toByteArray();
                    }
                } catch (IOException e) {
                    throw new ClassNotFoundException(name, e);
                }
                if (b == null) {
                    return super.loadClass(name, resolve);
                }
                if (name.equals(ServerWait.CLASS_NAME)) {
                    b = ServerWait.patch(b, this);
                }
                if (name.equals(MoneyText.CLASS_NAME)) {
                    b = MoneyText.patch(b);
                }
                if (name.equals("com.hz.ui.UIHandler")) {
                    b = com.pvtk.api.GameThread.patch(b, "waitForTwiceSureUI");
                }
                if (name.equals(com.pvtk.api.GameThread.CLASS_NAME)) {
                    b = com.pvtk.api.GameThread.patch(b, "run");
                }
                c = defineClass(name, b, 0, b.length);
            }
            if (resolve) {
                resolveClass(c);
            }
            return c;
        }
    }

    @Override
    public InputStream getResourceAsStream(String name) {
        InputStream in = getParent().getResourceAsStream(name);
        return in == null ? null : new ExactSkip(in);
    }

    static final class ExactSkip extends FilterInputStream {
        ExactSkip(InputStream in) {
            super(in);
        }

        @Override
        public long skip(long n) throws IOException {
            long total = 0;
            while (total < n) {
                long s = in.skip(n - total);
                if (s <= 0) {
                    if (in.read() < 0) {
                        break;
                    }
                    s = 1;
                }
                total += s;
            }
            return total;
        }
    }
}
