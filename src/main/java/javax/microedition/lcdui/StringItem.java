package javax.microedition.lcdui;

import javax.swing.JComponent;
import javax.swing.JLabel;

public class StringItem extends Item {
    private String text;
    private final int mode;

    public StringItem(String label, String text) {
        this(label, text, PLAIN);
    }

    public StringItem(String label, String text, int appearanceMode) {
        super(label);
        this.text = text;
        this.mode = appearanceMode;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public int getAppearanceMode() {
        return mode;
    }

    JComponent create() {
        String l = getLabel();
        String t = (l == null || l.length() == 0 ? "" : l + " ") + (text == null ? "" : text);
        return new JLabel("<html>" + t.replace("&", "&amp;").replace("<", "&lt;").replace("\n", "<br>") + "</html>");
    }
}
