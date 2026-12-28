package com.pvtk.desktop;

import java.awt.Image;
import java.awt.Window;
import java.io.File;
import java.io.InputStream;
import javax.imageio.ImageIO;

/** Tên + biểu tượng ứng dụng (cửa sổ game, hộp thoại). */
public final class AppInfo {
    /** Tên hiển thị trên thanh tiêu đề. Đổi bằng -Dpvtk.title=... */
    public static final String NAME = System.getProperty("pvtk.title", "Phong Vân Truyền Kỳ 2");

    /** Phiên bản hiển thị ở Option > Info. Đổi bằng -Dpvtk.version=... (build-dist.ps1 truyền sẵn). */
    public static final String VERSION = System.getProperty("pvtk.version", "1.4.0");
    /** Trang GitHub của dự án (Info + kiểm tra cập nhật theo tag Release). Đổi bằng -Dpvtk.repo=owner/repo. */
    public static final String REPO = System.getProperty("pvtk.repo", "Chanhne-dev/pvtk-shim");
    public static final String REPO_URL = "https://github.com/" + REPO;

    private static Image icon;
    private static boolean loaded;

    private AppInfo() {
    }

    /**
     * Tìm icon theo thứ tự: -Dpvtk.icon=đường dẫn, icon.png trong jar/classpath, data/icon.png (thư mục chạy),
     * ../data/icon.png. Không có thì trả về null (dùng icon Java mặc định).
     */
    public static synchronized Image icon() {
        if (loaded) {
            return icon;
        }
        loaded = true;
        try {
            String p = System.getProperty("pvtk.icon");
            if (p != null && p.length() > 0 && new File(p).isFile()) {
                icon = ImageIO.read(new File(p));
            }
            if (icon == null) {
                InputStream in = AppInfo.class.getResourceAsStream("/icon.png");
                if (in != null) {
                    try {
                        icon = ImageIO.read(in);
                    } finally {
                        in.close();
                    }
                }
            }
            if (icon == null) {
                File[] c = {new File("data", "icon.png"), new File(new File("..", "data"), "icon.png")};
                for (int i = 0; i < c.length && icon == null; i++) {
                    if (c[i].isFile()) {
                        icon = ImageIO.read(c[i]);
                    }
                }
            }
        } catch (Throwable t) {
            Debug.warn("AppInfo: khong doc duoc icon: " + t);
        }
        return icon;
    }

    /** Gán icon cho cửa sổ/hộp thoại (bỏ qua nếu không có icon). */
    public static void apply(Window w) {
        Image i = icon();
        if (w != null && i != null) {
            try {
                w.setIconImage(i);
            } catch (Throwable ignore) {
            }
        }
    }
}
