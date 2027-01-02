package com.pvtk.api;

import com.pvtk.desktop.AppInfo;
import com.pvtk.desktop.Config;
import com.pvtk.desktop.Debug;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URL;
import java.net.URLClassLoader;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.ServiceLoader;

/**
 * API HTTP chi nghe tren 127.0.0.1, mac dinh TAT. Bat bang -Dpvtk.api=true hoac userdata/api.properties
 * (enabled=true, port=8765). Mac dinh khong can ma; bat auth=true thi can header "Authorization: Bearer &lt;userdata/api-token.txt&gt;".
 * Ban nay chi co khung: cac nhom tinh nang do plugin trong userdata/plugins/ cung cap.
 */
public final class ApiServer {
    public static final String[] FEATURES = {"game", "ui", "info", "mission", "login", "account", "move", "combat", "farm", "raise"};
    private static final int MAX_BODY = 64 * 1024;
    /** true (-Dpvtk.apiauth=true hoac auth=true trong api.properties) thi moi yeu cau phai kem ma. */
    private static final boolean AUTH = "true".equals(System.getProperty("pvtk.apiauth",
            settings().getProperty("auth", "false")).trim());

    private static Properties settings() {
        Properties p = new Properties();
        File file = new File(Config.HOME, "api.properties");
        if (file.isFile()) {
            try (InputStream in = new FileInputStream(file)) {
                p.load(in);
            } catch (IOException e) {
                Debug.warn("Khong doc duoc " + file + ": " + e);
            }
        }
        return p;
    }

    private final Map<String, Feature> features = new LinkedHashMap<String, Feature>();
    private final String token;

    private ApiServer(String token) {
        this.token = token;
    }

    /** Khoi dong neu duoc bat; loi chi ghi canh bao, khong lam hong game. */
    public static void startIfEnabled(ClassLoader gameLoader) {
        Properties p = settings();
        if (!"true".equals(System.getProperty("pvtk.api", p.getProperty("enabled", "false")).trim())) {
            return;
        }
        try {
            int port = Integer.parseInt(System.getProperty("pvtk.apiport", p.getProperty("port", "8765")).trim());
            ApiServer api = new ApiServer(loadToken(new File(Config.HOME, "api-token.txt")));
            api.loadPlugins(new ApiContext(gameLoader, Config.HOME), new File(Config.HOME, "plugins"));
            HttpServer server = HttpServer.create(
                    new InetSocketAddress(InetAddress.getByName("127.0.0.1"), port), 0);
            server.createContext("/api/", new HttpHandler() {
                public void handle(HttpExchange x) throws IOException {
                    api.serve(x);
                }
            });
            // nhieu yeu cau cung luc: xac nhan hop thoai trong khi mot lenh khac dang cho
            server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool(
                    new java.util.concurrent.ThreadFactory() {
                        public Thread newThread(Runnable r) {
                            Thread t = new Thread(r, "pvtk-api");
                            t.setDaemon(true);
                            return t;
                        }
                    }));
            server.start();
            // cho trinh quan ly phien biet cong (khi cong = 0 he dieu hanh tu chon)
            Files.write(new File(Config.HOME, "api-port.txt").toPath(),
                    String.valueOf(server.getAddress().getPort()).getBytes(StandardCharsets.UTF_8));
            System.out.println("[pvtk] API: http://127.0.0.1:" + server.getAddress().getPort()
                    + "/api/status  (ma: " + new File(Config.HOME, "api-token.txt") + ")");
        } catch (Exception e) {
            Debug.warn("Khong bat duoc API: " + e);
        }
    }

    static String loadToken(File f) throws IOException {
        if (f.isFile()) {
            String t = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8).trim();
            if (t.length() >= 32) {
                return t;
            }
        }
        byte[] random = new byte[24];
        new SecureRandom().nextBytes(random);
        StringBuilder s = new StringBuilder();
        for (byte b : random) {
            s.append(String.format("%02x", b & 0xff));
        }
        f.getParentFile().mkdirs();
        Files.write(f.toPath(), s.toString().getBytes(StandardCharsets.UTF_8));
        return s.toString();
    }

    private void loadPlugins(ApiContext context, File dir) throws IOException {
        List<URL> jars = new ArrayList<URL>();
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.getName().endsWith(".jar")) {
                    jars.add(f.toURI().toURL());
                }
            }
        }
        URLClassLoader loader = new URLClassLoader(jars.toArray(new URL[0]), ApiServer.class.getClassLoader());
        Feature builtIn = new GameFeature();
        builtIn.init(context);
        features.put(builtIn.name(), builtIn);
        for (Feature extra : new Feature[] {new ExtraFeature("ui"), new ExtraFeature("info"),
                new ExtraFeature("mission")}) {
            extra.init(context);
            features.put(extra.name(), extra);
        }
        Feature login = new LoginFeature();
        login.init(context);
        features.put(login.name(), login);
        Feature fight = new CombatFeature();
        fight.init(context);
        features.put(fight.name(), fight);
        try {
            for (Feature feature : ServiceLoader.load(Feature.class, loader)) {
                feature.init(context);
                features.put(feature.name(), feature);
                System.out.println("[pvtk] API: nap tinh nang " + feature.name());
            }
        } catch (Throwable e) { // plugin hong khong duoc lam hong game
            Debug.warn("Loi nap plugin: " + e);
        }
    }

    private void serve(HttpExchange x) throws IOException {
        try {
            if (!allowed(x, token)) {
                return;
            }
            String[] path = x.getRequestURI().getPath().substring("/api/".length()).split("/");
            if (path.length == 1 && path[0].equals("status") && "GET".equals(x.getRequestMethod())) {
                reply(x, 200, status());
                return;
            }
            if (path.length != 2 || !java.util.Arrays.asList(FEATURES).contains(path[0])) {
                reply(x, 404, error("not found"));
                return;
            }
            if (!"POST".equals(x.getRequestMethod())) {
                reply(x, 405, error("use POST"));
                return;
            }
            Feature feature = features.get(path[0]);
            if (feature == null) {
                reply(x, 501, error("chua co plugin cho " + path[0]));
                return;
            }
            // khong ghi noi dung yeu cau ra log: co the chua mat khau
            reply(x, 200, feature.handle(path[1], form(x.getRequestBody())));
        } catch (IllegalArgumentException e) {
            reply(x, 400, error("tham so sai: " + clean(e.getMessage())));
        } catch (IllegalStateException e) {
            reply(x, 409, error(clean(e.getMessage())));
        } catch (Exception e) {
            Debug.warn("API loi: " + e.getClass().getName());
            reply(x, 500, error("loi noi bo"));
        } finally {
            x.close();
        }
    }

    static String clean(String s) {
        return s == null ? "" : s.replaceAll("[\"\\\\\\p{Cntrl}]", " ");
    }

    /** Kiem tra Host/Origin va ma truy cap; tu tra loi 403/401 khi khong hop le. */
    static boolean allowed(HttpExchange x, String token) throws IOException {
        // chan trang web trong trinh duyet goi vao API cua may nay
        String host = x.getRequestHeaders().getFirst("Host");
        if (x.getRequestHeaders().containsKey("Origin") || host == null
                || !(host.startsWith("127.0.0.1:") || host.startsWith("localhost:"))) {
            reply(x, 403, error("forbidden"));
            return false;
        }
        if (!AUTH) {
            return true;
        }
        String auth = x.getRequestHeaders().getFirst("Authorization");
        if (auth == null || !MessageDigest.isEqual(auth.getBytes(StandardCharsets.UTF_8),
                ("Bearer " + token).getBytes(StandardCharsets.UTF_8))) {
            reply(x, 401, error("unauthorized"));
            return false;
        }
        return true;
    }

    private String status() {
        StringBuilder s = new StringBuilder("{\"version\":\"" + AppInfo.version().replaceAll("[^0-9A-Za-z.-]", "")
                + "\",\"features\":{");
        for (int i = 0; i < FEATURES.length; i++) {
            s.append(i == 0 ? "" : ",").append('"').append(FEATURES[i]).append("\":")
                    .append(features.containsKey(FEATURES[i]));
        }
        return s.append("}}").toString();
    }

    static Map<String, String> form(InputStream in) throws IOException {
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        for (int n; (n = in.read(buf)) > 0; ) {
            body.write(buf, 0, n);
            if (body.size() > MAX_BODY) {
                throw new IllegalArgumentException("body qua lon");
            }
        }
        Map<String, String> params = new LinkedHashMap<String, String>();
        for (String pair : body.toString("UTF-8").split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0) {
                params.put(URLDecoder.decode(pair.substring(0, eq), "UTF-8"),
                        URLDecoder.decode(pair.substring(eq + 1), "UTF-8"));
            }
        }
        return params;
    }

    static String error(String message) {
        return "{\"error\":\"" + message + "\"}";
    }

    static void reply(HttpExchange x, int code, String json) throws IOException {
        byte[] b = json.getBytes(StandardCharsets.UTF_8);
        x.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        x.sendResponseHeaders(code, b.length);
        try (OutputStream o = x.getResponseBody()) {
            o.write(b);
        }
    }
}
