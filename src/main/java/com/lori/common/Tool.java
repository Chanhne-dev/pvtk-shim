package com.lori.common;

import com.pvtk.desktop.Config;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Enumeration;
import java.util.Locale;
import java.util.Vector;
import javax.imageio.ImageIO;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import javax.microedition.lcdui.TextField;

/**
 * Ban desktop cua com.lori.common.Tool (goc dung API Android).
 * Giu nguyen ten ham/hang de code game goi duoc; phan Android (camera, SQLite quang cao,
 * quyen, Toast...) duoc thay bang ban don gian hoac bo trong.
 */
public class Tool {
    public static final int JIFENG_CHARGE = 801;
    public static final int JIFENG_PAY = 800;
    public static final int PHOTO_MAX_HEIGHT = 240;
    public static final int PHOTO_MAX_WIDTH = 320;
    public static final int QQ_LOGIN_RESULT = 700;
    public static final int QQ_PAY_QB = 701;
    public static final int QQ_PAY_QBCARD = 702;
    public static final int QQ_PAY_SMS = 704;
    public static final int QQ_PAY_SZF = 703;
    public static final int SELECT_PICTURE_FROM_CAMERA = 600;
    public static final int SELECT_PICTURE_FROM_FILE = 605;
    public static final String TAB = "WORLD";
    public static final int UC_LOGIN = 900;

    public static CameraListener cameraLister = null;
    public static String cameraPhotoPath = null;
    public static String cameraPhotoFileName = null;
    public static GameListener gameListener = null;
    public static GooglePayListener googlePayListener = null;
    public static String filePath = new File(Config.HOME, "screenshots").getPath() + File.separator;
    public static boolean isconnect = true;

    public static void setGameListener(GameListener listener) {
        gameListener = listener;
    }

    public static void setDoGoogleCheck(GooglePayListener listener) {
        googlePayListener = listener;
    }

    /** Desktop khong co camera. */
    public static boolean enterCamera(CameraListener listener) {
        cameraLister = listener;
        return false;
    }

    /** Chua ho tro chon anh tu may (tra ve false = that bai). */
    public static boolean enterPictureDir() {
        return false;
    }

    public static void drawZoomImage(Graphics g, Image image, int newWidth, int newHeight, boolean isRate) {
        g.drawZoomImage(image, newWidth, newHeight, isRate);
    }

    public static Image zoomImage(Image image, int newWidth, int newHeight, boolean isRate) {
        if (image == null) {
            return null;
        }
        float sw = (float) newWidth / image.getWidth();
        float sh = (float) newHeight / image.getHeight();
        if (isRate) {
            float s = Math.min(sw, sh);
            sw = s;
            sh = s;
        }
        return image.scaled(Math.round(image.getWidth() * sw), Math.round(image.getHeight() * sh));
    }

    public static void distoryBitmap(Image image) {
        // GC cua Java tu thu hoi
    }

    public static boolean isConnectAble() {
        return true;
    }

    public static void setTextField(TextField filed, String s) {
        if (filed != null) {
            filed.setThreadString(s);
        }
    }

    /** Luu anh chup man hinh vao ~/.pvtk2/screenshots, tra ve duong dan. */
    public static String dotakeScreenShot(Image img, int w, int h) {
        if (img == null) {
            return "";
        }
        w = Math.min(w, img.getWidth());
        h = Math.min(h, img.getHeight());
        BufferedImage rgb = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        rgb.getGraphics().drawImage(img.getBufferedImage().getSubimage(0, 0, w, h), 0, 0, null);
        String name = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US).format(new Date()) + ".jpg";
        File dir = new File(filePath);
        dir.mkdirs();
        try {
            ImageIO.write(rgb, "jpg", new File(dir, name));
        } catch (IOException e) {
            e.printStackTrace();
        }
        return filePath + name;
    }

    public static void microBlogShare(int index, String strbitmap) {
    }

    /** Quang cao: khong co tren desktop. */
    public static Vector doInitAd(int cpid, int screentype) {
        return new Vector();
    }

    public static void delDataTable() {
    }

    public static void doSaveDataToTable(Vector vList) {
    }

    public static boolean doNetWorking() {
        return true;
    }

    public static boolean doCheckNetWorking() {
        return true;
    }

    public static String getLocalMacAddress() {
        try {
            Enumeration<NetworkInterface> en = NetworkInterface.getNetworkInterfaces();
            while (en.hasMoreElements()) {
                NetworkInterface ni = en.nextElement();
                byte[] mac = ni.getHardwareAddress();
                if (mac != null && mac.length == 6 && !ni.isLoopback()) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < 6; i++) {
                        sb.append(String.format("%02x", mac[i]));
                        if (i < 5) {
                            sb.append(':');
                        }
                    }
                    return sb.toString();
                }
            }
        } catch (Exception e) {
            // roi xuong gia tri mac dinh
        }
        return "02:00:00:00:00:00";
    }

    /** ID thiet bi on dinh theo may + nguoi dung. */
    public static String getgetDeviceId() {
        // -Dpvtk.deviceid=<id>: dung ID thiet bi cua may Android da lay token (server co the gan token voi ID nay)
        String forced = System.getProperty("pvtk.deviceid", "").trim();
        if (forced.length() > 0) {
            return forced;
        }
        String seed = System.getProperty("user.name", "u") + "|" + System.getProperty("os.name", "os") + "|"
                + getLocalMacAddress();
        return String.format("%016x", seed.hashCode() & 0xffffffffL);
    }

    public static String getPhone() {
        return "";
    }

    public static String getLocalIpAddress() {
        try {
            Enumeration<NetworkInterface> en = NetworkInterface.getNetworkInterfaces();
            while (en.hasMoreElements()) {
                Enumeration<InetAddress> addrs = en.nextElement().getInetAddresses();
                while (addrs.hasMoreElements()) {
                    InetAddress a = addrs.nextElement();
                    if (!a.isLoopbackAddress() && a instanceof Inet4Address) {
                        return a.getHostAddress();
                    }
                }
            }
        } catch (Exception e) {
            // bo qua
        }
        return "";
    }

    /** Ban goc scrape ip.cn; desktop dung IP noi bo. */
    public static String GetNetIp() {
        String ip = getLocalIpAddress();
        return ip.length() == 0 ? null : ip;
    }

    public static String getPhoneModel() {
        return "Desktop";
    }

    public static String getPhoneStatus() {
        return "Desktop";
    }

    public static String doCheckHasFold(boolean isDel) {
        File folder = new File(Config.HOME, "sjolani");
        if (isDel && folder.exists()) {
            doDelFoldFiles(folder);
        }
        folder.mkdirs();
        return folder.getPath() + File.separator;
    }

    public static void doDelFoldFiles(File file) {
        if (!file.exists()) {
            return;
        }
        File[] kids = file.listFiles();
        if (kids != null) {
            for (File f : kids) {
                doDelFoldFiles(f);
            }
        }
        file.delete();
    }

    public static void doSavedataFile(String path, byte[] data) {
        if (path == null || path.length() == 0) {
            return;
        }
        try (FileOutputStream out = new FileOutputStream(new File(path))) {
            out.write(data);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static byte[] doGetDataFromFile(String path, String fileName) {
        if (path == null || path.length() == 0) {
            return null;
        }
        File file = new File(path, fileName);
        if (!file.exists()) {
            return null;
        }
        try (FileInputStream in = new FileInputStream(file)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
            return out.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
