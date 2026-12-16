package javax.microedition.io.file;

import com.pvtk.desktop.Config;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.Vector;
import java.util.regex.Pattern;

public class FileConnectionImpl implements FileConnection {
    private String path; // dang /root1/dir/file hoac /root1/dir/
    private File file;
    private boolean open = true;

    public FileConnectionImpl(String url, int mode) throws IOException {
        FileSystemRegistry.ensureDefaults();
        String p = url.substring("file://".length());
        // bo ten host neu co (file://localhost/...)
        if (!p.startsWith("/")) {
            int slash = p.indexOf('/');
            p = slash < 0 ? "/" : p.substring(slash);
        }
        setPath(p);
    }

    private void setPath(String p) throws IOException {
        if (p.contains("..")) {
            throw new IOException("duong dan khong hop le: " + p);
        }
        File base = Config.FS_DIR.getCanonicalFile();
        File f = new File(base, p).getCanonicalFile();
        if (!f.getPath().startsWith(base.getPath())) {
            throw new IOException("ra ngoai sandbox: " + p);
        }
        this.path = p;
        this.file = f;
    }

    private void checkOpen() throws IOException {
        if (!open) {
            throw new IOException("connection closed");
        }
    }

    public boolean isOpen() {
        return open;
    }

    public void close() throws IOException {
        open = false;
    }

    public InputStream openInputStream() throws IOException {
        checkOpen();
        if (!file.exists() || file.isDirectory()) {
            throw new IOException("khong the doc: " + path);
        }
        return new FileInputStream(file);
    }

    public DataInputStream openDataInputStream() throws IOException {
        return new DataInputStream(openInputStream());
    }

    public OutputStream openOutputStream() throws IOException {
        checkOpen();
        if (!file.exists()) {
            throw new IOException("file chua duoc create(): " + path);
        }
        return new FileOutputStream(file, false);
    }

    public DataOutputStream openDataOutputStream() throws IOException {
        return new DataOutputStream(openOutputStream());
    }

    public OutputStream openOutputStream(long byteOffset) throws IOException {
        checkOpen();
        if (!file.exists()) {
            throw new IOException("file chua duoc create(): " + path);
        }
        final RandomAccessFile raf = new RandomAccessFile(file, "rw");
        raf.seek(byteOffset);
        return new OutputStream() {
            public void write(int b) throws IOException {
                raf.write(b);
            }

            public void write(byte[] b, int off, int len) throws IOException {
                raf.write(b, off, len);
            }

            public void close() throws IOException {
                raf.close();
            }
        };
    }

    public long totalSize() {
        return file.getTotalSpace();
    }

    public long availableSize() {
        return file.getUsableSpace();
    }

    public long usedSize() {
        return Math.max(0, file.getTotalSpace() - file.getFreeSpace());
    }

    public long directorySize(boolean includeSubDirs) throws IOException {
        return dirSize(file, includeSubDirs);
    }

    private static long dirSize(File d, boolean sub) {
        long total = 0;
        File[] kids = d.listFiles();
        if (kids != null) {
            for (File k : kids) {
                if (k.isDirectory()) {
                    if (sub) {
                        total += dirSize(k, true);
                    }
                } else {
                    total += k.length();
                }
            }
        }
        return total;
    }

    public long fileSize() throws IOException {
        return file.length();
    }

    public boolean canRead() {
        return file.canRead();
    }

    public boolean canWrite() {
        return file.canWrite();
    }

    public boolean isHidden() {
        return file.isHidden();
    }

    public void setReadable(boolean readable) throws IOException {
        file.setReadable(readable);
    }

    public void setWritable(boolean writable) throws IOException {
        file.setWritable(writable);
    }

    public void setHidden(boolean hidden) throws IOException {
        // khong ho tro tren moi he dieu hanh
    }

    public Enumeration list() throws IOException {
        return list("*", true);
    }

    public Enumeration list(String filter, boolean includeHidden) throws IOException {
        checkOpen();
        if (!file.isDirectory()) {
            throw new IOException("khong phai thu muc: " + path);
        }
        Pattern pat = Pattern.compile(globToRegex(filter == null ? "*" : filter), Pattern.CASE_INSENSITIVE);
        File[] kids = file.listFiles();
        Vector out = new Vector();
        if (kids != null) {
            Arrays.sort(kids);
            for (File k : kids) {
                if (!includeHidden && k.isHidden()) {
                    continue;
                }
                if (pat.matcher(k.getName()).matches()) {
                    out.addElement(k.isDirectory() ? k.getName() + "/" : k.getName());
                }
            }
        }
        return out.elements();
    }

    private static String globToRegex(String g) {
        StringBuilder sb = new StringBuilder();
        for (char c : g.toCharArray()) {
            if (c == '*') {
                sb.append(".*");
            } else if (c == '?') {
                sb.append('.');
            } else {
                sb.append(Pattern.quote(String.valueOf(c)));
            }
        }
        return sb.toString();
    }

    public void create() throws IOException {
        checkOpen();
        File parent = file.getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }
        if (!file.createNewFile() && !file.exists()) {
            throw new IOException("khong tao duoc: " + path);
        }
    }

    public boolean exists() {
        return file.exists();
    }

    public boolean isDirectory() {
        return file.isDirectory();
    }

    public void delete() throws IOException {
        checkOpen();
        if (!file.delete()) {
            throw new IOException("khong xoa duoc: " + path);
        }
    }

    public void rename(String newName) throws IOException {
        checkOpen();
        File target = new File(file.getParentFile(), newName);
        if (!file.renameTo(target)) {
            throw new IOException("khong doi ten duoc: " + path);
        }
        int cut = path.endsWith("/") ? path.lastIndexOf('/', path.length() - 2) : path.lastIndexOf('/');
        setPath(path.substring(0, cut + 1) + newName + (target.isDirectory() ? "/" : ""));
    }

    public void truncate(long byteOffset) throws IOException {
        checkOpen();
        try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
            raf.setLength(byteOffset);
        }
    }

    public void setFileConnection(String fileName) throws IOException {
        checkOpen();
        if ("..".equals(fileName)) {
            String p = path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
            int i = p.lastIndexOf('/');
            setPath(i <= 0 ? "/" : p.substring(0, i + 1));
            return;
        }
        String base = path.endsWith("/") ? path : path + "/";
        setPath(base + fileName);
    }

    public String getName() {
        if (path.equals("/")) {
            return "";
        }
        String p = path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
        String n = p.substring(p.lastIndexOf('/') + 1);
        return file.isDirectory() ? n + "/" : n;
    }

    public String getPath() {
        int i = path.endsWith("/") ? path.length() : path.lastIndexOf('/') + 1;
        return path.substring(0, i);
    }

    public String getURL() {
        return "file://" + path;
    }

    public long lastModified() {
        return file.lastModified();
    }

    public void mkdir() throws IOException {
        checkOpen();
        if (!file.mkdirs() && !file.isDirectory()) {
            throw new IOException("khong tao duoc thu muc: " + path);
        }
    }
}
