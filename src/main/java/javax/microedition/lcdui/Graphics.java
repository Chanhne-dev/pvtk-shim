package javax.microedition.lcdui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import com.pvtk.desktop.Config;

public class Graphics {
    public static final int HCENTER = 1;
    public static final int VCENTER = 2;
    public static final int LEFT = 4;
    public static final int RIGHT = 8;
    public static final int TOP = 16;
    public static final int BOTTOM = 32;
    public static final int BASELINE = 64;
    public static final int SOLID = 0;
    public static final int DOTTED = 1;

    private static final Stroke STROKE_SOLID = new BasicStroke(1f);
    private static final Stroke STROKE_DOTTED = new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
            10f, new float[] {1f, 2f}, 0f);

    private final java.awt.Graphics2D g2;
    private final int surfaceW;
    private final int surfaceH;
    private int color;
    private int strokeStyle = SOLID;
    private Font font = Font.getDefaultFont();
    private int tx;
    private int ty;

    /** He so ve o do phan giai that (1 = nhu cu). Toa do game van la toa do logic. */
    private final int rs;
    /** Anh nen (de copyArea khi rs > 1), co the null. */
    private final BufferedImage target;

    Graphics(java.awt.Graphics2D g2, int w, int h) {
        this(g2, w, h, 1, null);
    }

    Graphics(java.awt.Graphics2D g2, int w, int h, int renderScale, BufferedImage target) {
        this.g2 = g2;
        this.surfaceW = w;
        this.surfaceH = h;
        this.rs = Math.max(1, renderScale);
        this.target = target;
        boolean hi = rs > 1;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                hi ? RenderingHints.VALUE_ANTIALIAS_ON : RenderingHints.VALUE_ANTIALIAS_OFF);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,
                hi ? RenderingHints.VALUE_FRACTIONALMETRICS_ON : RenderingHints.VALUE_FRACTIONALMETRICS_DEFAULT);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                hi && com.pvtk.desktop.Config.IMG_SMOOTH ? RenderingHints.VALUE_INTERPOLATION_BILINEAR
                        : RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,
                hi ? RenderingHints.VALUE_RENDER_QUALITY : RenderingHints.VALUE_RENDER_SPEED);
        if (hi) {
            g2.scale(rs, rs);
        }
        g2.setClip(0, 0, w, h);
        setColor(0);
        g2.setFont(font.awtFont());
        g2.setStroke(STROKE_SOLID);
    }

    void dispose() {
        g2.dispose();
    }

    /** Graphics2D ben duoi (cho code desktop). */
    public java.awt.Graphics2D getGraphics2D() {
        return g2;
    }

    // ---- mau ----

    public void setColor(int rgb) {
        // MIDP: 0x00RRGGBB, bo qua alpha. Neu code goi voi alpha != 0 thi ton trong alpha.
        int a = rgb >>> 24;
        color = rgb;
        g2.setColor(new Color(a == 0 ? (rgb | 0xFF000000) : rgb, true));
    }

    public void setColor(int r, int g, int b) {
        if (r < 0 || r > 255 || g < 0 || g > 255 || b < 0 || b > 255) {
            throw new IllegalArgumentException("mau ngoai 0..255");
        }
        setColor((r << 16) | (g << 8) | b);
    }

    public void setGrayScale(int value) {
        if (value < 0 || value > 255) {
            throw new IllegalArgumentException("gray ngoai 0..255");
        }
        setColor(value, value, value);
    }

    public int getColor() {
        return color & 0xFFFFFF;
    }

    public int getRedComponent() {
        return (color >> 16) & 0xFF;
    }

    public int getGreenComponent() {
        return (color >> 8) & 0xFF;
    }

    public int getBlueComponent() {
        return color & 0xFF;
    }

    public int getGrayScale() {
        return (getRedComponent() + getGreenComponent() + getBlueComponent()) / 3;
    }

    public int getDisplayColor(int c) {
        return c & 0xFFFFFF;
    }

    // ---- stroke / font ----

    public void setStrokeStyle(int style) {
        if (style != SOLID && style != DOTTED) {
            throw new IllegalArgumentException("stroke style");
        }
        strokeStyle = style;
        g2.setStroke(style == SOLID ? STROKE_SOLID : STROKE_DOTTED);
    }

    public int getStrokeStyle() {
        return strokeStyle;
    }

    public void setFont(Font f) {
        font = f == null ? Font.getDefaultFont() : f;
        g2.setFont(font.awtFont());
    }

    public Font getFont() {
        return font;
    }

    // ---- toa do / clip ----

    public void translate(int x, int y) {
        tx += x;
        ty += y;
        g2.translate(x, y);
    }

    public int getTranslateX() {
        return tx;
    }

    public int getTranslateY() {
        return ty;
    }

    public int getClipX() {
        Rectangle r = g2.getClipBounds();
        return r == null ? -tx : r.x;
    }

    public int getClipY() {
        Rectangle r = g2.getClipBounds();
        return r == null ? -ty : r.y;
    }

    public int getClipWidth() {
        Rectangle r = g2.getClipBounds();
        return r == null ? surfaceW : r.width;
    }

    public int getClipHeight() {
        Rectangle r = g2.getClipBounds();
        return r == null ? surfaceH : r.height;
    }

    public void clipRect(int x, int y, int w, int h) {
        g2.clipRect(x, y, Math.max(0, w), Math.max(0, h));
    }

    public void setClip(int x, int y, int w, int h) {
        g2.setClip(x, y, Math.max(0, w), Math.max(0, h));
    }

    // ---- hinh co ban ----

    public void drawLine(int x1, int y1, int x2, int y2) {
        g2.drawLine(x1, y1, x2, y2);
    }

    public void drawRect(int x, int y, int w, int h) {
        if (w < 0 || h < 0) {
            return;
        }
        g2.drawRect(x, y, w, h);
    }

    public void fillRect(int x, int y, int w, int h) {
        if (w <= 0 || h <= 0) {
            return;
        }
        g2.fillRect(x, y, w, h);
    }

    public void drawRoundRect(int x, int y, int w, int h, int arcW, int arcH) {
        g2.drawRoundRect(x, y, w, h, arcW, arcH);
    }

    public void fillRoundRect(int x, int y, int w, int h, int arcW, int arcH) {
        g2.fillRoundRect(x, y, w, h, arcW, arcH);
    }

    public void drawArc(int x, int y, int w, int h, int startAngle, int arcAngle) {
        g2.drawArc(x, y, w, h, startAngle, arcAngle);
    }

    public void fillArc(int x, int y, int w, int h, int startAngle, int arcAngle) {
        g2.fillArc(x, y, w, h, startAngle, arcAngle);
    }

    public void fillTriangle(int x1, int y1, int x2, int y2, int x3, int y3) {
        g2.fillPolygon(new int[] {x1, x2, x3}, new int[] {y1, y2, y3}, 3);
    }

    // ---- chu ----

    private int anchorX(int x, int w, int anchor) {
        if ((anchor & HCENTER) != 0) {
            return x - w / 2;
        }
        if ((anchor & RIGHT) != 0) {
            return x - w;
        }
        return x;
    }

    public void drawString(String str, int x, int y, int anchor) {
        if (str == null) {
            throw new NullPointerException("str");
        }
        if (str.length() == 0) {
            return;
        }
        int w = font.stringWidth(str);
        int left = anchorX(x, w, anchor);
        int base;
        if ((anchor & BOTTOM) != 0) {
            base = y - font.getHeight() + font.getBaselinePosition();
        } else if ((anchor & BASELINE) != 0) {
            base = y;
        } else {
            base = y + font.getBaselinePosition();
        }
        font.draw(g2, str, left, base);
    }

    public void drawSubstring(String str, int offset, int length, int x, int y, int anchor) {
        drawString(str.substring(offset, offset + length), x, y, anchor);
    }

    public void drawChar(char c, int x, int y, int anchor) {
        drawString(String.valueOf(c), x, y, anchor);
    }

    public void drawChars(char[] data, int offset, int length, int x, int y, int anchor) {
        drawString(new String(data, offset, length), x, y, anchor);
    }

    // ---- anh ----

    private int[] anchorImage(int x, int y, int w, int h, int anchor) {
        int ax = x;
        int ay = y;
        if ((anchor & HCENTER) != 0) {
            ax = x - w / 2;
        } else if ((anchor & RIGHT) != 0) {
            ax = x - w;
        }
        if ((anchor & VCENTER) != 0) {
            ay = y - h / 2;
        } else if ((anchor & BOTTOM) != 0) {
            ay = y - h;
        }
        return new int[] {ax, ay};
    }

    public void drawImage(Image img, int x, int y, int anchor) {
        if (img == null) {
            throw new NullPointerException("img");
        }
        int[] p = anchorImage(x, y, img.getWidth(), img.getHeight(), anchor);
        if (rs == 1 && !img.hiRes()) {
            g2.drawImage(img.getBufferedImage(), p[0], p[1], null);
            return;
        }
        blit(img, 0, 0, img.getWidth(), img.getHeight(), 0, p[0], p[1]);
    }

    /**
     * Ve vung (xs,ys,w,h) (toa do logic cua anh) len (dx,dy) theo MIDP transform. Dung ban HD neu co:
     * vung nguon HD = vung logic * he so; ket qua van chiem dung w x h don vi logic.
     */
    private void blit(Image src, int xs, int ys, int w, int h, int transform, int dx, int dy) {
        // manh nho cat tu tam anh lon (nen, khung ghep): AI phong to ca tam lam mau lan qua mep manh -> soc,
        // nen ve tu anh goc (getBufferedImage)
        boolean tile = src.hd() != null && (w < src.getWidth() || h < src.getHeight())
                && com.pvtk.desktop.HdStore.isTile(w, h);
        BufferedImage hd = tile ? null : src.drawSource(rs);
        BufferedImage use = hd != null ? hd : src.getBufferedImage();
        double kx = use.getWidth() / (double) src.getWidth();
        double ky = use.getHeight() / (double) src.getHeight();
        int sx0 = (int) Math.round(xs * kx);
        int sy0 = (int) Math.round(ys * ky);
        int sx1 = Math.min(use.getWidth(), (int) Math.round((xs + w) * kx));
        int sy1 = Math.min(use.getHeight(), (int) Math.round((ys + h) * ky));
        int sw = sx1 - sx0;
        int sh = sy1 - sy0;
        if (sw <= 0 || sh <= 0) {
            return;
        }
        AffineTransform at = new AffineTransform();
        at.translate(dx, dy);
        at.concatenate(Image.matrix(transform, w, h));
        at.scale(w / (double) sw, h / (double) sh);
        Object oldHint = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        if (hd != null) {
            // nguon co do phan giai cao hon: noi suy muot khi thu nho, khong bi rang cua
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        }
        g2.drawImage(use.getSubimage(sx0, sy0, sw, sh), at, null);
        if (hd != null) {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldHint);
        }
    }

    public void drawRegion(Image src, int xSrc, int ySrc, int w, int h, int transform, int xDest, int yDest,
            int anchor) {
        if (src == null) {
            throw new NullPointerException("src");
        }
        if (transform < 0 || transform > 7) {
            throw new IllegalArgumentException("transform");
        }
        if (w < 0 || h < 0) {
            return;
        }
        if (xSrc < 0 || ySrc < 0 || xSrc + w > src.getWidth() || ySrc + h > src.getHeight()) {
            // Android bo qua lang le phan ngoai anh thay vi nem loi: cat vung nguon cho vua anh
            int x0 = Math.max(xSrc, 0);
            int y0 = Math.max(ySrc, 0);
            int x1 = Math.min(xSrc + w, src.getWidth());
            int y1 = Math.min(ySrc + h, src.getHeight());
            if (x1 <= x0 || y1 <= y0) {
                return;
            }
            if (transform == 0) {
                xDest += x0 - xSrc;
                yDest += y0 - ySrc;
            }
            xSrc = x0;
            ySrc = y0;
            w = x1 - x0;
            h = y1 - y0;
        }
        if (w == 0 || h == 0) {
            return;
        }
        boolean swap = transform >= 4;
        int[] p = anchorImage(xDest, yDest, swap ? h : w, swap ? w : h, anchor);
        if (rs > 1 || src.hiRes()) {
            blit(src, xSrc, ySrc, w, h, transform, p[0], p[1]);
            return;
        }
        BufferedImage bi = src.getBufferedImage();
        if (transform == 0) {
            g2.drawImage(bi, p[0], p[1], p[0] + w, p[1] + h, xSrc, ySrc, xSrc + w, ySrc + h, null);
            return;
        }
        AffineTransform at = new AffineTransform();
        at.translate(p[0], p[1]);
        at.concatenate(Image.matrix(transform, w, h));
        g2.drawImage(bi.getSubimage(xSrc, ySrc, w, h), at, null);
    }

    public void drawRGB(int[] rgbData, int offset, int scanlength, int x, int y, int width, int height,
            boolean processAlpha) {
        if (width <= 0 || height <= 0) {
            return;
        }
        BufferedImage b = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        int[] row = new int[width];
        for (int j = 0; j < height; j++) {
            System.arraycopy(rgbData, offset + j * scanlength, row, 0, width);
            if (!processAlpha) {
                for (int i = 0; i < width; i++) {
                    row[i] |= 0xFF000000;
                }
            }
            b.setRGB(0, j, width, 1, row, 0, width);
        }
        g2.drawImage(b, x, y, null);
    }

    public void copyArea(int xSrc, int ySrc, int width, int height, int xDest, int yDest, int anchor) {
        int[] p = anchorImage(xDest, yDest, width, height, anchor);
        if (rs > 1 && target != null) {
            // Graphics2D.copyArea khong dung duoc khi co phep phong to: sao chep truc tiep tren anh nen
            int sx = (xSrc + tx) * rs;
            int sy = (ySrc + ty) * rs;
            int sw = Math.min(width * rs, target.getWidth() - sx);
            int sh = Math.min(height * rs, target.getHeight() - sy);
            if (sx < 0 || sy < 0 || sw <= 0 || sh <= 0) {
                return;
            }
            BufferedImage part = new BufferedImage(sw, sh, target.getType());
            part.getRaster().setRect(-sx, -sy, target.getRaster());
            java.awt.Graphics2D d = target.createGraphics();
            d.drawImage(part, (p[0] + tx) * rs, (p[1] + ty) * rs, null);
            d.dispose();
            return;
        }
        g2.copyArea(xSrc, ySrc, width, height, p[0] - xSrc, p[1] - ySrc);
    }

    /**
     * Mo rong (khong co trong MIDP): ve anh phong to tai goc (0,0) cua he toa do hien tai.
     * Neu isRate = true thi giu ti le, vua trong khung newWidth x newHeight.
     */
    public void drawZoomImage(Image image, int newWidth, int newHeight, boolean isRate) {
        if (image == null) {
            return;
        }
        int w = newWidth;
        int h = newHeight;
        if (isRate) {
            float s = Math.min((float) newWidth / image.getWidth(), (float) newHeight / image.getHeight());
            w = Math.round(image.getWidth() * s);
            h = Math.round(image.getHeight() * s);
        }
        BufferedImage hdSrc = image.drawSource(rs);
        BufferedImage use = hdSrc != null ? hdSrc : image.getBufferedImage();
        Object oldHint = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        if (hdSrc != null || com.pvtk.desktop.Config.IMG_SMOOTH) {
            // phong to bo dem game: noi suy muot thay vi lay diem gan nhat (gay vo hinh)
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        }
        g2.drawImage(use, 0, 0, w, h, null);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldHint);
    }
}
