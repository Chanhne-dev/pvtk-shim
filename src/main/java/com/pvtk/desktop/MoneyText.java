package com.pvtk.desktop;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Dinh dang so KNB / La / Bac: 12345 -> "12.345", tu 1 trieu tro len -> "1.23m" (cat bot, khong lam tron len).
 * Thay than ham com.hz.common.Tool.getMoneyText(int, int) khi nap lop, khong sua classes.jar.
 */
public final class MoneyText {
    static final String CLASS_NAME = "com.hz.common.Tool";

    private MoneyText() {
    }

    /** Duoc ma game da va goi. */
    public static String format(int value) {
        long abs = Math.abs((long) value);
        String sign = value < 0 ? "-" : "";
        if (abs >= 1000000) {
            long cents = abs / 10000; // so phan tram cua 1 trieu
            return sign + (cents / 100) + "." + (cents % 100 < 10 ? "0" : "") + (cents % 100) + "m";
        }
        return sign + group(abs);
    }

    private static String group(long v) {
        StringBuilder s = new StringBuilder(Long.toString(v));
        for (int i = s.length() - 3; i > 0; i -= 3) {
            s.insert(i, '.');
        }
        return s.toString();
    }

    /** Thay toan bo ma cua getMoneyText(int, int) bang "return MoneyText.format(value)"; loi thi giu nguyen. */
    static byte[] patch(byte[] b) {
        try {
            return rewrite(b);
        } catch (IOException | RuntimeException e) {
            Debug.warn("Khong doi duoc dinh dang tien (ban game khac): " + e);
            return b;
        }
    }

    private static byte[] rewrite(byte[] b) throws IOException {
        DataInputStream in = new DataInputStream(new java.io.ByteArrayInputStream(b));
        skip(in, 8);
        int count = in.readUnsignedShort();
        String[] utf = new String[count];
        for (int i = 1; i < count; i++) {
            int tag = in.readUnsignedByte();
            if (tag == 1) {
                utf[i] = in.readUTF();
            } else if (tag == 5 || tag == 6) { // long, double chiem 2 muc
                skip(in, 8);
                i++;
            } else {
                skip(in, tag == 7 || tag == 8 || tag == 16 || tag == 19 || tag == 20 ? 2 : tag == 15 ? 3 : 4);
            }
        }
        int poolEnd = b.length - in.available();
        skip(in, 6); // access, this, super
        skip(in, 2 * in.readUnsignedShort()); // interfaces
        for (int f = in.readUnsignedShort(); f > 0; f--) {
            skip(in, 6);
            skipAttributes(in);
        }
        for (int m = in.readUnsignedShort(); m > 0; m--) {
            skip(in, 2);
            String name = utf[in.readUnsignedShort()];
            String type = utf[in.readUnsignedShort()];
            boolean target = "getMoneyText".equals(name) && "(II)Ljava/lang/String;".equals(type);
            for (int a = in.readUnsignedShort(); a > 0; a--) {
                int start = b.length - in.available();
                String attr = utf[in.readUnsignedShort()];
                int length = in.readInt();
                skip(in, length);
                if (target && "Code".equals(attr)) {
                    return assemble(b, count, poolEnd, start, start + 6 + length);
                }
            }
        }
        throw new IllegalStateException("khong thay getMoneyText(int, int)");
    }

    /** Them Methodref format(I) vao constant pool va thay thuoc tinh Code trong [start, end). */
    private static byte[] assemble(byte[] b, int count, int poolEnd, int start, int end) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream o = new DataOutputStream(bytes);
        o.write(b, 0, 8);
        o.writeShort(count + 6);
        o.write(b, 10, poolEnd - 10);
        o.writeByte(1);
        o.writeUTF(MoneyText.class.getName().replace('.', '/')); // count
        o.writeByte(7);
        o.writeShort(count); // count+1: Class
        o.writeByte(1);
        o.writeUTF("format"); // count+2
        o.writeByte(1);
        o.writeUTF("(I)Ljava/lang/String;"); // count+3
        o.writeByte(12);
        o.writeShort(count + 2);
        o.writeShort(count + 3); // count+4: NameAndType
        o.writeByte(10);
        o.writeShort(count + 1);
        o.writeShort(count + 4); // count+5: Methodref
        o.write(b, poolEnd, start - poolEnd);
        o.write(b, start, 2); // ten thuoc tinh "Code"
        o.writeInt(17);
        o.writeShort(1); // max_stack
        o.writeShort(2); // max_locals
        o.writeInt(5);
        o.writeByte(0x1a); // iload_0
        o.writeByte(0xb8); // invokestatic
        o.writeShort(count + 5);
        o.writeByte(0xb0); // areturn
        o.writeShort(0); // bang ngoai le
        o.writeShort(0); // thuoc tinh con
        o.write(b, end, b.length - end);
        return bytes.toByteArray();
    }

    private static void skipAttributes(DataInputStream in) throws IOException {
        for (int a = in.readUnsignedShort(); a > 0; a--) {
            skip(in, 2);
            skip(in, in.readInt());
        }
    }

    private static void skip(DataInputStream in, int n) throws IOException {
        in.readFully(new byte[n]);
    }
}
