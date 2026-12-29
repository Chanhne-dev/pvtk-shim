package com.pvtk.desktop;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import javax.imageio.ImageIO;

/** Ten va icon cua app. */
public final class AppInfo {
    /** "Phong Van Truyen Ky 1" co dau. */
    public static final String NAME = "Phong V\u00e2n Truy\u1ec1n K\u1ef3 1";

    public static final String REPO_URL = "https://github.com/Chanhne-dev/pvtk-shim";

    private AppInfo() {
    }

    /** Phien ban: -Dpvtk.version (chay tu ma nguon) hoac /app/version.txt trong jar; "dev" neu khong co. */
    public static String version() {
        String v = System.getProperty("pvtk.version", "").trim();
        if (v.length() > 0) {
            return v;
        }
        try (InputStream in = AppInfo.class.getResourceAsStream("/app/version.txt")) {
            if (in != null) {
                v = new java.io.BufferedReader(new java.io.InputStreamReader(in, "UTF-8")).readLine();
                if (v != null && v.trim().length() > 0) {
                    return v.trim();
                }
            }
        } catch (java.io.IOException e) {
            Debug.warn("Khong doc duoc phien ban: " + e);
        }
        return "dev";
    }

    /** Icon tu -Dpvtk.icon (file) hoac /app/icon.png dong goi trong jar; null neu khong co. */
    public static BufferedImage icon() {
        try {
            String path = System.getProperty("pvtk.icon", "");
            if (path.length() > 0 && new File(path).isFile()) {
                return ImageIO.read(new File(path));
            }
            try (InputStream in = AppInfo.class.getResourceAsStream("/app/icon.png")) {
                return in == null ? null : ImageIO.read(in);
            }
        } catch (Exception e) {
            Debug.warn("Khong doc duoc icon: " + e);
            return null;
        }
    }
}
