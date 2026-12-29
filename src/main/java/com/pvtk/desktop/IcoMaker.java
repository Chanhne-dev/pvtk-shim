package com.pvtk.desktop;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import javax.imageio.ImageIO;

/** Doi icon PNG thanh .ico (cho jpackage va Inno Setup). Dung: IcoMaker <icon.png> <icon.ico> */
public final class IcoMaker {
    private static final int[] SIZES = {16, 24, 32, 48, 64, 128, 256};

    private IcoMaker() {
    }

    public static void main(String[] args) throws Exception {
        BufferedImage src = ImageIO.read(new File(args[0]));
        if (src == null) {
            throw new IllegalArgumentException("Khong doc duoc PNG: " + args[0]);
        }
        byte[][] png = new byte[SIZES.length][];
        for (int i = 0; i < SIZES.length; i++) {
            BufferedImage b = new BufferedImage(SIZES[i], SIZES[i], BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = b.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.drawImage(src, 0, 0, SIZES[i], SIZES[i], null);
            g.dispose();
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            ImageIO.write(b, "png", o);
            png[i] = o.toByteArray();
        }
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(args[1]))) {
            // header + thu muc anh, so little-endian
            out.writeShort(0);
            out.writeShort(Short.reverseBytes((short) 1));
            out.writeShort(Short.reverseBytes((short) SIZES.length));
            int offset = 6 + 16 * SIZES.length;
            for (int i = 0; i < SIZES.length; i++) {
                out.writeByte(SIZES[i] & 0xff); // 256 ghi la 0
                out.writeByte(SIZES[i] & 0xff);
                out.writeShort(0);
                out.writeShort(Short.reverseBytes((short) 1));
                out.writeShort(Short.reverseBytes((short) 32));
                out.writeInt(Integer.reverseBytes(png[i].length));
                out.writeInt(Integer.reverseBytes(offset));
                offset += png[i].length;
            }
            for (byte[] p : png) {
                out.write(p);
            }
        }
    }
}
