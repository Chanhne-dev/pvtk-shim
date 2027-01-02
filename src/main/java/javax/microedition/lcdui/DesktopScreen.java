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
public final class DesktopScreen {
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
    /** He so ve o do phan giai that (xem Config.RENDER). */
    private final int rs = Config.RENDER;
    private final BufferedImage buf = new BufferedImage(w * rs, h * rs, BufferedImage.TYPE_INT_RGB);
    private volatile BufferedImage front = new BufferedImage(w * rs, h * rs, BufferedImage.TYPE_INT_RGB);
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

    /** Cho API: bam tai toa do logic. */
    public static void apiPointer(int x, int y, boolean press) {
        Canvas c = instance == null ? null : instance.canvas;
        if (c != null) {
            if (press) {
                c.pointerPressed(x, y);
            } else {
                c.pointerReleased(x, y);
            }
        }
    }

    /** Cho API: nhan/nha ma phim J2ME. */
    public static void apiKey(int code, boolean press) {
        Canvas c = instance == null ? null : instance.canvas;
        if (c != null) {
            if (press) {
                c.keyPressed(code);
            } else {
                c.keyReleased(code);
            }
        }
    }

    /** Cho API: ban sao anh dang hien tren cua so; null neu chua co cua so. */
    public static BufferedImage apiSnapshot() {
        DesktopScreen d = instance;
        if (d == null || d.front == null) {
            return null;
        }
        BufferedImage copy = new BufferedImage(d.w, d.h, BufferedImage.TYPE_INT_RGB); // kich thuoc logic, khop voi tap
        java.awt.Graphics2D g = copy.createGraphics();
        g.drawImage(d.front, 0, 0, d.w, d.h, null);
        g.dispose();
        return copy;
    }

    BufferedImage buffer() {
        return buf;
    }

    private void build() {
        frame = new JFrame(com.pvtk.desktop.AppInfo.NAME);
        BufferedImage icon = com.pvtk.desktop.AppInfo.icon();
        if (icon != null) {
            frame.setIconImage(icon);
        }
        panel = new ScreenPanel();
        frame.setContentPane(panel);
        frame.setJMenuBar(buildMenuBar());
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

    private static final java.awt.Font MENU_FONT = new java.awt.Font("Dialog", java.awt.Font.PLAIN, 11);

    private static <T extends javax.swing.JComponent> T small(T c) {
        c.setFont(MENU_FONT);
        return c;
    }

    /** Lam moi giao dien sau khi doi font/co chu: tinh lai Font cua game va ve lai ngay. */
    private void refreshAfterFontChange() {
        Canvas c = canvas;
        if (c != null) {
            c.markDirty();
            requestPaint(c);
        }
        panel.repaint();
        panel.requestFocusInWindow();
    }

    /** Thanh menu: Option (IP, Advanced, Info) va View (co chu, font). */
    private javax.swing.JMenuBar buildMenuBar() {
        javax.swing.JMenu option = small(new javax.swing.JMenu("Option"));
        final javax.swing.JMenu ipMenu = small(new javax.swing.JMenu("IP"));
        ipMenu.addMenuListener(new javax.swing.event.MenuListener() {
            public void menuSelected(javax.swing.event.MenuEvent e) {
                fillIpMenu(ipMenu);
            }

            public void menuDeselected(javax.swing.event.MenuEvent e) {
            }

            public void menuCanceled(javax.swing.event.MenuEvent e) {
            }
        });
        fillIpMenu(ipMenu);

        javax.swing.JMenu advanced = small(new javax.swing.JMenu("Advanced"));
        advanced.add(menuItem("Ghi cây giao diện (F11)", new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                com.pvtk.desktop.UiProbe.dump("menu");
            }
        }));
        advanced.add(menuItem("Ghi trạng thái luồng (F12)", new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                com.pvtk.desktop.Debug.dumpThreads();
            }
        }));
        advanced.add(menuItem("Mở thư mục dữ liệu", new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                try {
                    Config.HOME.mkdirs();
                    java.awt.Desktop.getDesktop().open(Config.HOME);
                } catch (Exception ex) {
                    javax.swing.JOptionPane.showMessageDialog(frame, "Thư mục dữ liệu: " + Config.HOME);
                }
            }
        }));

        option.add(ipMenu);
        option.add(advanced);
        option.add(waitMenu());
        option.add(menuItem("Info...", new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                com.pvtk.desktop.InfoDialog.show(frame);
                panel.requestFocusInWindow();
            }
        }));

        javax.swing.JMenu view = small(new javax.swing.JMenu("View"));
        view.add(menuItem("Tăng cỡ chữ", new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                com.pvtk.desktop.FontSettings.step(1);
                refreshAfterFontChange();
            }
        }));
        view.add(menuItem("Giảm cỡ chữ", new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                com.pvtk.desktop.FontSettings.step(-1);
                refreshAfterFontChange();
            }
        }));
        view.add(menuItem("Cỡ chữ mặc định", new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                com.pvtk.desktop.FontSettings.resetSize();
                refreshAfterFontChange();
            }
        }));
        view.add(menuItem("Font chữ...", new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                showFontDialog();
                refreshAfterFontChange();
            }
        }));

        javax.swing.JMenuBar bar = new javax.swing.JMenuBar();
        bar.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        bar.add(option);
        bar.add(view);
        return bar;
    }

    /** Option -> Thoi gian cho server: so giay truoc khi bo hop "Hay doi..." va bao loi. */
    private javax.swing.JMenu waitMenu() {
        final javax.swing.JMenu menu = small(new javax.swing.JMenu("Thời gian chờ server"));
        menu.addMenuListener(new javax.swing.event.MenuListener() {
            public void menuSelected(javax.swing.event.MenuEvent e) {
                fillWaitMenu(menu);
            }

            public void menuDeselected(javax.swing.event.MenuEvent e) {
            }

            public void menuCanceled(javax.swing.event.MenuEvent e) {
            }
        });
        fillWaitMenu(menu);
        return menu;
    }

    private void fillWaitMenu(javax.swing.JMenu menu) {
        menu.removeAll();
        int now = com.pvtk.desktop.ServerWait.seconds();
        boolean listed = false;
        for (final int s : new int[] {3, 5, 10, 15, 20, 30, 60, 0}) {
            listed |= s == now;
            menu.add(waitItem(s == 0 ? "Như game gốc (90–180 giây)" : s + " giây", s, s == now));
        }
        if (!listed) {
            menu.add(waitItem(now + " giây", now, true));
        }
        menu.addSeparator();
        menu.add(menuItem("Nhập số giây...", new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                showWaitDialog();
                panel.requestFocusInWindow();
            }
        }));
    }

    private javax.swing.JMenuItem waitItem(String text, final int seconds, boolean selected) {
        javax.swing.JRadioButtonMenuItem item = small(new javax.swing.JRadioButtonMenuItem(text, selected));
        item.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                com.pvtk.desktop.ServerWait.setSeconds(seconds);
            }
        });
        return item;
    }

    private void showWaitDialog() {
        int now = com.pvtk.desktop.ServerWait.seconds();
        int min = com.pvtk.desktop.ServerWait.MIN;
        int max = com.pvtk.desktop.ServerWait.MAX;
        String text = javax.swing.JOptionPane.showInputDialog(frame, "Số giây chờ server (" + min + "–" + max + "):",
                String.valueOf(now == 0 ? com.pvtk.desktop.ServerWait.DEFAULT : now));
        if (text == null) {
            return;
        }
        try {
            // ngoai khoang thi keo ve gan nhat; khong phai so thi giu nguyen
            com.pvtk.desktop.ServerWait.setSeconds(Math.max(min, Integer.parseInt(text.trim())));
        } catch (NumberFormatException e) {
            com.pvtk.desktop.Debug.warn("So giay khong hop le: " + text);
        }
    }

    private javax.swing.JMenuItem menuItem(String text, java.awt.event.ActionListener l) {
        javax.swing.JMenuItem item = small(new javax.swing.JMenuItem(text));
        item.addActionListener(l);
        return item;
    }

    /** Hop thoai chon font: font he thong hoac file .ttf/.otf; ap dung ngay, co xem truoc. */
    private void showFontDialog() {
        final javax.swing.JDialog d = new javax.swing.JDialog(frame, "Font chữ", true);
        String[] fams = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        final javax.swing.JComboBox<String> combo = new javax.swing.JComboBox<String>(fams);
        final javax.swing.JLabel current = new javax.swing.JLabel();
        final javax.swing.JLabel preview = new javax.swing.JLabel("Quảng Trường Thần Kiếm - Đăng nhập 0123");
        preview.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        final Runnable refresh = new Runnable() {
            public void run() {
                String f = com.pvtk.desktop.FontSettings.chosenFile();
                String fam = com.pvtk.desktop.FontSettings.family();
                current.setText(f.length() > 0 ? "File: " + new java.io.File(f).getName() : "Font: " + fam);
                java.awt.Font pf = new java.awt.Font(fam, java.awt.Font.PLAIN, 18);
                if (f.length() > 0) {
                    try {
                        pf = java.awt.Font.createFont(java.awt.Font.TRUETYPE_FONT, new java.io.File(f)).deriveFont(18f);
                    } catch (Exception ex) {
                        // giu font mac dinh cho xem truoc
                    }
                }
                preview.setFont(pf);
            }
        };
        String cur = com.pvtk.desktop.FontSettings.family();
        combo.setSelectedItem(cur);
        combo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                Object it = combo.getSelectedItem();
                if (it != null) {
                    com.pvtk.desktop.FontSettings.setFamily(it.toString());
                    refresh.run();
                }
            }
        });
        javax.swing.JButton file = new javax.swing.JButton("Chọn file .ttf/.otf...");
        file.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                javax.swing.JFileChooser fc = new javax.swing.JFileChooser(new java.io.File(System.getProperty("user.dir")));
                fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Font (*.ttf, *.otf)", "ttf", "otf"));
                if (fc.showOpenDialog(d) == javax.swing.JFileChooser.APPROVE_OPTION) {
                    com.pvtk.desktop.FontSettings.setFile(fc.getSelectedFile().getAbsolutePath());
                    refresh.run();
                }
            }
        });
        javax.swing.JButton def = new javax.swing.JButton("Mặc định");
        def.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                com.pvtk.desktop.FontSettings.reset();
                combo.setSelectedItem(com.pvtk.desktop.FontSettings.family());
                refresh.run();
            }
        });
        javax.swing.JButton close = new javax.swing.JButton("Đóng");
        close.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                d.dispose();
            }
        });
        javax.swing.JPanel top = new javax.swing.JPanel(new java.awt.GridLayout(0, 1, 0, 4));
        top.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 0, 8));
        top.add(new javax.swing.JLabel("Font hệ thống:"));
        top.add(combo);
        top.add(current);
        javax.swing.JPanel btn = new javax.swing.JPanel();
        btn.add(file);
        btn.add(def);
        btn.add(close);
        d.getContentPane().add(top, java.awt.BorderLayout.NORTH);
        d.getContentPane().add(preview, java.awt.BorderLayout.CENTER);
        d.getContentPane().add(btn, java.awt.BorderLayout.SOUTH);
        refresh.run();
        d.pack();
        d.setSize(Math.max(d.getWidth(), 440), d.getHeight());
        d.setLocationRelativeTo(frame);
        d.setVisible(true);
    }

    private void fillIpMenu(javax.swing.JMenu ipMenu) {
        ipMenu.removeAll();
        javax.swing.ButtonGroup group = new javax.swing.ButtonGroup();
        String sel = com.pvtk.desktop.ServerConfig.selectedText();
        addIpItem(ipMenu, group, "Server chính (" + com.pvtk.desktop.ServerConfig.MAIN_HOST + ")", null, sel.length() == 0);
        for (String ip : com.pvtk.desktop.ServerConfig.list()) {
            addIpItem(ipMenu, group, ip, ip, ip.equals(sel));
        }
        ipMenu.addSeparator();
        ipMenu.add(menuItem("Edit IP...", new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                showEditIpDialog();
                panel.requestFocusInWindow();
            }
        }));
    }

    private void addIpItem(javax.swing.JMenu menu, javax.swing.ButtonGroup group, String label, final String value,
            boolean selected) {
        javax.swing.JRadioButtonMenuItem item = small(new javax.swing.JRadioButtonMenuItem(label, selected));
        group.add(item);
        item.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                String err = com.pvtk.desktop.ServerConfig.select(value);
                if (err != null) {
                    javax.swing.JOptionPane.showMessageDialog(frame, err, "IP server", javax.swing.JOptionPane.ERROR_MESSAGE);
                }
                panel.requestFocusInWindow();
            }
        });
        menu.add(item);
    }

    /** Hop thoai them / xoa IP tuy chinh (server chinh co dinh, khong xoa duoc). */
    private void showEditIpDialog() {
        final javax.swing.JDialog d = new javax.swing.JDialog(frame, "Edit IP", true);
        final javax.swing.DefaultListModel<String> model = new javax.swing.DefaultListModel<String>();
        for (String ip : com.pvtk.desktop.ServerConfig.list()) {
            model.addElement(ip);
        }
        final javax.swing.JList<String> list = new javax.swing.JList<String>(model);
        list.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        javax.swing.JScrollPane sp = new javax.swing.JScrollPane(list);
        sp.setPreferredSize(new Dimension(260, 140));
        javax.swing.JLabel head = new javax.swing.JLabel("Server chính: " + com.pvtk.desktop.ServerConfig.MAIN_HOST + " (cố định)");
        head.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 8, 4, 8));
        javax.swing.JButton add = new javax.swing.JButton("Thêm...");
        javax.swing.JButton del = new javax.swing.JButton("Xoá");
        javax.swing.JButton close = new javax.swing.JButton("Đóng");
        add.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                String t = javax.swing.JOptionPane.showInputDialog(d, "Nhập IP hoặc IP:cổng", "Thêm IP", javax.swing.JOptionPane.PLAIN_MESSAGE);
                if (t == null) {
                    return;
                }
                String err = com.pvtk.desktop.ServerConfig.add(t);
                if (err != null) {
                    javax.swing.JOptionPane.showMessageDialog(d, err, "Thêm IP", javax.swing.JOptionPane.ERROR_MESSAGE);
                    return;
                }
                model.clear();
                for (String ip : com.pvtk.desktop.ServerConfig.list()) {
                    model.addElement(ip);
                }
            }
        });
        del.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                String v = list.getSelectedValue();
                if (v != null) {
                    com.pvtk.desktop.ServerConfig.remove(v);
                    model.removeElement(v);
                }
            }
        });
        close.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                d.dispose();
            }
        });
        javax.swing.JPanel btn = new javax.swing.JPanel();
        btn.add(add);
        btn.add(del);
        btn.add(close);
        d.getContentPane().add(head, java.awt.BorderLayout.NORTH);
        d.getContentPane().add(sp, java.awt.BorderLayout.CENTER);
        d.getContentPane().add(btn, java.awt.BorderLayout.SOUTH);
        d.pack();
        d.setLocationRelativeTo(frame);
        d.setVisible(true);
    }

    Graphics newGraphics() {
        return new Graphics(buf.createGraphics(), w, h, rs, buf);
    }

    /** Goi trong paintLock: chup back buffer thanh khung hinh de EDT ve ma khong can khoa. */
    void present() {
        BufferedImage copy = new BufferedImage(w * rs, h * rs, BufferedImage.TYPE_INT_RGB);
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
            // t = ti le tu back buffer (w*rs) ra cua so: 1:1 -> giu net; thu nho -> bicubic; phong to le -> bilinear
            double t = s / rs;
            boolean fractional = Math.abs(t - Math.rint(t)) > 0.01;
            Object hint = t < 0.999 ? RenderingHints.VALUE_INTERPOLATION_BICUBIC
                    : (Config.SMOOTH || fractional) ? RenderingHints.VALUE_INTERPOLATION_BILINEAR
                    : RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR;
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, hint);
            g2.drawImage(front, dx, dy, dw, dh, null);
        }
    }
}
