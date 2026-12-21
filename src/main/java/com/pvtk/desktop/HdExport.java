package com.pvtk.desktop;

import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Xuat tat ca file .png trong mot thu muc (de quy, vi du resources\\) sang HD_DIR/src de AI phong to.
 * Ten file = ma bam noi dung pixel nhu luc game chay, nen anh HD tim lai dung khi game nap cung anh do.
 * Dung: java -Dpvtk.hddir=... -cp out-shim com.pvtk.desktop.HdExport &lt;thu muc&gt;
 * (Anh nam trong goi .pd chi xuat duoc luc game chay: run-bytecode.ps1 -HdDump.)
 */
public final class HdExport {
    private HdExport() {
    }

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Dung: HdExport <thu muc chua png>");
            System.exit(2);
        }
        int[] c = new int[4]; // thay, ghi moi, da co/trung/rong, loi
        scan(new File(args[0]), c);
        System.out.println("PNG: " + c[0] + " | xuat moi: " + c[1] + " | bo qua (da co/trung/rong/qua lon): " + c[2]
                + " | loi doc: " + c[3] + " -> " + new File(Config.HD_DIR, "src"));
    }

    private static void scan(File f, int[] c) {
        File[] kids = f.listFiles();
        if (kids != null) {
            for (File k : kids) {
                scan(k, c);
            }
            return;
        }
        if (!f.getName().toLowerCase().endsWith(".png")) {
            return;
        }
        c[0]++;
        try {
            BufferedImage b = ImageIO.read(f);
            if (b == null) {
                c[3]++;
                return;
            }
            BufferedImage a = new BufferedImage(b.getWidth(), b.getHeight(), BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D g = a.createGraphics();
            g.setComposite(java.awt.AlphaComposite.Src);
            g.drawImage(b, 0, 0, null);
            g.dispose();
            if (HdStore.export(HdStore.key(a), a)) {
                c[1]++;
            } else {
                c[2]++;
            }
        } catch (Exception e) {
            c[3]++;
        }
    }
}
