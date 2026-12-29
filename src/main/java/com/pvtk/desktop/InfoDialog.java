package com.pvtk.desktop;

import java.awt.Desktop;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URI;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Hop thoai thong tin: phien ban, link GitHub, kiem tra cap nhat. */
public final class InfoDialog {
    private InfoDialog() {
    }

    public static void show(JFrame owner) {
        final JDialog d = new JDialog(owner, "Thông tin", true);
        final JLabel status = new JLabel(" ");
        final JButton github = new JButton("Mở GitHub");
        final JButton check = new JButton("Kiểm tra cập nhật");
        github.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                browse(d, AppInfo.REPO_URL);
            }
        });
        check.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                check(d, check, status);
            }
        });
        JPanel buttons = new JPanel();
        buttons.add(github);
        buttons.add(check);
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 4));
        p.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        p.add(new JLabel(AppInfo.NAME));
        p.add(new JLabel("Phiên bản: " + AppInfo.version()));
        p.add(new JLabel(AppInfo.REPO_URL));
        p.add(status);
        p.add(buttons);
        d.getContentPane().add(p);
        d.pack();
        d.setLocationRelativeTo(owner);
        d.setVisible(true);
    }

    /** Hoi GitHub tren luong rieng de khong treo giao dien. */
    private static void check(final JDialog d, final JButton button, final JLabel status) {
        button.setEnabled(false);
        status.setText("Đang kiểm tra...");
        Thread t = new Thread("pvtk-update") {
            public void run() {
                String latest = null;
                String error = null;
                try {
                    latest = UpdateChecker.latest();
                } catch (Exception e) {
                    error = e.getMessage() == null ? e.toString() : e.getMessage();
                    Debug.warn("Kiem tra cap nhat loi: " + e);
                }
                final String v = latest;
                final String err = error;
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        button.setEnabled(true);
                        report(d, status, v, err);
                    }
                });
            }
        };
        t.setDaemon(true);
        t.start();
    }

    private static void report(JDialog d, JLabel status, String latest, String error) {
        String current = AppInfo.version();
        if (error != null) {
            status.setText("Không kiểm tra được: " + error);
        } else if (latest == null) {
            status.setText("Chưa có bản phát hành nào cho PVTK 1.");
        } else if (current.matches("\\d+(\\.\\d+){0,2}") && UpdateChecker.compare(latest, current) <= 0) {
            status.setText("Bạn đang dùng bản mới nhất.");
        } else {
            status.setText("Có bản " + latest);
            if (JOptionPane.showConfirmDialog(d, "Có bản " + latest + " (đang dùng " + current + "). Mở trang tải?",
                    "Cập nhật", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                browse(d, AppInfo.REPO_URL + "/releases/tag/" + UpdateChecker.TAG_PREFIX + latest);
            }
        }
        d.pack();
    }

    private static void browse(JDialog d, String url) {
        try {
            Desktop.getDesktop().browse(new URI(url));
        } catch (Exception e) {
            JOptionPane.showInputDialog(d, "Không mở được trình duyệt, hãy chép link:", url);
        }
    }
}
