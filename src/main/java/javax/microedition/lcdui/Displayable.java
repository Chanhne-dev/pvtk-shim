package javax.microedition.lcdui;

import com.pvtk.desktop.Config;
import java.util.ArrayList;
import java.util.List;

public abstract class Displayable {
    private String title;
    private CommandListener listener;
    private final List<Command> commands = new ArrayList<Command>();
    volatile Display shownOn;

    public void setTitle(String s) {
        title = s;
    }

    public String getTitle() {
        return title;
    }

    public void addCommand(Command cmd) {
        if (cmd == null) {
            throw new NullPointerException("cmd");
        }
        synchronized (commands) {
            if (!commands.contains(cmd)) {
                commands.add(cmd);
            }
        }
    }

    public void removeCommand(Command cmd) {
        synchronized (commands) {
            commands.remove(cmd);
        }
    }

    public void setCommandListener(CommandListener l) {
        listener = l;
    }

    CommandListener getCommandListener() {
        return listener;
    }

    List<Command> getCommands() {
        synchronized (commands) {
            return new ArrayList<Command>(commands);
        }
    }

    public boolean isShown() {
        return shownOn != null && shownOn.getCurrent() == this;
    }

    public int getWidth() {
        return Config.WIDTH;
    }

    public int getHeight() {
        return Config.HEIGHT;
    }

    protected void sizeChanged(int w, int h) {
    }

    void fireCommand(Command c) {
        CommandListener l = listener;
        if (l != null) {
            l.commandAction(c, this);
        }
    }
}
