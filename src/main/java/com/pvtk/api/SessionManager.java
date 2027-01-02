package com.pvtk.api;

import com.pvtk.desktop.AppInfo;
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
 * 127.0.0.1 (auth=true thi can ma trong manager-token.txt). Xem docs/API.md.
 */
public final class SessionManager {
    private static final int MAX = Integer.getInteger("pvtk.maxsessions", 8);
    private static final File BASE = new File(Config.HOME, "sessions");

    private static final class Session {
        String server;
        Process process;
        boolean closing;
        File home;
        volatile int port;
        final Map<String, String> options = new LinkedHashMap<String, String>();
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
        http.createContext("/ping", new HttpHandler() {
            public void handle(HttpExchange x) throws IOException {
                m.ping(x);
            }
        });
        http.createContext("/manager", new HttpHandler() {
            public void handle(HttpExchange x) throws IOException {
                m.manage(x);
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
                    String opened = open(ApiServer.form(x.getRequestBody()));
                    // phien da mo nhung mot buoc (dang nhap, chon may/nhan vat) that bai
                    ApiServer.reply(x, opened.contains("\"error\"") || opened.contains("\"ok\":false") ? 207 : 200,
                            opened);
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
                Result r = forwardAll(ids(path[0]), route, ApiServer.form(x.getRequestBody()));
                ApiServer.reply(x, r.code, r.body);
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

    /** POST /ping (server): kiem tra server game truoc khi mo phien. */
    private void ping(HttpExchange x) throws IOException {
        try {
            if (ApiServer.allowed(x, token)) {
                ApiServer.reply(x, 200, Ping.json(ApiServer.form(x.getRequestBody()).get("server")));
            }
        } catch (IllegalArgumentException e) {
            ApiServer.reply(x, 400, ApiServer.error(ApiServer.clean(e.getMessage())));
        } finally {
            x.close();
        }
    }

    /** Vai dong cuoi cua session.log (bo dong ngan xep) de biet vi sao phien tat. */
    private static String reason(Session s) {
        try {
            List<String> last = new ArrayList<String>();
            for (String line : new String(Files.readAllBytes(new File(s.home, "session.log").toPath()),
                    StandardCharsets.UTF_8).split("\\r?\\n")) {
                if (!line.trim().isEmpty() && !line.startsWith("\t")) {
                    last.add(line);
                    if (last.size() > 5) {
                        last.remove(0);
                    }
                }
            }
            return String.join(" | ", last);
        } catch (IOException e) {
            return "khong doc duoc session.log";
        }
    }

    /** GET /manager/status, POST /manager/shutdown (dong moi phien roi thoat). */
    private void manage(HttpExchange x) throws IOException {
        try {
            if (!ApiServer.allowed(x, token)) {
                return;
            }
            String path = x.getRequestURI().getPath();
            if (path.equals("/manager/status") && "GET".equals(x.getRequestMethod())) {
                int alive = 0;
                synchronized (this) {
                    for (Session s : sessions.values()) {
                        alive += s.process.isAlive() ? 1 : 0;
                    }
                }
                ApiServer.reply(x, 200, "{\"ok\":true,\"version\":" + GameFeature.json(AppInfo.version())
                        + ",\"sessions\":" + alive + ",\"max\":" + MAX + "}");
            } else if (path.equals("/manager/shutdown") && "POST".equals(x.getRequestMethod())) {
                ApiServer.reply(x, 200, "{\"ok\":true}");
                x.close();
                System.exit(0); // shutdown hook dong cac phien
            } else {
                ApiServer.reply(x, 404, ApiServer.error("not found"));
            }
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

    /** Mo phien: id, server (IP), account + password (dang nhap luon), line (may chu game), character (ten/id nhan vat), width, height, scale; deu tuy chon. */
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
        // kich thuoc man hinh game va do phong cua so cua rieng phien nay
        for (String key : new String[] {"width", "height"}) {
            if (p.containsKey(key)) {
                if (!p.get(key).matches("\\d{3,4}")) {
                    throw new IllegalArgumentException(key + " phai tu 100 den 9999");
                }
                s.options.put("pvtk." + key, p.get(key));
            }
        }
        if (p.containsKey("scale")) {
            if (!p.get("scale").matches("auto|[0-4](\\.\\d{1,2})?")) {
                throw new IllegalArgumentException("scale la auto hoac 0.5..4");
            }
            s.options.put("pvtk.scale", p.get("scale"));
        }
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
            if (result.contains("\"ok\":true")) {
                // dang nhap xong: tra danh sach may chu, co "line" thi vao luon may do
                out.append(",\"servers\":").append(forward(s, "login/servers", new LinkedHashMap<String, String>()));
                if (p.containsKey("line")) {
                    Map<String, String> pick = new LinkedHashMap<String, String>();
                    pick.put("line", p.get("line"));
                    String selected = forward(s, "login/select", pick);
                    out.append(",\"select\":").append(selected);
                    if (selected.contains("\"ok\":true")) {
                        // cho man chon nhan vat, co "character" thi vao game luon
                        Map<String, String> who = new LinkedHashMap<String, String>();
                        String list = "";
                        for (int i = 0; i < 30 && s.process.isAlive(); i++) {
                            list = forward(s, "login/characters", who);
                            if (!list.contains("chua o man chon nhan vat")) {
                                break;
                            }
                            Thread.sleep(1000);
                        }
                        out.append(",\"characters\":").append(list.isEmpty() ? "null" : list);
                        if (p.containsKey("character")) {
                            who.put("character", p.get("character"));
                            out.append(",\"character\":").append(forward(s, "login/character", who));
                        }
                    }
                }
            }
        }
        return out.append('}').toString();
    }

    private Process launch(Session s) throws IOException {
        s.home.mkdirs();
        new File(s.home, "api-port.txt").delete();
        List<String> cmd = new ArrayList<String>();
        // ban exe (jpackage) khong co java.exe: mo phien bang chinh file exe
        String exe = System.getProperty("jpackage.app-path", "");
        cmd.add(exe.isEmpty() ? new File(System.getProperty("java.home"), "bin/java").getPath() : exe);
        // giu nguyen cau hinh man hinh/font/HD cua trinh quan ly
        for (String key : System.getProperties().stringPropertyNames()) {
            if (key.startsWith("pvtk.") && !key.matches("pvtk\\.(home|server|api|apiport|managerport)")) {
                if (!s.options.containsKey(key)) {
                    cmd.add("-D" + key + "=" + System.getProperty(key));
                }
            }
        }
        if (exe.isEmpty()) {
            cmd.add("-Dfile.encoding=UTF-8");
        }
        for (Map.Entry<String, String> o : s.options.entrySet()) {
            cmd.add("-D" + o.getKey() + "=" + o.getValue());
        }
        cmd.add("-Dpvtk.home=" + s.home.getAbsolutePath());
        cmd.add("-Dpvtk.api=true");
        cmd.add("-Dpvtk.apiport=0");
        if (!s.server.isEmpty()) {
            cmd.add("-Dpvtk.server=" + s.server);
        }
        if (exe.isEmpty()) {
            cmd.add("-cp");
            cmd.add(System.getProperty("java.class.path"));
            cmd.add("com.pvtk.desktop.Main");
        }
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
                    .append(",\"alive\":").append(s.process.isAlive()).append(",\"port\":").append(s.port);
            if (!s.process.isAlive()) {
                out.append(",\"exitCode\":").append(s.process.exitValue())
                        .append(",\"reason\":").append(GameFeature.json(reason(s)));
            }
            out.append('}');
        }
        return out.append(']').toString();
    }

    /** Ma HTTP va noi dung tra ve cua mot phien. */
    private static final class Result {
        final int code;
        final String body;

        Result(int code, String body) {
            this.code = code;
            this.body = body;
        }
    }

    /**
     * Gui cung mot lenh toi nhieu phien cung luc; noi dung la {"id": ket qua}. Ma HTTP: tat ca thanh cong 200;
     * mot phien thi giu ma loi cua phien do; nhieu phien co loi thi 207.
     */
    private Result forwardAll(List<String> ids, final String route, final Map<String, String> params)
            throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(Math.max(1, ids.size()));
        try {
            Map<String, Future<Result>> pending = new LinkedHashMap<String, Future<Result>>();
            for (String id : ids) {
                final Session s;
                synchronized (this) {
                    s = sessions.get(id);
                }
                pending.put(id, pool.submit(new Callable<Result>() {
                    public Result call() {
                        return send(s, route, params);
                    }
                }));
            }
            StringBuilder out = new StringBuilder("{");
            int code = 200;
            for (Map.Entry<String, Future<Result>> e : pending.entrySet()) {
                Result r = e.getValue().get();
                if (r.code != 200) {
                    code = ids.size() == 1 ? r.code : 207;
                }
                out.append(out.length() > 1 ? "," : "").append('"').append(e.getKey()).append("\":").append(r.body);
            }
            return new Result(code, out.append('}').toString());
        } finally {
            pool.shutdown();
        }
    }

    private String forward(Session s, String route, Map<String, String> params) {
        return send(s, route, params).body;
    }

    private Result send(Session s, String route, Map<String, String> params) {
        if (s == null || !s.process.isAlive()) {
            return new Result(410, ApiServer.error("phien da dong"));
        }
        try {
            File keyFile = new File(s.home, "api-token.txt");
            String key = keyFile.isFile()
                    ? new String(Files.readAllBytes(keyFile.toPath()), StandardCharsets.UTF_8).trim() : "";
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
            return new Result(c.getResponseCode(), out.size() == 0 ? "null" : out.toString("UTF-8"));
        } catch (IOException e) {
            return new Result(502, ApiServer.error("khong goi duoc phien"));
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
