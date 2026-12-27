package javax.microedition.io.file;

import com.pvtk.desktop.Config;
import java.io.File;
import java.util.Enumeration;
import java.util.Vector;

/**
 * Tren desktop, "o dia" cua J2ME la cac thu muc con trong ~/.pvtk2/fs
 * (mac dinh co root1/ va SDCard/). URL dang file:///root1/ten.txt
 */
public class FileSystemRegistry {
    private FileSystemRegistry() {
    }

    public static synchronized Enumeration listRoots() {
        Vector roots = new Vector();
        ensureDefaults();
        File[] dirs = Config.FS_DIR.listFiles();
        if (dirs != null) {
            java.util.Arrays.sort(dirs);
            for (File d : dirs) {
                if (d.isDirectory()) {
                    roots.addElement(d.getName() + "/");
                }
            }
        }
        return roots.elements();
    }

    static void ensureDefaults() {
        new File(Config.FS_DIR, "root1").mkdirs();
        new File(Config.FS_DIR, "SDCard").mkdirs();
    }

    public static boolean addFileSystemListener(FileSystemListener listener) {
        return false;
    }

    public static boolean removeFileSystemListener(FileSystemListener listener) {
        return false;
    }
}
