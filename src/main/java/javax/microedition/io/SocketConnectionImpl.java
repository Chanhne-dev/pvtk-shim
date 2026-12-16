package javax.microedition.io;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;

final class SocketConnectionImpl implements SocketConnection {
    private final Socket socket = new Socket();

    private final String tag;
    private long rx;
    private long tx;

    SocketConnectionImpl(String host, int port) throws IOException {
        tag = host + ":" + port;
        com.pvtk.desktop.Debug.info("socket " + tag + " dang ket noi...");
        try {
            socket.connect(new InetSocketAddress(host, port), 15000);
        } catch (IOException e) {
            com.pvtk.desktop.Debug.info("socket " + tag + " KET NOI THAT BAI: " + e);
            throw e;
        }
        com.pvtk.desktop.Debug.info("socket " + tag + " DA KET NOI (local port " + socket.getLocalPort() + ")");
    }

    private InputStream in() throws IOException {
        final InputStream raw = socket.getInputStream();
        return new java.io.FilterInputStream(raw) {
            private boolean eofLogged;
            private boolean closed;

            /** MIDP: dong stream KHONG dong ket noi. */
            public void close() {
                if (!closed) {
                    closed = true;
                    com.pvtk.desktop.Debug.log("socket " + tag + " game dong InputStream (socket van mo)");
                }
            }

            public int read() throws IOException {
                int v;
                try {
                    v = super.read();
                } catch (IOException e) {
                    com.pvtk.desktop.Debug.info("socket " + tag + " LOI DOC: " + e);
                    throw e;
                }
                if (v < 0) {
                    eof();
                } else {
                    rx++;
                    if (rx <= 400) {
                        com.pvtk.desktop.Debug.log("RECV " + tag + " 1 byte: " + String.format("%02x", v));
                    }
                }
                return v;
            }

            public int read(byte[] b, int off, int len) throws IOException {
                int n;
                try {
                    n = super.read(b, off, len);
                } catch (IOException e) {
                    com.pvtk.desktop.Debug.info("socket " + tag + " LOI DOC: " + e);
                    throw e;
                }
                if (n < 0) {
                    eof();
                } else if (n > 0) {
                    rx += n;
                    com.pvtk.desktop.Debug.log("RECV " + tag + " " + n + " byte (tong " + rx + "): "
                            + com.pvtk.desktop.Debug.hex(b, off, n, 48));
                }
                return n;
            }

            private void eof() {
                if (!eofLogged) {
                    eofLogged = true;
                    com.pvtk.desktop.Debug.info("socket " + tag + " SERVER DONG KET NOI (EOF) sau khi nhan " + rx
                            + " byte, da gui " + tx + " byte");
                }
            }
        };
    }

    private OutputStream out() throws IOException {
        final OutputStream raw = socket.getOutputStream();
        return new java.io.FilterOutputStream(raw) {
            private boolean closed;

            /** MIDP: dong stream KHONG dong ket noi (chi flush). */
            public void close() throws IOException {
                if (!closed) {
                    closed = true;
                    com.pvtk.desktop.Debug.log("socket " + tag + " game dong OutputStream (socket van mo)");
                    try {
                        raw.flush();
                    } catch (IOException e) {
                        // bo qua
                    }
                }
            }

            public void flush() throws IOException {
                raw.flush();
            }

            public void write(int b) throws IOException {
                try {
                    raw.write(b);
                } catch (IOException e) {
                    com.pvtk.desktop.Debug.info("socket " + tag + " LOI GHI: " + e);
                    throw e;
                }
                tx++;
                if (tx <= 400) {
                    com.pvtk.desktop.Debug.log("SEND " + tag + " 1 byte: " + String.format("%02x", b & 0xff));
                }
            }

            public void write(byte[] b, int off, int len) throws IOException {
                try {
                    raw.write(b, off, len);
                } catch (IOException e) {
                    com.pvtk.desktop.Debug.info("socket " + tag + " LOI GHI: " + e);
                    throw e;
                }
                tx += len;
                com.pvtk.desktop.Debug.log("SEND " + tag + " " + len + " byte (tong " + tx + "): "
                        + com.pvtk.desktop.Debug.hex(b, off, len, 48));
            }
        };
    }

    public void setSocketOption(byte option, int value) throws IOException {
        switch (option) {
            case DELAY:
                socket.setTcpNoDelay(value == 0);
                break;
            case LINGER:
                socket.setSoLinger(value > 0, value);
                break;
            case KEEPALIVE:
                socket.setKeepAlive(value != 0);
                break;
            case RCVBUF:
                socket.setReceiveBufferSize(value);
                break;
            case SNDBUF:
                socket.setSendBufferSize(value);
                break;
            default:
                throw new IllegalArgumentException("option " + option);
        }
    }

    public int getSocketOption(byte option) throws IOException {
        switch (option) {
            case DELAY:
                return socket.getTcpNoDelay() ? 0 : 1;
            case LINGER:
                return Math.max(socket.getSoLinger(), 0);
            case KEEPALIVE:
                return socket.getKeepAlive() ? 1 : 0;
            case RCVBUF:
                return socket.getReceiveBufferSize();
            case SNDBUF:
                return socket.getSendBufferSize();
            default:
                throw new IllegalArgumentException("option " + option);
        }
    }

    public String getLocalAddress() throws IOException {
        return socket.getLocalAddress().getHostAddress();
    }

    public int getLocalPort() throws IOException {
        return socket.getLocalPort();
    }

    public String getAddress() throws IOException {
        return socket.getInetAddress().getHostAddress();
    }

    public int getPort() throws IOException {
        return socket.getPort();
    }

    public InputStream openInputStream() throws IOException {
        return in();
    }

    public DataInputStream openDataInputStream() throws IOException {
        return new DataInputStream(in());
    }

    public OutputStream openOutputStream() throws IOException {
        return out();
    }

    public DataOutputStream openDataOutputStream() throws IOException {
        return new DataOutputStream(out());
    }

    public void close() throws IOException {
        com.pvtk.desktop.Debug.info("socket " + tag + " dong (game goi close) - da nhan " + rx + " byte, gui " + tx + " byte");
        socket.close();
    }
}
