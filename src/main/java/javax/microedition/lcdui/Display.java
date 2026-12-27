package javax.microedition.lcdui;

import java.awt.EventQueue;
import java.util.HashMap;
import java.util.Map;
import javax.microedition.midlet.MIDlet;

public class Display {
    private static final Map<MIDlet, Display> DISPLAYS = new HashMap<MIDlet, Display>();

    private volatile Displayable current;

    private Display() {
    }

    public static synchronized Display getDisplay(MIDlet m) {
        Display d = DISPLAYS.get(m);
        if (d == null) {
            d = new Display();
            DISPLAYS.put(m, d);
        }
        return d;
    }

    public Displayable getCurrent() {
        return current;
    }

    public void setCurrent(Displayable next) {
        if (next == null) {
            return;
        }
        if (next instanceof Form && com.pvtk.desktop.GameGuard.runGuard()
                && com.pvtk.desktop.GameGuard.swallowRunError(next.getTitle(), ((Form) next).describe())) {
            return;
        }
        com.pvtk.desktop.Debug.log("setCurrent: " + next.getClass().getName());
        Displayable old = current;
        current = next;
        next.shownOn = this;
        DesktopScreen.get().show(old, next, this);
    }

    public void setCurrent(Alert alert, Displayable nextDisplayable) {
        alert.setNext(nextDisplayable);
        setCurrent(alert);
    }

    public void setCurrentItem(Item item) {
        if (item != null && item.owner != null) {
            setCurrent(item.owner);
        }
    }

    public void callSerially(Runnable r) {
        EventQueue.invokeLater(r);
    }

    public boolean isColor() {
        return true;
    }

    public int numColors() {
        return 16777216;
    }

    public int numAlphaLevels() {
        return 256;
    }

    public int getColor(int colorSpecifier) {
        switch (colorSpecifier) {
            case 0: // COLOR_BACKGROUND
            case 4: // COLOR_HIGHLIGHTED_BACKGROUND?
                return 0xFFFFFF;
            default:
                return 0x000000;
        }
    }

    public int getBorderStyle(boolean highlighted) {
        return Graphics.SOLID;
    }

    public boolean flashBacklight(int duration) {
        return false;
    }

    public boolean vibrate(int duration) {
        return false;
    }

    public int getBestImageWidth(int imageType) {
        return 64;
    }

    public int getBestImageHeight(int imageType) {
        return 64;
    }
}
