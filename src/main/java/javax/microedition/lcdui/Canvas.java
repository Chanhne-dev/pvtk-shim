package javax.microedition.lcdui;

public abstract class Canvas extends Displayable {
    public static final int UP = 1;
    public static final int LEFT = 2;
    public static final int RIGHT = 5;
    public static final int DOWN = 6;
    public static final int FIRE = 8;
    public static final int GAME_A = 9;
    public static final int GAME_B = 10;
    public static final int GAME_C = 11;
    public static final int GAME_D = 12;

    public static final int KEY_NUM0 = 48;
    public static final int KEY_NUM1 = 49;
    public static final int KEY_NUM2 = 50;
    public static final int KEY_NUM3 = 51;
    public static final int KEY_NUM4 = 52;
    public static final int KEY_NUM5 = 53;
    public static final int KEY_NUM6 = 54;
    public static final int KEY_NUM7 = 55;
    public static final int KEY_NUM8 = 56;
    public static final int KEY_NUM9 = 57;
    public static final int KEY_STAR = 42;
    public static final int KEY_POUND = 35;

    private volatile boolean dirty = true;
    private boolean fullScreen;

    protected Canvas() {
    }

    protected abstract void paint(Graphics g);

    protected void showNotify() {
    }

    protected void hideNotify() {
    }

    protected void keyPressed(int keyCode) {
    }

    protected void keyReleased(int keyCode) {
    }

    protected void keyRepeated(int keyCode) {
    }

    protected void pointerPressed(int x, int y) {
    }

    protected void pointerReleased(int x, int y) {
    }

    protected void pointerDragged(int x, int y) {
    }

    public void setFullScreenMode(boolean mode) {
        fullScreen = mode;
    }

    public boolean isDoubleBuffered() {
        return true;
    }

    public boolean hasPointerEvents() {
        return true;
    }

    public boolean hasPointerMotionEvents() {
        return true;
    }

    public boolean hasRepeatEvents() {
        return true;
    }

    public void repaint() {
        dirty = true;
        DesktopScreen.get().requestPaint(this);
    }

    public void repaint(int x, int y, int width, int height) {
        repaint();
    }

    public void serviceRepaints() {
        com.pvtk.desktop.GameGuard.checkAbort();
        paintNow();
    }

    /** Ve ngay tren thread hien tai neu dang co yeu cau ve. */
    void paintNow() {
        DesktopScreen s = DesktopScreen.get();
        synchronized (s.paintLock) {
            if (!dirty || s.currentCanvas() != this) {
                return;
            }
            dirty = false;
            Graphics g = s.newGraphics();
            try {
                paint(g);
            } catch (Throwable t) {
                t.printStackTrace();
                com.pvtk.desktop.UiProbe.onPaintError(t);
            } finally {
                g.dispose();
            }
            s.present();
        }
    }

    void markDirty() {
        dirty = true;
    }

    public int getGameAction(int keyCode) {
        switch (keyCode) {
            case -1:
            case KEY_NUM2:
                return UP;
            case -2:
            case KEY_NUM8:
                return DOWN;
            case -3:
            case KEY_NUM4:
                return LEFT;
            case -4:
            case KEY_NUM6:
                return RIGHT;
            case -5:
            case KEY_NUM5:
                return FIRE;
            case KEY_NUM1:
                return GAME_A;
            case KEY_NUM3:
                return GAME_B;
            case KEY_NUM7:
                return GAME_C;
            case KEY_NUM9:
                return GAME_D;
            default:
                return 0;
        }
    }

    public int getKeyCode(int gameAction) {
        switch (gameAction) {
            case UP:
                return -1;
            case DOWN:
                return -2;
            case LEFT:
                return -3;
            case RIGHT:
                return -4;
            case FIRE:
                return -5;
            case GAME_A:
                return KEY_NUM1;
            case GAME_B:
                return KEY_NUM3;
            case GAME_C:
                return KEY_NUM7;
            case GAME_D:
                return KEY_NUM9;
            default:
                throw new IllegalArgumentException("gameAction " + gameAction);
        }
    }

    public String getKeyName(int keyCode) {
        switch (keyCode) {
            case -1:
                return "UP";
            case -2:
                return "DOWN";
            case -3:
                return "LEFT";
            case -4:
                return "RIGHT";
            case -5:
                return "SELECT";
            case -6:
                return "SOFT1";
            case -7:
                return "SOFT2";
            case -8:
                return "CLEAR";
            default:
                return keyCode > 0 ? String.valueOf((char) keyCode) : "KEY" + keyCode;
        }
    }
}
