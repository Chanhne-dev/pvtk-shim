package javax.microedition.midlet;

import java.io.InputStream;
import java.util.Properties;
import javax.microedition.io.ConnectionNotFoundException;

public abstract class MIDlet {
    /** Hang so mo rong cua ban Android (code game dung de ghep URL). */
    public static final String PROTOCOL_HTTP = "http://";
    public static final String PROTOCOL_HTTPS = "https://";
    public static final String PROTOCOL_EMAIL = "email:";
    public static final String PROTOCOL_PHONE = "tel:";
    public static final String PROTOCOL_SMS = "sms:";

    private static Properties props;

    protected MIDlet() {
    }

    protected abstract void startApp() throws MIDletStateChangeException;

    protected abstract void pauseApp();

    protected abstract void destroyApp(boolean unconditional) throws MIDletStateChangeException;

    public final void notifyDestroyed() {
        StringBuilder sb = new StringBuilder("Game goi notifyDestroyed() -> thoat (gStage cuoi = "
                + com.pvtk.desktop.GameGuard.lastStage() + "). Luong goi:");
        for (StackTraceElement e : Thread.currentThread().getStackTrace()) {
            sb.append("\n    ").append(e);
        }
        com.pvtk.desktop.Debug.info(sb.toString());
        System.exit(0);
    }

    public final void notifyPaused() {
    }

    public final void resumeRequest() {
    }

    public final synchronized String getAppProperty(String key) {
        if (props == null) {
            props = new Properties();
            try (InputStream in = MIDlet.class.getResourceAsStream("/jad.properties")) {
                if (in != null) {
                    props.load(in);
                }
            } catch (Exception e) {
                // bo qua
            }
        }
        return props.getProperty(key);
    }

    public final boolean platformRequest(String url) throws ConnectionNotFoundException {
        try {
            if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop.getDesktop().browse(new java.net.URI(url));
                return false;
            }
        } catch (Exception e) {
            // roi xuong throw ben duoi
        }
        throw new ConnectionNotFoundException("platformRequest: " + url);
    }
}
