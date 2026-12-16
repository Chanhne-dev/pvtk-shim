package javax.microedition.rms;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

final class RecordEnumerationImpl implements RecordEnumeration {
    private final RecordStore store;
    private final RecordFilter filter;
    private final RecordComparator comparator;
    private boolean keepUpdated;
    private List<Integer> ids = new ArrayList<Integer>();
    private int cursor; // chi so phan tu tiep theo
    private boolean destroyed;

    RecordEnumerationImpl(RecordStore store, RecordFilter filter, RecordComparator comparator, boolean keepUpdated) {
        this.store = store;
        this.filter = filter;
        this.comparator = comparator;
        this.keepUpdated = keepUpdated;
        rebuild();
        store.register(this);
    }

    void onChanged() {
        if (keepUpdated && !destroyed) {
            rebuild();
        }
    }

    public synchronized int numRecords() {
        return ids.size();
    }

    public synchronized byte[] nextRecord() throws RecordStoreException {
        return store.getRecord(nextRecordId());
    }

    public synchronized int nextRecordId() throws InvalidRecordIDException {
        if (cursor >= ids.size()) {
            throw new InvalidRecordIDException("het ban ghi");
        }
        return ids.get(cursor++);
    }

    public synchronized byte[] previousRecord() throws RecordStoreException {
        return store.getRecord(previousRecordId());
    }

    public synchronized int previousRecordId() throws InvalidRecordIDException {
        if (cursor <= 0) {
            throw new InvalidRecordIDException("het ban ghi");
        }
        return ids.get(--cursor);
    }

    public synchronized boolean hasNextElement() {
        return cursor < ids.size();
    }

    public synchronized boolean hasPreviousElement() {
        return cursor > 0;
    }

    public synchronized void reset() {
        cursor = 0;
    }

    public synchronized void rebuild() {
        List<Integer> all = store.snapshotIds();
        final List<Integer> out = new ArrayList<Integer>();
        for (Integer id : all) {
            try {
                byte[] data = store.getRecord(id);
                if (filter == null || filter.matches(data)) {
                    out.add(id);
                }
            } catch (RecordStoreException e) {
                // ban ghi vua bi xoa
            }
        }
        if (comparator != null) {
            Collections.sort(out, new Comparator<Integer>() {
                public int compare(Integer a, Integer b) {
                    try {
                        return comparator.compare(store.getRecord(a), store.getRecord(b));
                    } catch (RecordStoreException e) {
                        return 0;
                    }
                }
            });
        }
        ids = out;
        if (cursor > ids.size()) {
            cursor = ids.size();
        }
    }

    public synchronized void keepUpdated(boolean keep) {
        keepUpdated = keep;
        if (keep) {
            rebuild();
        }
    }

    public synchronized boolean isKeptUpdated() {
        return keepUpdated;
    }

    public synchronized void destroy() {
        destroyed = true;
        store.unregister(this);
    }
}
