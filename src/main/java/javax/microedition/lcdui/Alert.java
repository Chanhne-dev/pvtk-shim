package javax.microedition.lcdui;

public class Alert extends Screen {
    public static final int FOREVER = -2;
    /** Hang so mo rong cua ban Android (PowerMsg dung de chia trang/dem nguoc), don vi ms. */
    public static final long DEFAULT_TIMEOUT = 3000;
    public static final Command DISMISS_COMMAND = new Command("OK", Command.OK, 0);

    private String text;
    private Image image;
    private AlertType type;
    private int timeout = 3000;
    private Displayable next;

    public Alert(String title) {
        this(title, null, null, null);
    }

    public Alert(String title, String alertText, Image alertImage, AlertType alertType) {
        setTitle(title);
        this.text = alertText;
        this.image = alertImage;
        this.type = alertType;
    }

    public int getDefaultTimeout() {
        return 3000;
    }

    public int getTimeout() {
        return timeout;
    }

    public void setTimeout(int time) {
        timeout = time;
    }

    public AlertType getType() {
        return type;
    }

    public void setType(AlertType t) {
        type = t;
    }

    public String getString() {
        return text;
    }

    public void setString(String s) {
        text = s;
    }

    public Image getImage() {
        return image;
    }

    public void setImage(Image img) {
        image = img;
    }

    void setNext(Displayable d) {
        next = d;
    }

    Displayable getNext() {
        return next;
    }
}
