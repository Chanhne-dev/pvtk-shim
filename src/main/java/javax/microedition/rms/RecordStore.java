package javax.microedition.rms;

import com.pvtk.desktop.Config;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** RMS luu ben vung trong userdata/rms/<ten>.rms */
public class RecordStore {
    public static final int AUTHMODE_PRIVATE = 0;
    public static final int AUTHMODE_ANY = 1;

    private static final Map<String, RecordStore> OPEN = new HashMap<String, RecordStore>();

    private final String name;
    private final File file;
    private final TreeMap<Integer, byte[]> recs = new TreeMap<Integer, byte[]>();
    private final List<RecordEnumerationImpl> enums = new ArrayList<RecordEnumerationImpl>();
    private int nextId = 1;
    private int version;
    private long modified;
    private int opens;
    private boolean closed;

    private RecordStore(String name, File file) {
        this.name = name;
        this.file = file;
    }

    private static File fileFor(String name) {
        StringBuilder sb = new StringBuilder();
        for (char c : name.toCharArray()) {
            sb.append(Character.isLetterOrDigit(c) || c == '-' || c == '_' || c == '.' ? c : '_');
        }
        return new File(Config.RMS_DIR, sb.toString() + ".rms");
    }

    private static void checkName(String n) {
        if (n == null || n.length() == 0 || n.length() > 32) {
            throw new IllegalArgumentException("ten record store khong hop le: " + n);
        }
    }

    public static synchronized RecordStore openRecordStore(String recordStoreName, boolean createIfNecessary)
            throws RecordStoreException, RecordStoreFullException, RecordStoreNotFoundException {
        checkName(recordStoreName);
        RecordStore rs = OPEN.get(recordStoreName);
        if (rs != null) {
            rs.opens++;
            return rs;
        }
        File f = fileFor(recordStoreName);
        rs = new RecordStore(recordStoreName, f);
        if (f.exists()) {
            rs.load();
        } else if (createIfNecessary) {
            Config.RMS_DIR.mkdirs();
            rs.modified = System.currentTimeMillis();
            rs.save();
        } else {
            throw new RecordStoreNotFoundException(recordStoreName);
        }
        rs.opens = 1;
        OPEN.put(recordStoreName, rs);
        return rs;
    }

    public static RecordStore openRecordStore(String name, boolean create, int authmode, boolean writable)
            throws RecordStoreException {
        return openRecordStore(name, create);
    }

    public static synchronized void deleteRecordStore(String recordStoreName)
            throws RecordStoreException, RecordStoreNotFoundException {
        checkName(recordStoreName);
        if (OPEN.containsKey(recordStoreName)) {
            throw new RecordStoreException("record store dang mo: " + recordStoreName);
        }
        File f = fileFor(recordStoreName);
        if (!f.exists()) {
            throw new RecordStoreNotFoundException(recordStoreName);
        }
        if (!f.delete()) {
            throw new RecordStoreException("khong xoa duoc " + recordStoreName);
        }
    }

    public static synchronized String[] listRecordStores() {
        File[] files = Config.RMS_DIR.listFiles();
        if (files == null) {
            return null;
        }
        List<String> names = new ArrayList<String>();
        for (File f : files) {
            String n = f.getName();
            if (n.endsWith(".rms")) {
                names.add(n.substring(0, n.length() - 4));
            }
        }
        return names.isEmpty() ? null : names.toArray(new String[0]);
    }

    private void load() throws RecordStoreException {
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(file)))) {
            version = in.readInt();
            nextId = in.readInt();
            modified = in.readLong();
            int n = in.readInt();
            for (int i = 0; i < n; i++) {
                int id = in.readInt();
                byte[] data = new byte[in.readInt()];
                in.readFully(data);
                recs.put(id, data);
            }
        } catch (IOException e) {
            throw new RecordStoreException("loi doc " + file + ": " + e);
        }
    }

    private void save() throws RecordStoreException {
        File tmp = new File(file.getPath() + ".tmp");
        try {
            try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(tmp)))) {
                out.writeInt(version);
                out.writeInt(nextId);
                out.writeLong(modified);
                out.writeInt(recs.size());
                for (Map.Entry<Integer, byte[]> e : recs.entrySet()) {
                    out.writeInt(e.getKey());
                    out.writeInt(e.getValue().length);
                    out.write(e.getValue());
                }
            }
            Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RecordStoreException("loi ghi " + file + ": " + e);
        }
    }

    private void touch() throws RecordStoreException {
        version++;
        modified = System.currentTimeMillis();
        save();
        for (RecordEnumerationImpl en : new ArrayList<RecordEnumerationImpl>(enums)) {
            en.onChanged();
        }
    }

    private void checkOpen() throws RecordStoreNotOpenException {
        if (closed) {
            throw new RecordStoreNotOpenException(name);
        }
    }

    public synchronized void closeRecordStore() throws RecordStoreNotOpenException, RecordStoreException {
        checkOpen();
        synchronized (RecordStore.class) {
            if (--opens <= 0) {
                closed = true;
                OPEN.remove(name);
            }
        }
    }

    public String getName() throws RecordStoreNotOpenException {
        checkOpen();
        return name;
    }

    public synchronized int getVersion() throws RecordStoreNotOpenException {
        checkOpen();
        return version;
    }

    public synchronized int getNumRecords() throws RecordStoreNotOpenException {
        checkOpen();
        return recs.size();
    }

    public synchronized int getSize() throws RecordStoreNotOpenException {
        checkOpen();
        int total = 0;
        for (byte[] b : recs.values()) {
            total += b.length;
        }
        return total;
    }

    public int getSizeAvailable() throws RecordStoreNotOpenException {
        checkOpen();
        return 16 * 1024 * 1024;
    }

    public synchronized long getLastModified() throws RecordStoreNotOpenException {
        checkOpen();
        return modified;
    }

    public synchronized int getNextRecordID() throws RecordStoreNotOpenException, RecordStoreException {
        checkOpen();
        return nextId;
    }

    public synchronized int addRecord(byte[] data, int offset, int numBytes)
            throws RecordStoreNotOpenException, RecordStoreException, RecordStoreFullException {
        checkOpen();
        byte[] copy = new byte[numBytes];
        if (numBytes > 0) {
            System.arraycopy(data, offset, copy, 0, numBytes);
        }
        int id = nextId++;
        recs.put(id, copy);
        touch();
        return id;
    }

    public synchronized void deleteRecord(int recordId)
            throws RecordStoreNotOpenException, InvalidRecordIDException, RecordStoreException {
        checkOpen();
        if (recs.remove(recordId) == null) {
            throw new InvalidRecordIDException("id " + recordId);
        }
        touch();
    }

    public synchronized int getRecordSize(int recordId)
            throws RecordStoreNotOpenException, InvalidRecordIDException, RecordStoreException {
        checkOpen();
        byte[] b = recs.get(recordId);
        if (b == null) {
            throw new InvalidRecordIDException("id " + recordId);
        }
        return b.length;
    }

    public synchronized int getRecord(int recordId, byte[] buffer, int offset)
            throws RecordStoreNotOpenException, InvalidRecordIDException, RecordStoreException {
        checkOpen();
        byte[] b = recs.get(recordId);
        if (b == null) {
            throw new InvalidRecordIDException("id " + recordId);
        }
        System.arraycopy(b, 0, buffer, offset, b.length);
        return b.length;
    }

    public synchronized byte[] getRecord(int recordId)
            throws RecordStoreNotOpenException, InvalidRecordIDException, RecordStoreException {
        checkOpen();
        byte[] b = recs.get(recordId);
        if (b == null) {
            throw new InvalidRecordIDException("id " + recordId);
        }
        return b.clone();
    }

    public synchronized void setRecord(int recordId, byte[] newData, int offset, int numBytes)
            throws RecordStoreNotOpenException, InvalidRecordIDException, RecordStoreException, RecordStoreFullException {
        checkOpen();
        if (!recs.containsKey(recordId)) {
            throw new InvalidRecordIDException("id " + recordId);
        }
        byte[] copy = new byte[numBytes];
        if (numBytes > 0) {
            System.arraycopy(newData, offset, copy, 0, numBytes);
        }
        recs.put(recordId, copy);
        touch();
    }

    public synchronized RecordEnumeration enumerateRecords(RecordFilter filter, RecordComparator comparator,
            boolean keepUpdated) throws RecordStoreNotOpenException {
        checkOpen();
        return new RecordEnumerationImpl(this, filter, comparator, keepUpdated);
    }

    synchronized List<Integer> snapshotIds() {
        return new ArrayList<Integer>(recs.keySet());
    }

    synchronized void register(RecordEnumerationImpl e) {
        enums.add(e);
    }

    synchronized void unregister(RecordEnumerationImpl e) {
        enums.remove(e);
    }
}
