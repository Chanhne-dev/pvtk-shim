package com.pvtk.desktop;

import java.io.ByteArrayOutputStream;
import java.util.zip.CRC32;

/**
 * Danh dau PNG HD thay the anh goc: chunk tEXt "pvtkscale" = he so k (anh HD = k lan kich thuoc logic cua game).
 * Game van thay anh co kich thuoc logic cu; shim giu ban HD de ve net.
 */
public final class HdMark {
    private static final byte[] KEY = {'p', 'v', 't', 'k', 's', 'c', 'a', 'l', 'e', 0};

    private HdMark() {
    }

    /** He so k (>1) neu PNG co chunk danh dau, nguoc lai 1. */
    public static int scale(byte[] b, int off, int len) {
        if (len < 40 || (b[off] & 0xff) != 0x89 || b[off + 1] != 'P' || b[off + 2] != 'N' || b[off + 3] != 'G') {
            return 1;
        }
        int p = off + 8;
        int end = off + len;
        while (p + 12 <= end) {
            int n = ((b[p] & 0xff) << 24) | ((b[p + 1] & 0xff) << 16) | ((b[p + 2] & 0xff) << 8) | (b[p + 3] & 0xff);
            if (n < 0 || p + 12 + n > end) {
                return 1;
            }
            String type = new String(b, p + 4, 4, java.nio.charset.StandardCharsets.ISO_8859_1);
            if (type.equals("IDAT")) {
                return 1; // chunk danh dau luon dat truoc IDAT
            }
            if (type.equals("tEXt") && n > KEY.length) {
                boolean ok = true;
                for (int i = 0; i < KEY.length && ok; i++) {
                    ok = b[p + 8 + i] == KEY[i];
                }
                if (ok) {
                    try {
                        int k = Integer.parseInt(new String(b, p + 8 + KEY.length, n - KEY.length,
                                java.nio.charset.StandardCharsets.ISO_8859_1).trim());
                        return k > 1 && k <= 16 ? k : 1;
                    } catch (NumberFormatException e) {
                        return 1;
                    }
                }
            }
            p += 12 + n;
        }
        return 1;
    }

    /** Chen chunk danh dau (k) ngay sau IHDR cua mot file PNG. */
    public static byte[] addScale(byte[] png, int k) {
        byte[] val = Integer.toString(k).getBytes(java.nio.charset.StandardCharsets.ISO_8859_1);
        byte[] data = new byte[KEY.length + val.length];
        System.arraycopy(KEY, 0, data, 0, KEY.length);
        System.arraycopy(val, 0, data, KEY.length, val.length);
        byte[] type = {'t', 'E', 'X', 't'};
        CRC32 crc = new CRC32();
        crc.update(type);
        crc.update(data);
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        int at = 8 + 12 + 13; // chu ky + IHDR (4 len + 4 type + 13 data + 4 crc)
        o.write(png, 0, at);
        int n = data.length;
        o.write(n >>> 24);
        o.write(n >>> 16);
        o.write(n >>> 8);
        o.write(n);
        o.write(type, 0, 4);
        o.write(data, 0, n);
        long c = crc.getValue();
        o.write((int) (c >>> 24));
        o.write((int) (c >>> 16));
        o.write((int) (c >>> 8));
        o.write((int) c);
        o.write(png, at, png.length - at);
        return o.toByteArray();
    }
}
