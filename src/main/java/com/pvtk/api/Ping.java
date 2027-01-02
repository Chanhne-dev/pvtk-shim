package com.pvtk.api;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

/** "Ping" game server: do thoi gian mo ket noi TCP (khong gui du lieu). */
final class Ping {
    static final int DEFAULT_PORT = 30000;

    private Ping() {
    }

    /** target la IP, ten mien, hoac them ":cong". */
    static String json(String target) {
        if (target == null || !target.trim().matches("[A-Za-z0-9.-]{1,100}(:\\d{1,5})?")) {
            throw new IllegalArgumentException("server phai la IP hoac IP:cong");
        }
        String[] t = target.trim().split(":");
        int port = t.length > 1 ? Integer.parseInt(t[1]) : DEFAULT_PORT;
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("cong khong hop le");
        }
        String head = "{\"server\":" + GameFeature.json(t[0] + ":" + port);
        long start = System.nanoTime();
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress(t[0], port), 3000);
            return head + ",\"ok\":true,\"ms\":" + (System.nanoTime() - start) / 1000000 + "}";
        } catch (IOException e) {
            return head + ",\"ok\":false}";
        }
    }
}
