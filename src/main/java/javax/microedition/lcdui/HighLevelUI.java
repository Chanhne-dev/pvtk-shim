package javax.microedition.lcdui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Timer;

/** Hien thi Form / Alert bang hop thoai Swing. */
final class HighLevelUI {
    private static JDialog dialog;

    private HighLevelUI() {
    }

    static void hideAll() {
        if (dialog != null) {
            dialog.dispose();
            dialog = null;
        }
    }

    static void show(final Display display, final Displayable d, final JFrame owner) {
        DesktopScreen.runOnEdt(new Runnable() {
            public void run() {
                hideAll();
                if (!owner.isVisible()) {
                    owner.setVisible(true);
                }
                final JDialog dlg = new JDialog(owner, d.getTitle() == null ? "" : d.getTitle(), false);
                dialog = dlg;
                JPanel content = new JPanel(new BorderLayout(4, 4));
                if (d instanceof Form) {
                    content.add(new JScrollPane(buildForm((Form) d)), BorderLayout.CENTER);
                } else if (d instanceof Alert) {
                    content.add(buildAlert((Alert) d), BorderLayout.CENTER);
                }
                List<Command> cmds = d.getCommands();
                if (d instanceof Alert && cmds.isEmpty()) {
                    cmds.add(Alert.DISMISS_COMMAND);
                }
                content.add(buildButtons(display, d, cmds), BorderLayout.SOUTH);
                dlg.setContentPane(content);
                dlg.addWindowListener(new WindowAdapter() {
                    public void windowClosing(WindowEvent e) {
                        onClose(display, d);
                    }
                });
                dlg.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
                dlg.pack();
                dlg.setMinimumSize(new java.awt.Dimension(280, 120));
                dlg.setLocationRelativeTo(owner);
                dlg.setVisible(true);
                if (d instanceof Alert) {
                    int t = ((Alert) d).getTimeout();
                    if (t > 0) {
                        Timer timer = new Timer(t, new ActionListener() {
                            public void actionPerformed(ActionEvent e) {
                                if (display.getCurrent() == d) {
                                    dismissAlert(display, (Alert) d);
                                }
                            }
                        });
                        timer.setRepeats(false);
                        timer.start();
                    }
                }
            }
        });
    }

    private static void onClose(Display display, Displayable d) {
        if (d instanceof Alert) {
            dismissAlert(display, (Alert) d);
            return;
        }
        for (Command c : d.getCommands()) {
            if (c.getCommandType() == Command.BACK || c.getCommandType() == Command.CANCEL
                    || c.getCommandType() == Command.EXIT) {
                d.fireCommand(c);
                return;
            }
        }
    }

    private static void dismissAlert(Display display, Alert a) {
        Displayable next = a.getNext();
        if (next != null) {
            display.setCurrent(next);
        } else {
            hideAll();
        }
    }

    private static JComponent buildForm(Form f) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        for (Item it : f.snapshot()) {
            JComponent c = it.create();
            c.setAlignmentX(0f);
            p.add(c);
        }
        return p;
    }

    private static JComponent buildAlert(Alert a) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        if (a.getImage() != null) {
            p.add(new JLabel(new ImageIcon(a.getImage().getBufferedImage())));
        }
        String s = a.getString() == null ? "" : a.getString();
        p.add(new JLabel("<html>" + s.replace("&", "&amp;").replace("<", "&lt;").replace("\n", "<br>") + "</html>"));
        return p;
    }

    private static JComponent buildButtons(final Display display, final Displayable d, List<Command> cmds) {
        List<Command> sorted = new ArrayList<Command>(cmds);
        Collections.sort(sorted, new Comparator<Command>() {
            public int compare(Command a, Command b) {
                return a.getPriority() - b.getPriority();
            }
        });
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 6));
        for (final Command c : sorted) {
            JButton b = new JButton(c.getLabel());
            b.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    if (d instanceof Alert && c == Alert.DISMISS_COMMAND) {
                        dismissAlert(display, (Alert) d);
                    } else {
                        d.fireCommand(c);
                    }
                }
            });
            p.add(b);
        }
        return p;
    }
}
