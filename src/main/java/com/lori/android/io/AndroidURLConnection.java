package com.lori.android.io;

import javax.microedition.io.HttpConnection;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** HttpConnection cua MIDP dua tren HttpURLConnection (ten giu nguyen nhu ban Android de code game ep kieu duoc). */
public class AndroidURLConnection implements HttpConnection {
    private final String url;
    private final URL u;
    private final HttpURLConnection conn;
    private String method = GET;
    private boolean connected;
    private ByteArrayOutputStream body;
    private InputStream in;
    private boolean closed;
    private List<String> keys;
    private List<String> values;

    public AndroidURLConnection(String url) throws IOException {
        this.url = url;
        this.u = new URL(url);
        this.conn = (HttpURLConnection) u.openConnection();
        conn.setInstanceFollowRedirects(false);
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(30000);
        conn.setUseCaches(false);
    }

    public void setConnectTimeout(int ms) {
        conn.setConnectTimeout(ms);
    }

    public void setReadTimeout(int ms) {
        conn.setReadTimeout(ms);
    }

    private void connect() throws IOException {
        if (connected) {
            return;
        }
        conn.setRequestMethod(method);
        if (body != null && !HEAD.equals(method) && !GET.equals(method)) {
            conn.setDoOutput(true);
            byte[] data = body.toByteArray();
            conn.setFixedLengthStreamingMode(data.length);
            OutputStream os = conn.getOutputStream();
            os.write(data);
            os.flush();
            os.close();
        }
        connected = true;
    }

    private void loadHeaders() throws IOException {
        connect();
        if (keys != null) {
            return;
        }
        keys = new ArrayList<String>();
        values = new ArrayList<String>();
        for (Map.Entry<String, List<String>> e : conn.getHeaderFields().entrySet()) {
            if (e.getKey() == null) {
                continue;
            }
            for (String v : e.getValue()) {
                keys.add(e.getKey());
                values.add(v);
            }
        }
    }

    public String getURL() {
        return url;
    }

    public String getProtocol() {
        return u.getProtocol();
    }

    public String getHost() {
        return u.getHost();
    }

    public String getFile() {
        return u.getPath();
    }

    public String getRef() {
        return u.getRef();
    }

    public String getQuery() {
        return u.getQuery();
    }

    public int getPort() {
        return u.getPort() == -1 ? u.getDefaultPort() : u.getPort();
    }

    public String getRequestMethod() {
        return method;
    }

    public void setRequestMethod(String m) throws IOException {
        if (connected) {
            throw new IOException("already connected");
        }
        if (!GET.equals(m) && !HEAD.equals(m) && !POST.equals(m)) {
            throw new IOException("bad method " + m);
        }
        method = m;
    }

    public String getRequestProperty(String key) {
        return conn.getRequestProperty(key);
    }

    public void setRequestProperty(String key, String value) throws IOException {
        if (connected) {
            throw new IOException("already connected");
        }
        conn.setRequestProperty(key, value);
    }

    public int getResponseCode() throws IOException {
        connect();
        return conn.getResponseCode();
    }

    public String getResponseMessage() throws IOException {
        connect();
        return conn.getResponseMessage();
    }

    public long getExpiration() throws IOException {
        connect();
        return conn.getExpiration();
    }

    public long getDate() throws IOException {
        connect();
        return conn.getDate();
    }

    public long getLastModified() throws IOException {
        connect();
        return conn.getLastModified();
    }

    public String getHeaderField(String name) throws IOException {
        connect();
        return conn.getHeaderField(name);
    }

    public String getHeaderField(int n) throws IOException {
        loadHeaders();
        return n >= 0 && n < values.size() ? values.get(n) : null;
    }

    public int getHeaderFieldInt(String name, int def) throws IOException {
        connect();
        return conn.getHeaderFieldInt(name, def);
    }

    public long getHeaderFieldDate(String name, long def) throws IOException {
        connect();
        return conn.getHeaderFieldDate(name, def);
    }

    public String getHeaderFieldKey(int n) throws IOException {
        loadHeaders();
        return n >= 0 && n < keys.size() ? keys.get(n) : null;
    }

    public String getType() {
        try {
            connect();
        } catch (IOException e) {
            return null;
        }
        return conn.getContentType();
    }

    public String getEncoding() {
        try {
            connect();
        } catch (IOException e) {
            return null;
        }
        return conn.getContentEncoding();
    }

    public long getLength() {
        try {
            connect();
        } catch (IOException e) {
            return -1;
        }
        return conn.getContentLength();
    }

    public InputStream openInputStream() throws IOException {
        if (closed) {
            throw new IOException("closed");
        }
        connect();
        if (in == null) {
            int code = conn.getResponseCode();
            InputStream s = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
            in = s != null ? s : new ByteArrayInputStream(new byte[0]);
        }
        return in;
    }

    public DataInputStream openDataInputStream() throws IOException {
        return new DataInputStream(openInputStream());
    }

    public OutputStream openOutputStream() throws IOException {
        if (connected) {
            throw new IOException("already connected");
        }
        if (body == null) {
            body = new ByteArrayOutputStream();
            if (GET.equals(method)) {
                // MIDP: mo output stream thi coi nhu POST neu chua dat method
                method = POST;
            }
        }
        return body;
    }

    public DataOutputStream openDataOutputStream() throws IOException {
        return new DataOutputStream(openOutputStream());
    }

    public void close() throws IOException {
        closed = true;
        if (in != null) {
            try {
                in.close();
            } catch (IOException e) {
                // bo qua
            }
        }
        conn.disconnect();
    }
}
