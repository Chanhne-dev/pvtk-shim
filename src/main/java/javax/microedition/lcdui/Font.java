package javax.microedition.lcdui;

import com.pvtk.desktop.Config;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.TextAttribute;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public final class Font {
    public static final int FACE_SYSTEM = 0;
    public static final int FACE_MONOSPACE = 32;
    public static final int FACE_PROPORTIONAL = 64;
    public static final int STYLE_PLAIN = 0;
    public static final int STYLE_BOLD = 1;
    public static final int STYLE_ITALIC = 2;
    public static final int STYLE_UNDERLINED = 4;
    public static final int SIZE_SMALL = 8;
    public static final int SIZE_MEDIUM = 0;
    public static final int SIZE_LARGE = 16;
    public static final int FONT_STATIC_TEXT = 0;
    public static final int FONT_INPUT_TEXT = 1;

    private static final Map<Integer, Font> CACHE = new HashMap<Integer, Font>();
    private static final Graphics2D SCRATCH;

    static {
        SCRATCH = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB).createGraphics();
        SCRATCH.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    /** Font tu file (-Dpvtk.fontfile hoac /fonts/game.ttf|otf trong classpath), null neu khong co. */
    private static java.awt.Font customFont;
    private static int customGen = -1;

    /** Font tu file hien hanh (doi duoc luc chay qua FontSettings), nap lai khi cai dat doi. */
    private static synchronized java.awt.Font custom() {
        int g = com.pvtk.desktop.FontSettings.generation();
        if (customGen != g) {
            customFont = loadCustom(com.pvtk.desktop.FontSettings.file());
            customGen = g;
        }
        return customFont;
    }

    private static java.awt.Font loadCustom(String path) {
        java.io.InputStream in = null;
        try {
            if (path.length() > 0) {
                in = new java.io.FileInputStream(path);
            } else {
                for (String n : new String[] {"/fonts/game.ttf", "/fonts/game.otf"}) {
                    in = Font.class.getResourceAsStream(n);
                    if (in != null) {
                        break;
                    }
                }
            }
            if (in == null) {
                return null;
            }
            java.awt.Font f = java.awt.Font.createFont(java.awt.Font.TRUETYPE_FONT, in);
            java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(f);
            String sample = "\u0103\u00e2\u00ea\u00f4\u01a1\u01b0\u0111\u1ea1\u1ebf\u1ed3";
            if (f.canDisplayUpTo(sample) >= 0) {
                com.pvtk.desktop.Debug.warn("FONT " + f.getFontName() + " thieu glyph tieng Viet (se hien o vuong)");
            }
            com.pvtk.desktop.Debug.warn("FONT tuy chinh: " + f.getFontName());
            return f;
        } catch (Exception e) {
            com.pvtk.desktop.Debug.warn("Khong nap duoc font tuy chinh: " + e);
            return null;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (java.io.IOException e) {
                    // bo qua
                }
            }
        }
    }

    private final int face;
    private final int style;
    private final int size;
    private java.awt.Font awt;
    private int height;
    private int baseline;
    /** Font he thong cung co/kieu, dung cho ky tu ma font tuy chinh khong co (null neu khong dung font tuy chinh). */
    private java.awt.Font fallback;
    /** Doi cai dat font -> Font cu (game giu tham chieu) tu tinh lai. */
    private int builtGen = -1;

    private Font(int face, int style, int size) {
        this.face = face;
        this.style = style;
        this.size = size;
        sync();
    }

    private synchronized void sync() {
        if (builtGen == com.pvtk.desktop.FontSettings.generation()) {
            return;
        }
        builtGen = com.pvtk.desktop.FontSettings.generation();
        java.awt.Font cu = custom();
        String family = face == FACE_MONOSPACE ? java.awt.Font.MONOSPACED : com.pvtk.desktop.FontSettings.family();
        int px = Math.max(Config.FONT_MIN,
                (int) Math.round((size == SIZE_SMALL ? 12 : size == SIZE_LARGE ? 18 : 14)
                        * com.pvtk.desktop.FontSettings.scale()));
        int awtStyle = ((style & STYLE_BOLD) != 0 ? java.awt.Font.BOLD : 0)
                | ((style & STYLE_ITALIC) != 0 ? java.awt.Font.ITALIC : 0);
        java.awt.Font f = cu != null ? cu.deriveFont(awtStyle, (float) px)
                : new java.awt.Font(family, awtStyle, px);
        if ((style & STYLE_UNDERLINED) != 0) {
            Map<TextAttribute, Object> attrs = new HashMap<TextAttribute, Object>();
            attrs.put(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON);
            f = f.deriveFont(attrs);
        }
        this.awt = f;
        this.fallback = cu != null ? new java.awt.Font("Dialog", awtStyle, px) : null;
        synchronized (SCRATCH) {
            FontMetrics fm = SCRATCH.getFontMetrics(f);
            this.height = fm.getHeight();
            this.baseline = fm.getAscent();
        }
    }

    public static synchronized Font getFont(int face, int style, int size) {
        Integer key = Integer.valueOf(face | (style << 8) | (size << 16));
        Font f = CACHE.get(key);
        if (f == null) {
            f = new Font(face, style, size);
            CACHE.put(key, f);
        }
        return f;
    }

    public static Font getDefaultFont() {
        return getFont(FACE_SYSTEM, STYLE_PLAIN, SIZE_MEDIUM);
    }

    public static Font getFont(int fontSpecifier) {
        return getDefaultFont();
    }

    public int getStyle() {
        return style;
    }

    public int getSize() {
        return size;
    }

    public int getFace() {
        return face;
    }

    public boolean isPlain() {
        return style == STYLE_PLAIN;
    }

    public boolean isBold() {
        return (style & STYLE_BOLD) != 0;
    }

    public boolean isItalic() {
        return (style & STYLE_ITALIC) != 0;
    }

    public boolean isUnderlined() {
        return (style & STYLE_UNDERLINED) != 0;
    }

    public int getHeight() {
        sync();
        return height;
    }

    public int getBaselinePosition() {
        sync();
        return baseline;
    }

    /** Font dung cho ky tu c: font chinh, hoac font he thong neu font tuy chinh thieu glyph. */
    private java.awt.Font fontFor(char c) {
        return fallback != null && !awt.canDisplay(c) ? fallback : awt;
    }

    private boolean needsFallback(String s) {
        if (fallback == null) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            if (!awt.canDisplay(s.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    public int charWidth(char ch) {
        sync();
        synchronized (SCRATCH) {
            return SCRATCH.getFontMetrics(fontFor(ch)).charWidth(ch);
        }
    }

    public int charsWidth(char[] ch, int offset, int length) {
        return stringWidth(new String(ch, offset, length));
    }

    public int stringWidth(String str) {
        sync();
        synchronized (SCRATCH) {
            if (!needsFallback(str)) {
                return SCRATCH.getFontMetrics(awt).stringWidth(str);
            }
            int w = 0;
            int i = 0;
            while (i < str.length()) {
                java.awt.Font cur = fontFor(str.charAt(i));
                int j = i + 1;
                while (j < str.length() && fontFor(str.charAt(j)) == cur) {
                    j++;
                }
                w += SCRATCH.getFontMetrics(cur).stringWidth(str.substring(i, j));
                i = j;
            }
            return w;
        }
    }

    /** Ve chuoi tai (x, baseline); ky tu thieu trong font tuy chinh duoc ve bang font he thong. */
    void draw(Graphics2D g2, String str, int x, int base) {
        sync();
        if (!needsFallback(str)) {
            g2.drawString(str, x, base);
            return;
        }
        java.awt.Font keep = g2.getFont();
        int i = 0;
        while (i < str.length()) {
            java.awt.Font cur = fontFor(str.charAt(i));
            int j = i + 1;
            while (j < str.length() && fontFor(str.charAt(j)) == cur) {
                j++;
            }
            String run = str.substring(i, j);
            g2.setFont(cur);
            g2.drawString(run, x, base);
            x += g2.getFontMetrics(cur).stringWidth(run);
            i = j;
        }
        g2.setFont(keep);
    }

    public int substringWidth(String str, int offset, int len) {
        return stringWidth(str.substring(offset, offset + len));
    }

    /** Chi dung noi bo / desktop. */
    public java.awt.Font awtFont() {
        sync();
        return awt;
    }
}
