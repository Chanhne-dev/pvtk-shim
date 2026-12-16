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

    private final int face;
    private final int style;
    private final int size;
    private final java.awt.Font awt;
    private final int height;
    private final int baseline;

    private Font(int face, int style, int size) {
        this.face = face;
        this.style = style;
        this.size = size;
        String family = face == FACE_MONOSPACE ? java.awt.Font.MONOSPACED : Config.FONT;
        int px = (int) Math.round((size == SIZE_SMALL ? 12 : size == SIZE_LARGE ? 18 : 14) * Config.FONT_SCALE);
        int awtStyle = ((style & STYLE_BOLD) != 0 ? java.awt.Font.BOLD : 0)
                | ((style & STYLE_ITALIC) != 0 ? java.awt.Font.ITALIC : 0);
        java.awt.Font f = new java.awt.Font(family, awtStyle, px);
        if ((style & STYLE_UNDERLINED) != 0) {
            Map<TextAttribute, Object> attrs = new HashMap<TextAttribute, Object>();
            attrs.put(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON);
            f = f.deriveFont(attrs);
        }
        this.awt = f;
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
        return height;
    }

    public int getBaselinePosition() {
        return baseline;
    }

    public int charWidth(char ch) {
        synchronized (SCRATCH) {
            return SCRATCH.getFontMetrics(awt).charWidth(ch);
        }
    }

    public int charsWidth(char[] ch, int offset, int length) {
        synchronized (SCRATCH) {
            return SCRATCH.getFontMetrics(awt).charsWidth(ch, offset, length);
        }
    }

    public int stringWidth(String str) {
        synchronized (SCRATCH) {
            return SCRATCH.getFontMetrics(awt).stringWidth(str);
        }
    }

    public int substringWidth(String str, int offset, int len) {
        return stringWidth(str.substring(offset, offset + len));
    }

    /** Chi dung noi bo / desktop. */
    public java.awt.Font awtFont() {
        return awt;
    }
}
