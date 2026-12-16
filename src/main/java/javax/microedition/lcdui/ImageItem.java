package javax.microedition.lcdui;

import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;

public class ImageItem extends Item {
    private Image image;
    private final String altText;
    private final int mode;

    public ImageItem(String label, Image img, int layout, String altText) {
        this(label, img, layout, altText, PLAIN);
    }

    public ImageItem(String label, Image img, int layout, String altText, int appearanceMode) {
        super(label);
        this.image = img;
        setLayout(layout);
        this.altText = altText;
        this.mode = appearanceMode;
    }

    public Image getImage() {
        return image;
    }

    public void setImage(Image img) {
        image = img;
    }

    public String getAltText() {
        return altText;
    }

    public int getAppearanceMode() {
        return mode;
    }

    JComponent create() {
        JLabel l = new JLabel();
        if (image != null) {
            l.setIcon(new ImageIcon(image.getBufferedImage()));
        } else if (altText != null) {
            l.setText(altText);
        }
        return row(getLabel(), l);
    }
}
