package javax.microedition.lcdui;

import com.pvtk.desktop.Config;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Set;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * Cua so Swing hien thi Canvas cua game: ve vao back buffer W x H co dinh,
 * phong to ra cua so (giu ti le), chuyen phim/chuot thanh su kien J2ME.
 */
final class DesktopScreen {
    private static DesktopScreen instance;

    static synchronized DesktopScreen get() {
        if (instance == null) {
            instance = new DesktopScreen();
        }
        return instance;
    }

    final Object paintLock = new Object();
    private final int w = Config.WIDTH;
    private final int h = Config.HEIGHT;
    private final BufferedImage buf = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
    private volatile BufferedImage front = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
    private volatile Canvas canvas;
    private JFrame frame;
    private ScreenPanel panel;
    private final Object wake = new Object();
    private boolean pending;
    private final Set<Integer> down = new HashSet<Integer>();

    private DesktopScreen() {
        if (!GraphicsEnvironment.isHeadless()) {
            runOnEdt(new Runnable() {
                public void run() {
                    build();
                }
            });
        }
        Thread t = new Thread(new Runnable() {
            public void run() {
                loop();
            }
        }, "lcdui-repaint");
        t.setDaemon(true);
        t.start();
    }

    static void runOnEdt(Runnable r) {
        if (EventQueue.isDispatchThread()) {
            r.run();
            return;
        }
        try {
            EventQueue.invokeAndWait(r);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    JFrame getFrame() {
        return frame;
    }

    Canvas currentCanvas() {
        return canvas;
    }

    BufferedImage buffer() {
        return buf;
    }

    private void build() {
        String title = "J2ME";
        String n = new javax.microedition.midlet.MIDlet() {
            protected void startApp() {
            }

            protected void pauseApp() {
            }

            protected void destroyApp(boolean u) {
            }
        }.getAppProperty("MIDlet-Name");
        if (n != null) {
            title = n + " (desktop)";
        }
        frame = new JFrame(title);
        panel = new ScreenPanel();
        frame.setContentPane(panel);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                System.exit(0);
            }
        });
        frame.pack();
        frame.setLocationRelativeTo(null);
        // F12 hoat dong ke ca khi cua so chua co focus ban phim
        java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(
                new java.awt.KeyEventDispatcher() {
                    public boolean dispatchKeyEvent(KeyEvent e) {
                        if (e.getID() == KeyEvent.KEY_PRESSED && e.getKeyCode() == KeyEvent.VK_F12) {
                            com.pvtk.desktop.Debug.dumpThreads();
                            return true;
                        }
                        if (e.getID() == KeyEvent.KEY_PRESSED && e.getKeyCode() == KeyEvent.VK_F11) {
                            com.pvtk.desktop.UiProbe.dump("F11");
                            return true;
                        }
                        return false;
                    }
                });
    }

    Graphics newGraphics() {
        return new Graphics(buf.createGraphics(), w, h);
    }

    /** Goi trong paintLock: chup back buffer thanh khung hinh de EDT ve ma khong can khoa. */
    void present() {
        BufferedImage copy = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        copy.getRaster().setRect(buf.getRaster());
        front = copy;
        if (panel != null) {
            panel.repaint();
        }
    }

    void requestPaint(Canvas c) {
        synchronized (wake) {
            pending = true;
            wake.notifyAll();
        }
    }

    private void loop() {
        for (;;) {
            synchronized (wake) {
                while (!pending) {
                    try {
                        wake.wait();
                    } catch (InterruptedException e) {
                        return;
                    }
                }
                pending = false;
            }
            Canvas c = canvas;
            if (c != null) {
                c.paintNow();
            }
        }
    }

    /** Doi man hinh hien tai. */
    void show(final Displayable old, final Displayable next, final Display display) {
        if (old instanceof Canvas && old != next) {
            safeHide((Canvas) old);
        }
        if (next instanceof Canvas) {
            final Canvas c = (Canvas) next;
            canvas = c;
            c.markDirty();
            if (frame != null) {
                runOnEdt(new Runnable() {
                    public void run() {
                        HighLevelUI.hideAll();
                        frame.setVisible(true);
                        frame.toFront();
                        panel.requestFocusInWindow();
                    }
                });
            }
            try {
                c.showNotify();
            } catch (Throwable t) {
                t.printStackTrace();
            }
            requestPaint(c);
        } else {
            canvas = null;
            if (frame != null) {
                HighLevelUI.show(display, next, frame);
            }
        }
    }

    private void safeHide(Canvas c) {
        try {
            c.hideNotify();
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    // ---------- su kien ----------

    private static int mapKey(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:
                return -1;
            case KeyEvent.VK_DOWN:
                return -2;
            case KeyEvent.VK_LEFT:
                return -3;
            case KeyEvent.VK_RIGHT:
                return -4;
            case KeyEvent.VK_ENTER:
                return -5;
            case KeyEvent.VK_F1:
                return -6;
            case KeyEvent.VK_F2:
            case KeyEvent.VK_ESCAPE:
                return -7;
            case KeyEvent.VK_BACK_SPACE:
            case KeyEvent.VK_F3:
                return -8;
            case KeyEvent.VK_NUMPAD0:
                return 48;
            case KeyEvent.VK_NUMPAD1:
                return 49;
            case KeyEvent.VK_NUMPAD2:
                return 50;
            case KeyEvent.VK_NUMPAD3:
                return 51;
            case KeyEvent.VK_NUMPAD4:
                return 52;
            case KeyEvent.VK_NUMPAD5:
                return 53;
            case KeyEvent.VK_NUMPAD6:
                return 54;
            case KeyEvent.VK_NUMPAD7:
                return 55;
            case KeyEvent.VK_NUMPAD8:
                return 56;
            case KeyEvent.VK_NUMPAD9:
                return 57;
            case KeyEvent.VK_MULTIPLY:
                return 42;
            case KeyEvent.VK_SHIFT:
            case KeyEvent.VK_CONTROL:
            case KeyEvent.VK_ALT:
            case KeyEvent.VK_META:
            case KeyEvent.VK_CAPS_LOCK:
            case KeyEvent.VK_WINDOWS:
                return 0;
            default:
                char ch = e.getKeyChar();
                if (ch != KeyEvent.CHAR_UNDEFINED && ch > 0) {
                    return ch;
                }
                return 0;
        }
    }

    private void keyEvent(KeyEvent e, boolean press) {
        Canvas c = canvas;
        int code = mapKey(e);
        if (com.pvtk.desktop.Debug.ON && press) {
            com.pvtk.desktop.Debug.log("phim " + KeyEvent.getKeyText(e.getKeyCode()) + " -> keyCode " + code
                    + (c == null ? " (chua co canvas)" : ""));
        }
        if (c == null || code == 0) {
            return;
        }
        try {
            if (press) {
                boolean repeat;
                synchronized (down) {
                    repeat = !down.add(e.getKeyCode());
                }
                if (repeat) {
                    c.keyRepeated(code);
                } else {
                    c.keyPressed(code);
                }
            } else {
                synchronized (down) {
                    down.remove(e.getKeyCode());
                }
                c.keyReleased(code);
            }
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    private final class ScreenPanel extends JPanel {
        private int dx;
        private int dy;
        private int dw = w;
        private int dh = h;

        ScreenPanel() {
            setPreferredSize(new Dimension((int) Math.round(w * Config.SCALE), (int) Math.round(h * Config.SCALE)));
            setBackground(Color.BLACK);
            setFocusable(true);
            setFocusTraversalKeysEnabled(false);
            addKeyListener(new KeyAdapter() {
                public void keyPressed(KeyEvent e) {
                    keyEvent(e, true);
                    e.consume();
                }

                public void keyReleased(KeyEvent e) {
                    keyEvent(e, false);
                    e.consume();
                }
            });
            MouseAdapter m = new MouseAdapter() {
                public void mousePressed(MouseEvent e) {
                    requestFocusInWindow();
                    pointer(e, 0);
                }

                public void mouseReleased(MouseEvent e) {
                    pointer(e, 1);
                }

                public void mouseDragged(MouseEvent e) {
                    pointer(e, 2);
                }
            };
            addMouseListener(m);
            addMouseMotionListener(m);
        }

        private void pointer(MouseEvent e, int kind) {
            Canvas c = canvas;
            if (c == null || dw == 0 || dh == 0) {
                return;
            }
            int x = (e.getX() - dx) * w / dw;
            int y = (e.getY() - dy) * h / dh;
            if (com.pvtk.desktop.Debug.ON && kind == 0) {
                com.pvtk.desktop.Debug.log("chuot nhan tai (" + x + "," + y + ")");
            }
            try {
                if (kind == 0) {
                    c.pointerPressed(x, y);
                } else if (kind == 1) {
                    c.pointerReleased(x, y);
                } else {
                    c.pointerDragged(x, y);
                }
            } catch (Throwable t) {
                t.printStackTrace();
            }
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            super.paintComponent(g);
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g;
            int pw = getWidth();
            int ph = getHeight();
            double s = Math.min((double) pw / w, (double) ph / h);
            dw = Math.max(1, (int) Math.round(w * s));
            dh = Math.max(1, (int) Math.round(h * s));
            dx = (pw - dw) / 2;
            dy = (ph - dh) / 2;
            // thu nho hoac ti le le -> noi suy muot (nearest lam chu bi vo); ti le nguyen -> giu net pixel
            boolean fractional = Math.abs(s - Math.rint(s)) > 0.01;
            Object hint = s < 0.999 ? RenderingHints.VALUE_INTERPOLATION_BICUBIC
                    : (Config.SMOOTH || fractional) ? RenderingHints.VALUE_INTERPOLATION_BILINEAR
                    : RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR;
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, hint);
            g2.drawImage(front, dx, dy, dw, dh, null);
        }
    }
}
