package com.lori.common;

import android.app.Activity;
import android.content.Context;
import com.pvtk.desktop.Config;
import com.pvtk.desktop.Debug;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * Thay CMNManager cua PVTK2 (SDK dang nhap/thanh toan/thong bao cua Android).
 * Dang nhap: hien hop thoai giong SDK (Tai khoan / Facebook / Google). Desktop khong goi duoc may chu
 * xac thuc cua SDK, nen moi nut deu yeu cau dan access token (lay tu ban Android) - luu o ~/.pvtk2/login.properties.
 * Co the dat san bang -Dpvtk.token=... (bo qua hop thoai).
 * Game doc ket qua qua getToken() va isLogin() (giong CMNManager goc: token + isLogining).
 */
public class CMNManager {
    private static volatile String token = "";
    private static volatile boolean isLogining = false;
    private static JDialog dialog;

    private static final Color ORANGE = new Color(0xE8, 0x31, 0x00);

    public void FeedbackApp(Activity a) {
        Debug.warn("CMNManager.FeedbackApp: khong ho tro tren desktop");
    }

    public void Login(Context c) {
        String preset = System.getProperty("pvtk.token", "").trim();
        if (preset.length() > 0) {
            onLoginSuccess(preset, false);
            return;
        }
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                showLoginDialog();
            }
        });
    }

    public void Logout(Activity a) {
        Debug.info("CMNManager.Logout: xoa token");
        doClearToken();
    }

    public void Payment(Context c, String a, String b, String d, String e) {
        Debug.warn("CMNManager.Payment: khong ho tro tren desktop");
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                JOptionPane.showMessageDialog(null, "Tính năng chưa khả dụng", "Thanh toán", JOptionPane.INFORMATION_MESSAGE);
            }
        });
    }

    public void PushNotifications() {
        Debug.warn("CMNManager.PushNotifications: khong ho tro tren desktop");
    }

    public void ShowPopupEvent(Context c) {
        Debug.warn("CMNManager.ShowPopupEvent: khong ho tro tren desktop");
    }

    public void SwitchAccount(Context c) {
        doClearToken();
        Login(c);
    }

    public void doClearToken() {
        token = "";
        isLogining = false;
    }

    public String getToken() {
        return token;
    }

    public static boolean isLogin() {
        return isLogining;
    }

    // ---------------------------------------------------------------- noi bo

    private static void onLoginSuccess(String t, boolean save) {
        token = t;
        isLogining = true;
        Debug.info("CMNManager: dang nhap OK (token " + t.length() + " ky tu)");
        if (save) {
            saveProp("token", t);
        }
    }

    private static String savedToken() {
        try (FileInputStream in = new FileInputStream(new File(Config.HOME, "login.properties"))) {
            Properties p = new Properties();
            p.load(in);
            return p.getProperty("token", "");
        } catch (Exception e) {
            return "";
        }
    }

    private static JButton pill(String text, Color bg, Color fg, int w, int h) {
        final Color b = bg;
        JButton btn = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? b.darker() : b);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setForeground(fg);
        btn.setFont(btn.getFont().deriveFont(Font.BOLD, 14f));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setPreferredSize(new Dimension(w, h));
        btn.setMaximumSize(new Dimension(w, h));
        btn.setAlignmentX(0.5f);
        return btn;
    }

    private static void showLoginDialog() {
        if (dialog != null && dialog.isShowing()) {
            dialog.toFront();
            return;
        }
        final JDialog d = new JDialog((java.awt.Frame) null, "Đăng nhập", false);
        com.pvtk.desktop.AppInfo.apply(d);
        dialog = d;
        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(new Color(0xE9, 0xE9, 0xEC));
        root.setBorder(BorderFactory.createEmptyBorder(24, 32, 20, 32));

        JLabel title = new JLabel("Đăng nhập");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        title.setAlignmentX(0.5f);
        root.add(title);
        root.add(Box.createVerticalStrut(16));

        final javax.swing.JTextField user = new javax.swing.JTextField(loadProp("user"));
        final javax.swing.JPasswordField pass = new javax.swing.JPasswordField();
        root.add(field("Tài khoản", user));
        root.add(Box.createVerticalStrut(8));
        root.add(field("Mật khẩu", pass));
        root.add(Box.createVerticalStrut(12));

        final JLabel err = new JLabel(" ");
        err.setForeground(new Color(0xC0, 0x20, 0x10));
        err.setAlignmentX(0.5f);
        err.setHorizontalAlignment(JLabel.CENTER);
        err.setPreferredSize(new Dimension(300, 52));
        err.setMaximumSize(new Dimension(300, 52));
        err.setVerticalAlignment(JLabel.TOP);
        root.add(err);

        final JButton ok = pill("Đăng nhập", ORANGE, Color.WHITE, 300, 40);
        root.add(ok);
        root.add(Box.createVerticalStrut(10));
        JButton tok = new JButton("<html><u>Dán access token</u></html>");
        tok.setBorderPainted(false);
        tok.setContentAreaFilled(false);
        tok.setForeground(new Color(0x44, 0x44, 0x88));
        tok.setFocusPainted(false);
        tok.setAlignmentX(0.5f);
        root.add(tok);

        java.awt.event.ActionListener doLogin = new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                String u = user.getText().trim();
                String pw = new String(pass.getPassword());
                try {
                    String t = CmnAuth.login(u, pw);
                    saveProp("user", u);
                    onLoginSuccess(t, true);
                    d.dispose();
                } catch (CmnAuth.AuthException ex) {
                    Debug.warn("Dang nhap that bai: " + ex.code + " - " + ex.getMessage());
                    err.setText("<html><center>Lỗi " + esc(ex.code) + ": " + esc(ex.getMessage()) + "</center></html>");
                }
            }
        };
        ok.addActionListener(doLogin);
        pass.addActionListener(doLogin);
        tok.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                askToken(d);
            }
        });

        d.setContentPane(root);
        d.getRootPane().setDefaultButton(ok);
        d.setAlwaysOnTop(true);
        d.setResizable(false);
        d.pack();
        d.setLocationRelativeTo(null);
        d.setVisible(true);
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static JPanel field(String label, javax.swing.JComponent c) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = new JLabel(label);
        l.setForeground(Color.DARK_GRAY);
        l.setAlignmentX(0f);
        c.setAlignmentX(0f);
        c.setPreferredSize(new Dimension(300, 30));
        c.setMaximumSize(new Dimension(300, 30));
        p.add(l);
        p.add(c);
        p.setAlignmentX(0.5f);
        p.setPreferredSize(new Dimension(300, 52));
        p.setMaximumSize(new Dimension(300, 52));
        return p;
    }

    private static String loadProp(String k) {
        try (FileInputStream in = new FileInputStream(new File(Config.HOME, "login.properties"))) {
            Properties p = new Properties();
            p.load(in);
            return p.getProperty(k, "");
        } catch (Exception e) {
            return "";
        }
    }

    private static void saveProp(String k, String v) {
        try {
            Config.HOME.mkdirs();
            File f = new File(Config.HOME, "login.properties");
            Properties p = new Properties();
            if (f.exists()) {
                try (FileInputStream in = new FileInputStream(f)) {
                    p.load(in);
                }
            }
            p.setProperty(k, v);
            try (FileOutputStream o = new FileOutputStream(f)) {
                p.store(o, "PVTK2 (khong chia se file nay)");
            }
        } catch (Exception e) {
            Debug.warn("Khong luu duoc login.properties: " + e);
        }
    }

    private static void askToken(JDialog parent) {
        JTextArea ta = new JTextArea(savedToken(), 5, 40);
        ta.setLineWrap(true);
        Object[] msg = {"Dán access token của tài khoản PVTK2 (CMN):", new javax.swing.JScrollPane(ta)};
        int r = JOptionPane.showConfirmDialog(parent, msg, "Đăng nhập bằng token", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) {
            return;
        }
        String t = ta.getText().replaceAll("\\s+", "");
        if (t.length() == 0) {
            JOptionPane.showMessageDialog(parent, "Lỗi E_EMPTY_TOKEN: chưa dán token.", "Đăng nhập", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (t.length() < 32) {
            JOptionPane.showMessageDialog(parent, "Lỗi E_BAD_TOKEN: token quá ngắn (" + t.length() + " ký tự), có thể bạn dán thiếu.", "Đăng nhập", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (t.length() > 1000) {
            JOptionPane.showMessageDialog(parent, "Lỗi E_BAD_TOKEN: token quá dài (" + t.length() + " ký tự). Chỉ dán đúng chuỗi token (thường ~192 ký tự hex), không dán cả luồng dữ liệu.", "Đăng nhập", JOptionPane.ERROR_MESSAGE);
            return;
        }
        onLoginSuccess(t, true);
        parent.dispose();
        JOptionPane.showMessageDialog(null, "Đã nhận token (" + t.length() + " ký tự).\nBấm lại nút \"Đăng nhập\" trong game để vào server.", "Đăng nhập", JOptionPane.INFORMATION_MESSAGE);
    }
}
