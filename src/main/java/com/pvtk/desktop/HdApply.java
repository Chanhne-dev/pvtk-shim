package com.pvtk.desktop;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import javax.imageio.ImageIO;

/**
 * Thay cac file .png goc trong resources\\ bang ban HD (resources\\hd\\&lt;key&gt;.png), danh dau he so bang chunk tEXt.
 * Dung: java -cp out-shim com.pvtk.desktop.HdApply &lt;resources&gt; &lt;hdDir&gt; [--run] [--backup &lt;thu muc&gt;]
 * Mac dinh chi xem truoc (khong ghi gi). Anh trong goi .pd khong dung duoc (game doc tu goi), van dung hd\\.
 */
public final class HdApply {
    private HdApply() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.out.println("Dung: HdApply <resources> <hdDir> [--run] [--backup <dir>]");
            System.exit(2);
        }
        File res = new File(args[0]);
        File hd = new File(args[1]);
        boolean run = false;
        File backup = null;
        for (int i = 2; i < args.length; i++) {
            if (args[i].equals("--run")) {
                run = true;
            } else if (args[i].equals("--backup") && i + 1 < args.length) {
                backup = new File(args[++i]);
            }
        }
        int[] c = new int[4]; // thay, co HD, da ap dung, khong khop
        java.util.Set<File> used = new java.util.HashSet<File>();
        scan(res, res, hd, run, backup, c, used);
        // xoa sau khi quet xong: nhieu anh goc giong nhau dung chung mot ban HD
        for (File h : used) {
            Files.delete(h.toPath());
        }
        System.out.println("PNG goc: " + c[0] + " | co ban HD: " + c[1] + (run ? " | DA THAY: " : " | se thay: ") + c[2]
                + " | bo qua (HD khong khop kich thuoc/da la HD): " + c[3]);
        if (!run) {
            System.out.println("(Xem truoc - chua ghi gi. Them -Run de thuc hien.)");
        }
    }

    private static void scan(File root, File f, File hd, boolean run, File backup, int[] c,
            java.util.Set<File> used) throws Exception {
        File[] kids = f.listFiles();
        if (kids != null) {
            for (File k : kids) {
                if (k.equals(hd)) {
                    continue;
                }
                scan(root, k, hd, run, backup, c, used);
            }
            return;
        }
        if (!f.getName().toLowerCase().endsWith(".png")) {
            return;
        }
        c[0]++;
        byte[] orig = Files.readAllBytes(f.toPath());
        if (HdMark.scale(orig, 0, orig.length) > 1) {
            c[3]++;
            return; // da la ban HD
        }
        String path = root.toURI().relativize(f.toURI()).getPath();
        // anh bang mau trong ani/ co the bi game doi mau luc chay (file .pl): ban HD khong con bang mau nen giu anh goc
        if (path.startsWith("ani/") && orig.length > 25 && orig[25] == 3) {
            return;
        }
        BufferedImage b = ImageIO.read(new ByteArrayInputStream(orig));
        if (b != null && HdStore.isTile(b.getWidth(), b.getHeight())) {
            return; // manh ghep nho: giu anh goc de khong bi soc
        }
        if (b == null) {
            return;
        }
        BufferedImage a = new BufferedImage(b.getWidth(), b.getHeight(), BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = a.createGraphics();
        g.setComposite(java.awt.AlphaComposite.Src);
        g.drawImage(b, 0, 0, null);
        g.dispose();
        File h = new File(hd, HdStore.key(a) + ".png");
        if (!h.isFile()) {
            return;
        }
        c[1]++;
        byte[] hb = Files.readAllBytes(h.toPath());
        BufferedImage hi = ImageIO.read(new ByteArrayInputStream(hb));
        if (hi == null || hi.getWidth() % a.getWidth() != 0 || hi.getHeight() % a.getHeight() != 0
                || hi.getWidth() / a.getWidth() != hi.getHeight() / a.getHeight() || hi.getWidth() == a.getWidth()) {
            c[3]++;
            return;
        }
        int k = hi.getWidth() / a.getWidth();
        if (run) {
            if (backup != null) {
                File bf = new File(backup, path);
                bf.getParentFile().mkdirs();
                Files.copy(f.toPath(), bf.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            o.write(HdMark.addScale(hb, k));
            Files.write(f.toPath(), o.toByteArray());
            used.add(h); // anh HD da nam o vi tri goc, se bo ban trung trong hd\\
        }
        c[2]++;
    }
}
