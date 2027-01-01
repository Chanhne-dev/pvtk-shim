package com.pvtk.api;

import com.pvtk.desktop.Config;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Callable;

/**
 * Mo va dieu khien nhieu phien game, moi phien la mot tien trinh rieng (du lieu, server, ID rieng). Chi nghe tren
 * 127.0.0.1, can ma trong manager-token.txt. Xem docs/API.md.
 */
public final class SessionManager {
    private static final int MAX = Integer.getInteger("pvtk.maxsessions", 8);
    private static final File BASE = new File(Config.HOME, "sessions");

    private static final class Session {
        String server;
        Process process;
        File home;
        volatile int port;
    }

    private final Map<String, Session> sessions = new LinkedHashMap<String, Session>();
    private final String token;

    private SessionManager(String token) {
        this.token = token;
    }

    public static void main(String[] args) throws Exception {
        File tokenFile = new File(Config.HOME, "manager-token.txt");
        final SessionManager m = new SessionManager(ApiServer.loadToken(tokenFile));
        int port = Integer.getInteger("pvtk.managerport", 8760);
        HttpServer http = HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), port), 0);
        http.setExecutor(Executors.newCachedThreadPool());
        http.createContext("/sessions", new HttpHandler() {
            public void handle(HttpExchange x) throws IOException {
                m.serve(x);
            }
        });
        Runtime.getRuntime().addShutdownHook(new Thread() {
            public void run() {
                m.stopAll();
            }
        });
        http.start();
        System.out.println("[pvtk] Quan ly phien: http://127.0.0.1:" + http.getAddress().getPort()
                + "/sessions  (ma: " + tokenFile + ")");
    }

    private void serve(HttpExchange x) throws IOException {
        try {
            if (!ApiServer.allowed(x, token)) {
                return;
            }
            String method = x.getRequestMethod();
            String[] path = x.getRequestURI().getPath().replaceAll("^/sessions/?", "").split("/");
            if (path.length == 1 && path[0].isEmpty()) {
                if ("POST".equals(method)) {
                    ApiServer.reply(x, 200, open(ApiServer.form(x.getRequestBody())));
                } else {
                    ApiServer.reply(x, 200, list());
                }
            } else if (path.length == 1 && "DELETE".equals(method)) {
                for (String id : ids(path[0])) {
                    stop(id);
                }
                ApiServer.reply(x, 200, "{\"ok\":true}");
            } else if (path.length == 3 && "POST".equals(method)
                    && path[1].matches("[a-z]+") && path[2].matches("[a-z-]+")) {
                String route = path[1] + "/" + path[2];
                ApiServer.reply(x, 200, forwardAll(ids(path[0]), route, ApiServer.form(x.getRequestBody())));
            } else {
                ApiServer.reply(x, 404, ApiServer.error("not found"));
            }
        } catch (IllegalArgumentException e) {
            ApiServer.reply(x, 400, ApiServer.error(ApiServer.clean(e.getMessage())));
        } catch (Exception e) {
            ApiServer.reply(x, 500, ApiServer.error(ApiServer.clean(e.getMessage())));
        } finally {
            x.close();
        }
    }

    /** "all" hoac "a,b,c". */
    private synchronized List<String> ids(String spec) {
        List<String> out = new ArrayList<String>();
        if (spec.equals("all")) {
            out.addAll(sessions.keySet());
            return out;
        }
        for (String id : spec.split(",")) {
            if (!sessions.containsKey(id)) {
                throw new IllegalArgumentException("khong co phien " + id);
            }
            out.add(id);
        }
        return out;
    }

    /** Mo phien: id (tuy chon), server (tuy chon), account + password (tuy chon, dang nhap luon). */
    private String open(Map<String, String> p) throws Exception {
        String id = p.containsKey("id") ? p.get("id") : String.format("%08x", new SecureRandom().nextInt());
        String server = p.containsKey("server") ? p.get("server").trim() : "";
        if (!id.matches("[A-Za-z0-9_-]{1,32}") || id.equals("all")) {
            throw new IllegalArgumentException("id khong hop le");
        }
        if (!server.isEmpty() && !server.matches("[A-Za-z0-9.-]{1,100}(:\\d{1,5})?")) {
            throw new IllegalArgumentException("server phai la IP hoac IP:cong");
        }
        Session s = new Session();
        s.server = server;
        s.home = new File(BASE, id);
        synchronized (this) {
            Session old = sessions.get(id);
            if (old != null && old.process.isAlive()) {
                throw new IllegalArgumentException("phien " + id + " dang chay");
            }
            int alive = 0;
            for (Session other : sessions.values()) {
                alive += other.process.isAlive() ? 1 : 0;
            }
            if (alive >= MAX) {
                throw new IllegalArgumentException("toi da " + MAX + " phien");
            }
            s.process = launch(s);
            sessions.put(id, s);
        }
        waitForPort(s);
        StringBuilder out = new StringBuilder("{\"id\":\"" + id + "\",\"port\":" + s.port);
        if (p.containsKey("account")) {
            Map<String, String> login = new LinkedHashMap<String, String>();
            login.put("account", p.get("account"));
            login.put("password", p.get("password"));
            String result = "";
            // cho game vao man hinh chinh (409 = chua san sang)
            for (int i = 0; i < 60 && s.process.isAlive(); i++) {
                result = forward(s, "login/start", login);
                if (!result.contains("chua o man hinh chinh")) {
                    break;
                }
                Thread.sleep(1000);
            }
            out.append(",\"login\":").append(result.isEmpty() ? "null" : result);
        }
        return out.append('}').toString();
    }

    private Process launch(Session s) throws IOException {
        s.home.mkdirs();
        new File(s.home, "api-port.txt").delete();
        List<String> cmd = new ArrayList<String>();
        cmd.add(new File(System.getProperty("java.home"), "bin/java").getPath());
        // giu nguyen cau hinh man hinh/font/HD cua trinh quan ly
        for (String key : System.getProperties().stringPropertyNames()) {
            if (key.startsWith("pvtk.") && !key.matches("pvtk\\.(home|server|api|apiport|managerport)")) {
                cmd.add("-D" + key + "=" + System.getProperty(key));
            }
        }
        cmd.add("-Dfile.encoding=UTF-8");
        cmd.add("-Dpvtk.home=" + s.home.getAbsolutePath());
        cmd.add("-Dpvtk.api=true");
        cmd.add("-Dpvtk.apiport=0");
        if (!s.server.isEmpty()) {
            cmd.add("-Dpvtk.server=" + s.server);
        }
        cmd.add("-cp");
        cmd.add(System.getProperty("java.class.path"));
        cmd.add("com.pvtk.desktop.Main");
        return new ProcessBuilder(cmd).redirectErrorStream(true)
                .redirectOutput(new File(s.home, "session.log")).start();
    }

    private void waitForPort(Session s) throws Exception {
        File f = new File(s.home, "api-port.txt");
        for (int i = 0; i < 300; i++) {
            if (f.isFile() && f.length() > 0) {
                s.port = Integer.parseInt(new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8).trim());
                return;
            }
            if (!s.process.isAlive()) {
                break;
            }
            Thread.sleep(100);
        }
        s.process.destroy();
        throw new IllegalStateException("game khong khoi dong duoc, xem " + new File(s.home, "session.log"));
    }

    private synchronized String list() {
        StringBuilder out = new StringBuilder("[");
        for (Map.Entry<String, Session> e : sessions.entrySet()) {
            Session s = e.getValue();
            out.append(out.length() > 1 ? "," : "").append("{\"id\":\"").append(e.getKey())
                    .append("\",\"server\":").append(GameFeature.json(s.server))
                    .append(",\"alive\":").append(s.process.isAlive()).append(",\"port\":").append(s.port).append('}');
        }
        return out.append(']').toString();
    }

    /** Gui cung mot lenh toi nhieu phien cung luc; tra {"id": ket qua}. */
    private String forwardAll(List<String> ids, final String route, final Map<String, String> params)
            throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(Math.max(1, ids.size()));
        try {
            Map<String, Future<String>> pending = new LinkedHashMap<String, Future<String>>();
            for (String id : ids) {
                final Session s;
                synchronized (this) {
                    s = sessions.get(id);
                }
                pending.put(id, pool.submit(new Callable<String>() {
                    public String call() {
                        return forward(s, route, params);
                    }
                }));
            }
            StringBuilder out = new StringBuilder("{");
            for (Map.Entry<String, Future<String>> e : pending.entrySet()) {
                out.append(out.length() > 1 ? "," : "").append('"').append(e.getKey()).append("\":")
                        .append(e.getValue().get());
            }
            return out.append('}').toString();
        } finally {
            pool.shutdown();
        }
    }

    private String forward(Session s, String route, Map<String, String> params) {
        if (s == null || !s.process.isAlive()) {
            return ApiServer.error("phien da dong");
        }
        try {
            String key = new String(Files.readAllBytes(new File(s.home, "api-token.txt").toPath()),
                    StandardCharsets.UTF_8).trim();
            StringBuilder body = new StringBuilder();
            for (Map.Entry<String, String> e : params.entrySet()) {
                body.append(body.length() == 0 ? "" : "&").append(URLEncoder.encode(e.getKey(), "UTF-8"))
                        .append('=').append(URLEncoder.encode(String.valueOf(e.getValue()), "UTF-8"));
            }
            HttpURLConnection c = (HttpURLConnection) new URL("http://127.0.0.1:" + s.port + "/api/" + route)
                    .openConnection(Proxy.NO_PROXY);
            c.setRequestMethod("POST");
            c.setDoOutput(true);
            c.setConnectTimeout(5000);
            c.setReadTimeout(210000);
            c.setRequestProperty("Authorization", "Bearer " + key);
            try (OutputStream o = c.getOutputStream()) {
                o.write(body.toString().getBytes(StandardCharsets.UTF_8));
            }
            InputStream in = c.getResponseCode() < 400 ? c.getInputStream() : c.getErrorStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            for (int n; in != null && (n = in.read(buf)) > 0; ) {
                out.write(buf, 0, n);
            }
            return out.size() == 0 ? "null" : out.toString("UTF-8");
        } catch (IOException e) {
            return ApiServer.error("khong goi duoc phien");
        }
    }

    private void stop(String id) {
        Session s;
        synchronized (this) {
            s = sessions.remove(id);
        }
        if (s != null) {
            s.process.destroy();
        }
    }

    private synchronized void stopAll() {
        for (Session s : sessions.values()) {
            s.process.destroy();
        }
    }
}
