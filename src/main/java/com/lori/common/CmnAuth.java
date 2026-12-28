package com.lori.common;

import com.pvtk.desktop.Config;
import com.pvtk.desktop.Debug;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.json.JSONObject;

/**
 * Dang nhap tai khoan CMN bang API cua SDK goc (online.cmn.sdk): lay cau hinh (config.html) roi POST
 * multipart toi DomainAPI/URL_Login; mat khau gui o dang MD5, chu ky HMAC-SHA256.
 * Khoa SDK (APP_KEY/SECRET_KEY...) KHONG nam trong ma nguon: doc tu userdata/sdk.properties
 * (tao bang scripts/extract-sdk-keys.py tu APK) hoac -Dpvtk.sdk.app_key=... v.v.
 */
public final class CmnAuth {
    public static final class AuthException extends Exception {
        public final String code;

        public AuthException(String code, String msg) {
            super(msg);
            this.code = code;
        }
    }

    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static final String SDK_VERSION = "1.0.3";

    private CmnAuth() {
    }

    private static Properties props;

    private static String cfg(String k, String def) {
        String v = System.getProperty("pvtk.sdk." + k, "").trim();
        if (v.length() > 0) {
            return v;
        }
        synchronized (CmnAuth.class) {
            if (props == null) {
                props = new Properties();
                File f = new File(Config.HOME, "sdk.properties");
                if (f.isFile()) {
                    try (InputStream in = new FileInputStream(f)) {
                        props.load(in);
                    } catch (Exception e) {
                        Debug.warn("Khong doc duoc sdk.properties: " + e);
                    }
                }
            }
        }
        String p = props.getProperty(k);
        return p == null || p.trim().length() == 0 ? def : p.trim();
    }

    private static String need(String k) throws AuthException {
        String v = cfg(k, "");
        if (v.length() == 0) {
            throw new AuthException("E_NO_SDK_KEY", "thiếu \"" + k + "\" trong " + new File(Config.HOME, "sdk.properties")
                    + ". Chạy: python scripts\\extract-sdk-keys.py data\\<file>.apk");
        }
        return v;
    }

    /** Tra ve access token, hoac nem AuthException(ma loi, nguyen nhan). */
    public static String login(String user, String pass) throws AuthException {
        if (user == null || user.length() == 0) {
            throw new AuthException("E_EMPTY_USER", "chưa nhập tài khoản");
        }
        if (pass == null || pass.length() == 0) {
            throw new AuthException("E_EMPTY_PASS", "chưa nhập mật khẩu");
        }
        String appKey = need("app_key");
        String secret = need("secret_key");
        String baseUrl = cfg("base_url", "https://apisdk.cmn.vn/config.html");
        String pkg = cfg("package", "vn.cmn.bokinhvan");
        String vCode = need("version_code");
        String vName = need("version_name");
        String cp = cfg("cp_code", "");
        String ip = localIp();

        // 1) cau hinh: DomainAPI, URL_Login
        String time = now();
        Map<String, String> m = new LinkedHashMap<String, String>();
        m.put("VersionCode", vCode);
        m.put("VersionBuild", vCode);
        m.put("VersionName", vName);
        m.put("BundleId", pkg);
        m.put("VersionSDK", SDK_VERSION);
        m.put("ClientOS", "android");
        m.put("ClientIP", ip);
        m.put("AppKey", appKey);
        m.put("Time", time);
        m.put("Sign", hmac(secret, appKey + SDK_VERSION + time));
        m.put("CPCode", cp);
        JSONObject conf = call(baseUrl, m, "config");
        String domain = conf.optString("DomainAPI");
        String urlLogin = conf.optString("URL_Login");
        if (domain.length() == 0 || urlLogin.length() == 0) {
            throw new AuthException("E_CONFIG", "cấu hình SDK thiếu DomainAPI/URL_Login");
        }

        // 2) dang nhap
        String md5 = md5(pass);
        time = now();
        m = new LinkedHashMap<String, String>();
        m.put("VersionCode", vCode);
        m.put("VersionBuild", vCode);
        m.put("VersionName", vName);
        m.put("BundleId", pkg);
        m.put("AppKey", appKey);
        m.put("UserName", user);
        m.put("DeviceID", Tool.getgetDeviceId());
        m.put("Password", md5);
        m.put("ClientIP", ip);
        m.put("ClientOS", "android");
        m.put("Time", time);
        m.put("Sign", hmac(secret, user + md5 + time));
        m.put("CPCode", cp);
        String url = domain + "/" + urlLogin;
        JSONObject data = call(url, m, "login");
        String token = data.optString("AccessToken");
        if (token.length() == 0) {
            throw new AuthException("E_NO_TOKEN", "server không trả AccessToken");
        }
        Debug.warn("Dang nhap OK: " + data.optString("UserName") + " (" + data.optString("DisplayName") + "), UserID="
                + data.optString("UserID"));
        return token;
    }

    /** POST multipart; tra ve r_a (doi tuong). e != 0 -> AuthException(e, m). */
    private static JSONObject call(String url, Map<String, String> parts, String what) throws AuthException {
        String boundary = "----pvtk" + Long.toHexString(System.nanoTime());
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        try {
            for (Map.Entry<String, String> e : parts.entrySet()) {
                String h = "--" + boundary + "\r\nContent-Disposition: form-data; name=\"" + e.getKey()
                        + "\"\r\nContent-Type: text/plain; charset=utf-8\r\n\r\n";
                body.write(h.getBytes(UTF8));
                body.write(e.getValue().getBytes(UTF8));
                body.write("\r\n".getBytes(UTF8));
            }
            body.write(("--" + boundary + "--\r\n").getBytes(UTF8));
        } catch (java.io.IOException e) {
            throw new AuthException("E_IO", e.toString());
        }
        Debug.warn("SDK " + what + " -> POST " + url + " (" + parts.size() + " truong)");
        String text;
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
            c.setConnectTimeout(15000);
            c.setReadTimeout(15000);
            c.setRequestMethod("POST");
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
            c.setRequestProperty("Accept", "application/json");
            OutputStream os = c.getOutputStream();
            os.write(body.toByteArray());
            os.close();
            int http = c.getResponseCode();
            InputStream in = http >= 400 ? c.getErrorStream() : c.getInputStream();
            text = in == null ? "" : read(in);
            Debug.warn("SDK " + what + " <- HTTP " + http + ": " + clip(redact(text)));
            if (http >= 400) {
                throw new AuthException("HTTP" + http, "máy chủ trả HTTP " + http);
            }
        } catch (AuthException e) {
            throw e;
        } catch (Exception e) {
            throw new AuthException("E_NET", "không kết nối được " + hostOf(url) + ": " + e);
        }
        JSONObject root;
        try {
            root = new JSONObject(text);
        } catch (Exception e) {
            throw new AuthException("E_PARSE", "phản hồi không phải JSON: " + clip(text));
        }
        int code = root.optInt("e", -1);
        if (code != 0) {
            String msg = root.optString("m", "");
            throw new AuthException(String.valueOf(code), msg.length() > 0 ? msg : "máy chủ từ chối (không có nguyên nhân)");
        }
        Object ra = root.opt("r_a");
        if (ra instanceof JSONObject) {
            return (JSONObject) ra;
        }
        try {
            return new JSONObject(String.valueOf(ra));
        } catch (Exception e) {
            throw new AuthException("E_PARSE", "r_a không hợp lệ: " + clip(String.valueOf(ra)));
        }
    }

    private static String redact(String s) {
        return s.replaceAll("(\"AccessToken\"\\s*:\\s*\")[^\"]{6}[^\"]*", "$1******");
    }

    private static String clip(String s) {
        return s.length() > 400 ? s.substring(0, 400) + "..." : s;
    }

    private static String hostOf(String u) {
        try {
            return new URL(u).getHost();
        } catch (Exception e) {
            return u;
        }
    }

    private static String read(InputStream in) throws java.io.IOException {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] b = new byte[4096];
        int n;
        while ((n = in.read(b)) > 0) {
            o.write(b, 0, n);
        }
        in.close();
        return new String(o.toByteArray(), UTF8);
    }

    private static String now() {
        return new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
    }

    private static String hex(byte[] b) {
        StringBuilder sb = new StringBuilder();
        for (byte x : b) {
            sb.append(String.format("%02x", x & 0xff));
        }
        return sb.toString();
    }

    private static String md5(String s) throws AuthException {
        try {
            return hex(MessageDigest.getInstance("MD5").digest(s.getBytes(UTF8)));
        } catch (Exception e) {
            throw new AuthException("E_CRYPTO", e.toString());
        }
    }

    private static String hmac(String key, String msg) throws AuthException {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key.getBytes(UTF8), "HmacSHA256"));
            return hex(mac.doFinal(msg.getBytes(UTF8)));
        } catch (Exception e) {
            throw new AuthException("E_CRYPTO", e.toString());
        }
    }

    private static String localIp() {
        try {
            java.util.Enumeration<java.net.NetworkInterface> en = java.net.NetworkInterface.getNetworkInterfaces();
            while (en.hasMoreElements()) {
                java.util.Enumeration<java.net.InetAddress> ad = en.nextElement().getInetAddresses();
                while (ad.hasMoreElements()) {
                    java.net.InetAddress a = ad.nextElement();
                    if (!a.isLoopbackAddress() && a instanceof java.net.Inet4Address) {
                        return a.getHostAddress();
                    }
                }
            }
        } catch (Exception e) {
            // bo qua
        }
        return "";
    }
}
