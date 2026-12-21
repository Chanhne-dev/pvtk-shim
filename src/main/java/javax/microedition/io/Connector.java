package javax.microedition.io;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import javax.microedition.io.file.FileConnectionImpl;

public class Connector {
    public static final int READ = 1;
    public static final int WRITE = 2;
    public static final int READ_WRITE = 3;

    private Connector() {
    }

    public static Connection open(String name) throws IOException {
        return open(name, READ_WRITE, false);
    }

    public static Connection open(String name, int mode) throws IOException {
        return open(name, mode, false);
    }

    public static Connection open(String name, int mode, boolean timeouts) throws IOException {
        com.pvtk.desktop.Debug.warn("MO KET NOI: " + name);
        try {
            return open0(name, mode, timeouts);
        } catch (IOException e) {
            com.pvtk.desktop.Debug.warn("KET NOI LOI: " + name + " -> " + e);
            throw e;
        } catch (RuntimeException e) {
            com.pvtk.desktop.Debug.warn("KET NOI LOI: " + name + " -> " + e);
            throw e;
        }
    }

    private static Connection open0(String name, int mode, boolean timeouts) throws IOException {
        if (name == null) {
            throw new IllegalArgumentException("null name");
        }
        String lower = name.toLowerCase();
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            return new com.lori.android.io.AndroidURLConnection(name);
        }
        if (lower.startsWith("socket://")) {
            String hp = name.substring("socket://".length());
            int slash = hp.indexOf('/');
            if (slash >= 0) {
                hp = hp.substring(0, slash);
            }
            int colon = hp.lastIndexOf(':');
            if (colon <= 0) {
                throw new ConnectionNotFoundException("socket server khong ho tro: " + name);
            }
            String[] t = com.pvtk.desktop.ServerConfig.resolve(hp.substring(0, colon), Integer.parseInt(hp.substring(colon + 1)));
            if (!t[0].equals(hp.substring(0, colon)) || !t[1].equals(hp.substring(colon + 1))) {
                com.pvtk.desktop.Debug.warn("SERVER TUY CHINH: " + hp + " -> " + t[0] + ":" + t[1]);
            }
            return new SocketConnectionImpl(t[0], Integer.parseInt(t[1]));
        }
        if (lower.startsWith("file://")) {
            return new FileConnectionImpl(name, mode);
        }
        throw new ConnectionNotFoundException("Khong ho tro giao thuc: " + name);
    }

    public static DataInputStream openDataInputStream(String name) throws IOException {
        return ((InputConnection) open(name, READ)).openDataInputStream();
    }

    public static DataOutputStream openDataOutputStream(String name) throws IOException {
        return ((OutputConnection) open(name, WRITE)).openDataOutputStream();
    }

    public static InputStream openInputStream(String name) throws IOException {
        return ((InputConnection) open(name, READ)).openInputStream();
    }

    public static OutputStream openOutputStream(String name) throws IOException {
        return ((OutputConnection) open(name, WRITE)).openOutputStream();
    }
}
