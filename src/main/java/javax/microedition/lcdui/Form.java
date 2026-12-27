package javax.microedition.lcdui;

import java.util.ArrayList;
import java.util.List;

public class Form extends Screen {
    private final List<Item> items = new ArrayList<Item>();
    private ItemStateListener itemListener;

    public Form(String title) {
        setTitle(title);
    }

    public Form(String title, Item[] itemArray) {
        this(title);
        if (itemArray != null) {
            for (Item i : itemArray) {
                append(i);
            }
        }
    }

    public synchronized int append(Item item) {
        if (item.owner != null) {
            throw new IllegalStateException("item da thuoc Form khac");
        }
        item.owner = this;
        items.add(item);
        return items.size() - 1;
    }

    /** Noi dung chu cac muc (dung de ghi log). */
    synchronized String describe() {
        StringBuilder sb = new StringBuilder();
        for (Item i : items) {
            if (i instanceof StringItem) {
                sb.append(((StringItem) i).getText()).append(' ');
            }
        }
        return sb.toString().trim();
    }

    public int append(String str) {
        return append(new StringItem(null, str));
    }

    public int append(Image img) {
        return append(new ImageItem(null, img, Item.LAYOUT_DEFAULT, null));
    }

    public synchronized void insert(int itemNum, Item item) {
        item.owner = this;
        items.add(itemNum, item);
    }

    public synchronized void delete(int itemNum) {
        items.remove(itemNum).owner = null;
    }

    public synchronized void deleteAll() {
        for (Item i : items) {
            i.owner = null;
        }
        items.clear();
    }

    public synchronized void set(int itemNum, Item item) {
        item.owner = this;
        items.set(itemNum, item).owner = null;
    }

    public synchronized Item get(int itemNum) {
        return items.get(itemNum);
    }

    public synchronized int size() {
        return items.size();
    }

    public void setItemStateListener(ItemStateListener iListener) {
        itemListener = iListener;
    }

    ItemStateListener getItemStateListener() {
        return itemListener;
    }

    synchronized List<Item> snapshot() {
        return new ArrayList<Item>(items);
    }
}
