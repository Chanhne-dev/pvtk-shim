package javax.microedition.lcdui;

import javax.swing.JComponent;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class TextField extends Item {
    public static final int ANY = 0;
    public static final int EMAILADDR = 1;
    public static final int NUMERIC = 2;
    public static final int PHONENUMBER = 3;
    public static final int URL = 4;
    public static final int DECIMAL = 5;
    public static final int PASSWORD = 0x10000;
    public static final int UNEDITABLE = 0x20000;
    public static final int SENSITIVE = 0x40000;
    public static final int NON_PREDICTIVE = 0x80000;
    public static final int INITIAL_CAPS_WORD = 0x100000;
    public static final int INITIAL_CAPS_SENTENCE = 0x200000;
    public static final int CONSTRAINT_MASK = 0xFFFF;

    private volatile String text;
    private int maxSize;
    private int constraints;
    private volatile JTextField field;

    public TextField(String label, String text, int maxSize, int constraints) {
        super(label);
        this.maxSize = maxSize;
        this.constraints = constraints;
        this.text = text == null ? "" : text;
    }

    public String getString() {
        return text;
    }

    public void setString(String s) {
        text = s == null ? "" : s;
        pushToField();
    }

    /** Mo rong cua ban Android: dat chuoi tu thread khac. */
    public void setThreadString(String s) {
        setString(s);
    }

    private void pushToField() {
        final JTextField f = field;
        if (f != null) {
            final String t = text;
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    if (!f.getText().equals(t)) {
                        f.setText(t);
                    }
                }
            });
        }
    }

    public int getChars(char[] data) {
        char[] c = text.toCharArray();
        System.arraycopy(c, 0, data, 0, c.length);
        return c.length;
    }

    public void setChars(char[] data, int offset, int length) {
        setString(new String(data, offset, length));
    }

    public void insert(String src, int position) {
        setString(text.substring(0, position) + src + text.substring(position));
    }

    public void delete(int offset, int length) {
        setString(text.substring(0, offset) + text.substring(offset + length));
    }

    public int getMaxSize() {
        return maxSize;
    }

    public int setMaxSize(int maxSize) {
        this.maxSize = maxSize;
        return maxSize;
    }

    public int size() {
        return text.length();
    }

    public int getCaretPosition() {
        JTextField f = field;
        return f == null ? text.length() : f.getCaretPosition();
    }

    public void setConstraints(int constraints) {
        this.constraints = constraints;
    }

    public int getConstraints() {
        return constraints;
    }

    public void setInitialInputMode(String characterSubset) {
    }

    JComponent create() {
        final JTextField f = (constraints & PASSWORD) != 0 ? new JPasswordField(text, 20) : new JTextField(text, 20);
        f.setEditable((constraints & UNEDITABLE) == 0);
        f.getDocument().addDocumentListener(new DocumentListener() {
            private void changed() {
                String t = f.getText();
                if (maxSize > 0 && t.length() > maxSize) {
                    t = t.substring(0, maxSize);
                }
                if (!t.equals(text)) {
                    text = t;
                    notifyChanged();
                }
            }

            public void insertUpdate(DocumentEvent e) {
                changed();
            }

            public void removeUpdate(DocumentEvent e) {
                changed();
            }

            public void changedUpdate(DocumentEvent e) {
                changed();
            }
        });
        field = f;
        return row(getLabel(), f);
    }
}
