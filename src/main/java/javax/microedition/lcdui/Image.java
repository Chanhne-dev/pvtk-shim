package javax.microedition.lcdui;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;

public class Image {
    private final BufferedImage bi;
    private final boolean mutable;
    /** Ban HD (do AI phong to) cua anh nay, boi so nguyen kich thuoc, hoac null. */
    private BufferedImage hd;

    /** Bat bien: giai ma tu du lieu -> gan anh HD neu co / xuat anh nguon neu dang -Dpvtk.hddump. */
    private static Image decoded(BufferedImage argb) {
        Image im = new Image(argb, false);
        if (com.pvtk.desktop.HdStore.ACTIVE) {
            try {
                String key = com.pvtk.desktop.HdStore.key(argb);
                com.pvtk.desktop.HdStore.dump(key, argb);
                if (com.pvtk.desktop.Config.HD_USE) {
                    im.hd = com.pvtk.desktop.HdStore.lookup(key, argb.getWidth(), argb.getHeight());
                }
            } catch (RuntimeException e) {
                com.pvtk.desktop.Debug.warn("HD loi: " + e);
            }
        }
        return im;
    }

    /** Anh HD thay the file goc (PNG co chunk danh dau): kich thuoc logic = HD / k, giu ban HD de ve net. */
    private static Image decodedHd(BufferedImage hdArgb, int k) {
        int w = hdArgb.getWidth() / k;
        int h = hdArgb.getHeight() / k;
        if (w < 1 || h < 1 || w * k != hdArgb.getWidth() || h * k != hdArgb.getHeight()) {
            return new Image(hdArgb, false);
        }
        Image im = new Image(toArgb(shrink(hdArgb, w, h)), false);
        im.hd = hdArgb;
        return im;
    }

    /** Bo dem do phan giai cao (anh bat bien lon), ve truc tiep len do; null neu khong dung. */
    private BufferedImage back;
    private int backRs = 1;

    /** Co ban do phan giai cao de ve (anh HD hoac bo dem song). */
    boolean hiRes() {
        return hd != null || back != null;
    }

    /** Nguon de ve: bo dem song, hoac anh HD da chuan bi cho he so rs, hoac null (dung anh thuong). */
    BufferedImage drawSource(int rs) {
        return back != null ? back : hdFor(rs);
    }

    /** Anh HD hoac null. */
    BufferedImage hd() {
        return hd;
    }

    private BufferedImage hdCache;
    private int hdCacheRs;

    /**
     * Anh HD da chuan bi de ve voi he so ve rs: neu anh HD lon hon (w*rs x h*rs) thi thu nho chat luong cao
     * (trung binh vung, nhieu buoc, alpha nhan san) thay vi de Java2D thu nho thang (bi rang cua, vien den).
     * Tra ve null neu khong co anh HD.
     */
    synchronized BufferedImage hdFor(int rs) {
        if (hd == null) {
            return null;
        }
        if (hdCache != null && hdCacheRs == rs) {
            return hdCache;
        }
        hdCache = shrink(hd, bi.getWidth() * rs, bi.getHeight() * rs);
        hdCacheRs = rs;
        return hdCache;
    }

    /** Thu nho chat luong cao ve (tw x th) (nhieu buoc, alpha nhan san); khong phong to. */
    private static BufferedImage shrink(BufferedImage src, int tw, int th) {
        BufferedImage cur = toPre(src);
        while (cur.getWidth() > tw || cur.getHeight() > th) {
            int nw = Math.max(tw, (cur.getWidth() + 1) / 2);
            int nh = Math.max(th, (cur.getHeight() + 1) / 2);
            if (cur.getWidth() <= tw * 2 && cur.getHeight() <= th * 2) {
                nw = tw;
                nh = th;
            }
            BufferedImage n = new BufferedImage(nw, nh, BufferedImage.TYPE_INT_ARGB_PRE);
            Graphics2D g = n.createGraphics();
            g.setComposite(AlphaComposite.Src);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(cur, 0, 0, nw, nh, null);
            g.dispose();
            cur = n;
        }
        return cur;
    }

    private static BufferedImage toPre(BufferedImage src) {
        if (src.getType() == BufferedImage.TYPE_INT_ARGB_PRE) {
            return src;
        }
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D g = out.createGraphics();
        g.setComposite(AlphaComposite.Src);
        g.drawImage(src, 0, 0, null);
        g.dispose();
        return out;
    }

    Image(BufferedImage bi, boolean mutable) {
        this.bi = bi;
        this.mutable = mutable;
    }

    /** Tao Image (bat bien) tu BufferedImage - dung cho code desktop. */
    public Image(BufferedImage bi) {
        this(toArgb(bi), false);
    }

    static BufferedImage toArgb(BufferedImage src) {
        if (src.getType() == BufferedImage.TYPE_INT_ARGB) {
            return src;
        }
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setComposite(AlphaComposite.Src);
        g.drawImage(src, 0, 0, null);
        g.dispose();
        return out;
    }

    public static Image createImage(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("kich thuoc anh khong hop le");
        }
        BufferedImage b = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = b.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);
        g.dispose();
        Image im = new Image(b, true);
        int s = com.pvtk.desktop.Config.OFFSCREEN_RS;
        if (s > 1 && (long) width * height >= 100000L) {
            BufferedImage bk = new BufferedImage(width * s, height * s, BufferedImage.TYPE_INT_ARGB);
            Graphics2D bg = bk.createGraphics();
            bg.setColor(Color.WHITE);
            bg.fillRect(0, 0, bk.getWidth(), bk.getHeight());
            bg.dispose();
            im.back = bk;
            im.backRs = s;
        }
        return im;
    }

    public static Image createImage(String name) throws IOException {
        String res = name.startsWith("/") ? name : "/" + name;
        InputStream in = Image.class.getResourceAsStream(res);
        if (in == null) {
            ClassLoader cl = Thread.currentThread().getContextClassLoader();
            if (cl != null) {
                in = cl.getResourceAsStream(res.substring(1));
            }
        }
        if (in == null) {
            com.pvtk.desktop.Debug.warn("THIEU ANH: " + name);
            throw new IOException("khong tim thay anh: " + name);
        }
        try {
            return createImage(in);
        } finally {
            in.close();
        }
    }

    public static Image createImage(InputStream stream) throws IOException {
        java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = stream.read(buf)) > 0) {
            bo.write(buf, 0, n);
        }
        byte[] all = bo.toByteArray();
        try {
            return createImage(all, 0, all.length);
        } catch (IllegalArgumentException e) {
            throw new IOException("khong doc duoc anh");
        }
    }

    public static Image createImage(byte[] imageData, int imageOffset, int imageLength) {
        int hdK = com.pvtk.desktop.HdMark.scale(imageData, imageOffset, imageLength);
        BufferedImage b = null;
        String err = null;
        try {
            b = ImageIO.read(new ByteArrayInputStream(imageData, imageOffset, imageLength));
        } catch (Exception e) {
            err = e.toString();
        }
        if (b == null) {
            // du lieu co the co phan dau la (header rieng cua game): tim chu ky PNG/JPEG/GIF ben trong
            int end = imageOffset + imageLength;
            for (int k = imageOffset + 1; b == null && k + 4 < end && k < imageOffset + 256; k++) {
                boolean png = (imageData[k] & 0xff) == 0x89 && imageData[k + 1] == 'P' && imageData[k + 2] == 'N'
                        && imageData[k + 3] == 'G';
                boolean jpg = (imageData[k] & 0xff) == 0xff && (imageData[k + 1] & 0xff) == 0xd8
                        && (imageData[k + 2] & 0xff) == 0xff;
                boolean gif = imageData[k] == 'G' && imageData[k + 1] == 'I' && imageData[k + 2] == 'F';
                if (png || jpg || gif) {
                    try {
                        b = ImageIO.read(new ByteArrayInputStream(imageData, k, end - k));
                    } catch (Exception e) {
                        err = e.toString();
                    }
                    if (b != null) {
                        com.pvtk.desktop.Debug.warn("ANH co header thua " + (k - imageOffset) + " byte (" + imageLength + " byte): da bo qua header");
                    }
                }
            }
        }
        if (b == null) {
            StringBuilder hx = new StringBuilder();
            for (int i = 0; i < Math.min(24, imageLength); i++) {
                hx.append(String.format("%02x ", imageData[imageOffset + i] & 0xff));
            }
            com.pvtk.desktop.Debug.warn("DU LIEU ANH KHONG HOP LE (" + imageLength + " byte)" + (err != null ? " [" + err + "]" : "")
                    + " dau: " + hx);
            com.pvtk.desktop.Debug.dumpBad(imageData, imageOffset, imageLength);
            throw new IllegalArgumentException("du lieu anh khong hop le");
        }
        if (hdK > 1) {
            return decodedHd(toArgb(b), hdK);
        }
        return decoded(toArgb(b));
    }

    public static Image createImage(Image source) {
        if (!source.mutable) {
            return source;
        }
        return new Image(copy(source.bi), false);
    }

    public static Image createImage(Image image, int x, int y, int width, int height, int transform) {
        if (x < 0 || y < 0 || width <= 0 || height <= 0 || x + width > image.getWidth()
                || y + height > image.getHeight() || transform < 0 || transform > 7) {
            throw new IllegalArgumentException("vung cat khong hop le");
        }
        return new Image(region(image.bi, x, y, width, height, transform), false);
    }

    public static Image createRGBImage(int[] rgb, int width, int height, boolean processAlpha) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("kich thuoc anh khong hop le");
        }
        BufferedImage b = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        int[] px = new int[width * height];
        for (int i = 0; i < px.length; i++) {
            px[i] = processAlpha ? rgb[i] : (rgb[i] | 0xFF000000);
        }
        b.setRGB(0, 0, width, height, px, 0, width);
        return new Image(b, false);
    }

    public Graphics getGraphics() {
        if (!mutable) {
            throw new IllegalStateException("anh bat bien");
        }
        if (back != null) {
            return new Graphics(back.createGraphics(), bi.getWidth(), bi.getHeight(), backRs, back);
        }
        return new Graphics(bi.createGraphics(), bi.getWidth(), bi.getHeight());
    }

    public boolean isMutable() {
        return mutable;
    }

    public int getWidth() {
        return bi.getWidth();
    }

    public int getHeight() {
        return bi.getHeight();
    }

    public void getRGB(int[] rgbData, int offset, int scanlength, int x, int y, int width, int height) {
        getBufferedImage().getRGB(x, y, width, height, rgbData, offset, scanlength);
    }

    /** Anh nen cua desktop (de ve len Graphics2D, luu file...). */
    public BufferedImage getBufferedImage() {
        if (back != null) {
            return toArgb(shrink(back, bi.getWidth(), bi.getHeight()));
        }
        return bi;
    }

    /** Tao anh moi da phong to/thu nho. */
    public Image scaled(int newWidth, int newHeight) {
        BufferedImage out = new BufferedImage(Math.max(1, newWidth), Math.max(1, newHeight),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setComposite(AlphaComposite.Src);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(bi, 0, 0, out.getWidth(), out.getHeight(), null);
        g.dispose();
        return new Image(out, false);
    }

    private static BufferedImage copy(BufferedImage src) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setComposite(AlphaComposite.Src);
        g.drawImage(src, 0, 0, null);
        g.dispose();
        return out;
    }

    /**
     * Ma tran bien doi MIDP (hang so Sprite.TRANS_*) cho vung w x h:
     * 0 none, 1 mirror+rot180 (lat doc), 2 mirror (lat ngang), 3 rot180,
     * 4 mirror+rot270 (chuyen vi), 5 rot90, 6 rot270, 7 mirror+rot90.
     */
    static AffineTransform matrix(int t, int w, int h) {
        switch (t) {
            case 1:
                return new AffineTransform(1, 0, 0, -1, 0, h);
            case 2:
                return new AffineTransform(-1, 0, 0, 1, w, 0);
            case 3:
                return new AffineTransform(-1, 0, 0, -1, w, h);
            case 4:
                return new AffineTransform(0, 1, 1, 0, 0, 0);
            case 5:
                return new AffineTransform(0, 1, -1, 0, h, 0);
            case 6:
                return new AffineTransform(0, -1, 1, 0, 0, w);
            case 7:
                return new AffineTransform(0, -1, -1, 0, h, w);
            default:
                return new AffineTransform();
        }
    }

    static BufferedImage region(BufferedImage src, int sx, int sy, int w, int h, int t) {
        boolean swap = t >= 4;
        BufferedImage out = new BufferedImage(swap ? h : w, swap ? w : h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setComposite(AlphaComposite.Src);
        g.drawImage(src.getSubimage(sx, sy, w, h), matrix(t, w, h), null);
        g.dispose();
        return out;
    }
}
