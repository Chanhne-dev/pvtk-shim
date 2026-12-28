package com.pvtk.desktop;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONArray;
import org.json.JSONObject;

/** Kiem tra ban moi: lay tag Release moi nhat tren GitHub (khong co Release thi lay tag moi nhat). */
public final class UpdateCheck {
    private UpdateCheck() {
    }

    /** {tag, url} cua ban moi nhat, hoac null neu repo chua co Release/tag. Nem Exception khi loi mang. */
    public static String[] latest() throws Exception {
        String api = "https://api.github.com/repos/" + AppInfo.REPO;
        String body = get(api + "/releases/latest");
        if (body != null) {
            JSONObject o = new JSONObject(body);
            String tag = o.optString("tag_name");
            if (tag.length() > 0) {
                String url = o.optString("html_url");
                return new String[] {tag, url.length() > 0 ? url : AppInfo.REPO_URL + "/releases/latest"};
            }
        }
        body = get(api + "/tags?per_page=30");
        if (body == null) {
            return null;
        }
        JSONArray a = new JSONArray(body);
        String best = null;
        for (int i = 0; i < a.length(); i++) {
            String t = a.getJSONObject(i).optString("name");
            if (t.length() > 0 && (best == null || isNewer(t, best))) {
                best = t;
            }
        }
        return best == null ? null : new String[] {best, AppInfo.REPO_URL + "/releases/tag/" + best};
    }

    /** true neu tag a (vd v1.4.1) moi hon b (vd 1.4.0); so sanh theo tung so, bo tien to "v". */
    public static boolean isNewer(String a, String b) {
        int[] x = nums(a);
        int[] y = nums(b);
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int p = i < x.length ? x[i] : 0;
            int q = i < y.length ? y[i] : 0;
            if (p != q) {
                return p > q;
            }
        }
        return false;
    }

    private static int[] nums(String v) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\d+").matcher(v == null ? "" : v);
        java.util.ArrayList<Integer> l = new java.util.ArrayList<Integer>();
        while (m.find()) {
            try {
                l.add(Integer.valueOf(Integer.parseInt(m.group())));
            } catch (NumberFormatException e) {
                l.add(Integer.valueOf(0));
            }
        }
        int[] r = new int[l.size()];
        for (int i = 0; i < r.length; i++) {
            r[i] = l.get(i).intValue();
        }
        return r;
    }

    /** GET; 404 -> null; loi khac -> Exception. */
    private static String get(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(10000);
        c.setReadTimeout(10000);
        c.setRequestProperty("Accept", "application/vnd.github+json");
        c.setRequestProperty("User-Agent", "PVTK2-desktop");
        int code = c.getResponseCode();
        if (code == 404) {
            return null;
        }
        if (code != 200) {
            throw new Exception("GitHub trả HTTP " + code);
        }
        InputStream in = c.getInputStream();
        try {
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] b = new byte[4096];
            int n;
            while ((n = in.read(b)) > 0) {
                o.write(b, 0, n);
            }
            return new String(o.toByteArray(), "UTF-8");
        } finally {
            in.close();
        }
    }
}
