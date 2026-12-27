package com.lori.app;

import com.pvtk.desktop.Config;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;

/** Thay the PipActivity cua Android: chi giu cac truong/ham ma code game goi. */
public class PipActivity {
    public static int displayWidth = Config.WIDTH;
    public static int displayHeight = Config.HEIGHT;
    public static int disWidth = Config.WIDTH;
    public static int disHeight = Config.HEIGHT;
    public static PipActivity DEFAULT_ACTIVITY = new PipActivity();
    /** PVTK2: Activity/Context cua Android (khung rong) va SDK dang nhap/thanh toan (ham gia). */
    public static android.app.Activity context = new android.app.Activity();
    public com.lori.common.CMNManager cmnManager = new com.lori.common.CMNManager();

    /** Tra ve IPv4 noi bo (ban Android lay IP may khach). */
    public String getClientIP() {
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
        return "127.0.0.1";
    }
}
