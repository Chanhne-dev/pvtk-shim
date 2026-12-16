package javax.microedition.lcdui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.BoxLayout;

public class ChoiceGroup extends Item implements Choice {
    private final int type;
    private final List<String> strings = new ArrayList<String>();
    private final List<Image> images = new ArrayList<Image>();
    private final List<Boolean> selected = new ArrayList<Boolean>();
    private int fitPolicy;

    public ChoiceGroup(String label, int choiceType) {
        super(label);
        if (choiceType != EXCLUSIVE && choiceType != MULTIPLE && choiceType != POPUP) {
            throw new IllegalArgumentException("choiceType " + choiceType);
        }
        type = choiceType;
    }

    public ChoiceGroup(String label, int choiceType, String[] stringElements, Image[] imageElements) {
        this(label, choiceType);
        for (int i = 0; i < stringElements.length; i++) {
            append(stringElements[i], imageElements == null ? null : imageElements[i]);
        }
    }

    public synchronized int size() {
        return strings.size();
    }

    public synchronized String getString(int i) {
        return strings.get(i);
    }

    public synchronized Image getImage(int i) {
        return images.get(i);
    }

    public synchronized int append(String s, Image img) {
        strings.add(s);
        images.add(img);
        selected.add(Boolean.valueOf(type != MULTIPLE && strings.size() == 1));
        return strings.size() - 1;
    }

    public synchronized void insert(int i, String s, Image img) {
        strings.add(i, s);
        images.add(i, img);
        selected.add(i, Boolean.FALSE);
    }

    public synchronized void delete(int i) {
        strings.remove(i);
        images.remove(i);
        selected.remove(i);
    }

    public synchronized void deleteAll() {
        strings.clear();
        images.clear();
        selected.clear();
    }

    public synchronized void set(int i, String s, Image img) {
        strings.set(i, s);
        images.set(i, img);
    }

    public synchronized boolean isSelected(int i) {
        return selected.get(i).booleanValue();
    }

    public synchronized int getSelectedIndex() {
        for (int i = 0; i < selected.size(); i++) {
            if (selected.get(i).booleanValue()) {
                return i;
            }
        }
        return -1;
    }

    public synchronized int getSelectedFlags(boolean[] out) {
        int n = 0;
        for (int i = 0; i < selected.size(); i++) {
            out[i] = selected.get(i).booleanValue();
            if (out[i]) {
                n++;
            }
        }
        return n;
    }

    public synchronized void setSelectedIndex(int i, boolean sel) {
        if (type == MULTIPLE) {
            selected.set(i, Boolean.valueOf(sel));
        } else if (sel) {
            for (int k = 0; k < selected.size(); k++) {
                selected.set(k, Boolean.valueOf(k == i));
            }
        }
    }

    public synchronized void setSelectedFlags(boolean[] flags) {
        for (int i = 0; i < selected.size(); i++) {
            selected.set(i, Boolean.valueOf(flags[i]));
        }
    }

    public void setFitPolicy(int p) {
        fitPolicy = p;
    }

    public int getFitPolicy() {
        return fitPolicy;
    }

    public void setFont(int i, Font f) {
    }

    public Font getFont(int i) {
        return Font.getDefaultFont();
    }

    JComponent create() {
        final JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        if (type == POPUP) {
            final JComboBox<String> box = new JComboBox<String>(strings.toArray(new String[0]));
            box.setSelectedIndex(Math.max(0, getSelectedIndex()));
            box.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    setSelectedIndex(box.getSelectedIndex(), true);
                    notifyChanged();
                }
            });
            return row(getLabel(), box);
        }
        ButtonGroup group = type == EXCLUSIVE ? new ButtonGroup() : null;
        for (int i = 0; i < size(); i++) {
            final int idx = i;
            final javax.swing.AbstractButton b = type == EXCLUSIVE ? new JRadioButton(strings.get(i))
                    : new JCheckBox(strings.get(i));
            b.setSelected(isSelected(i));
            if (group != null) {
                group.add(b);
            }
            b.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    setSelectedIndex(idx, b.isSelected());
                    notifyChanged();
                }
            });
            p.add(b);
        }
        return row(getLabel(), p);
    }
}
