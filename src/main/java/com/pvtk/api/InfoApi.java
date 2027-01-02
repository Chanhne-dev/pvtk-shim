package com.pvtk.api;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import java.util.concurrent.Callable;

import static com.pvtk.api.GameApi.get;
import static com.pvtk.api.GameApi.invoke;

/** Doc thong tin: trang thai phien, nhan vat, nhiem vu, su kien. */
public final class InfoApi {
    private static final int KEEP = 200;
    private static final List<Map<String, Object>> EVENTS = new ArrayList<Map<String, Object>>();
    private static long sequence;
    private static Thread watcher;
    private final GameApi game;

    InfoApi(GameApi game) {
        this.game = game;
    }

    /** stage, stageName, line, lineId, connected, waiting, inBattle, inGame, windows (so lop giao dien dang mo). */
    public Map<String, Object> status() throws Exception {
        return GameThread.call(new Callable<Map<String, Object>>() {
            public Map<String, Object> call() throws Exception {
                Map<String, Object> m = new LinkedHashMap<String, Object>();
                Class<?> canvas = game.type("com.hz.main.GameCanvas");
                Class<?> net = game.type("com.hz.main.MsgHandler");
                Object socket = get(net, "socketConn");
                Vector<?> ui = (Vector<?>) get(game.type("com.hz.ui.UIHandler"), "uiList");
                Object stage = get(canvas, "gStage");
                m.put("stage", stage);
                m.put("stageName", stageName(((Number) stage).intValue()));
                Object line = invoke(game.type("com.hz.main.ServerInfo"), "getLastServerInfo");
                m.put("line", line == null ? null : get(line, "name"));
                m.put("lineId", line == null ? null : get(line, "id"));
                m.put("connected", socket != null && (Boolean) invoke(socket, "isNetOk"));
                m.put("waiting", get(net, "isRequestWaiting"));
                m.put("inBattle", get(canvas, "battleAni") != null);
                m.put("inGame", get(game.type("com.hz.main.GameWorld"), "myPlayer") != null);
                m.put("windows", ui == null ? 0 : ui.size());
                return m;
            }
        });
    }

    /** Ten hang STAGE_* cua game ung voi gia tri, vi du CHAR_LIST. */
    private String stageName(int value) throws Exception {
        for (java.lang.reflect.Field f : game.type("com.hz.main.GameCanvas").getDeclaredFields()) {
            if (f.getName().startsWith("STAGE_") && f.getType() == int.class) {
                f.setAccessible(true);
                if (f.getInt(null) == value) {
                    return f.getName().substring(6);
                }
            }
        }
        return null;
    }

    /** Nhan vat: name, level, exp, hp, hpMax, mp, mpMax, knb, leaf, silver, pet. */
    public Map<String, Object> character() throws Exception {
        return GameThread.call(new Callable<Map<String, Object>>() {
            public Map<String, Object> call() throws Exception {
                Object p = game.player();
                Map<String, Object> m = new LinkedHashMap<String, Object>();
                m.put("id", invoke(p, "getId"));
                m.put("name", invoke(p, "getName"));
                for (String field : new String[] {"level", "exp", "hp", "hpMax", "mp", "mpMax"}) {
                    m.put(field, get(p, field));
                }
                m.put("knb", get(p, "money1"));
                m.put("leaf", get(p, "money2"));
                m.put("silver", get(p, "money3"));
                Object pet = invoke(p, "getPet");
                m.put("pet", pet == null ? null : invoke(pet, "getName"));
                return m;
            }
        });
    }

    /** Nhiem vu dang nhan: id, name, status, complete. */
    public List<Map<String, Object>> missions() throws Exception {
        return GameThread.call(new Callable<List<Map<String, Object>>>() {
            public List<Map<String, Object>> call() throws Exception {
                Object p = game.player();
                Object list = get(p, "missionList");
                Object status = get(p, "missionStatus");
                List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
                for (int i = 0; list != null && i < Array.getLength(list); i++) {
                    Object mission = Array.get(list, i);
                    if (mission == null) {
                        continue;
                    }
                    Map<String, Object> m = new LinkedHashMap<String, Object>();
                    m.put("id", get(mission, "id"));
                    m.put("name", get(mission, "name"));
                    m.put("status", status != null && i < Array.getLength(status) ? Array.get(status, i) : null);
                    m.put("complete", invoke(mission, "isComplete", p));
                    out.add(m);
                }
                return out;
            }
        });
    }

    /**
     * Su kien moi hon "since": seq, type (battle, connected, inGame, windows, dead), value. Lan goi dau bat dau
     * theo doi (moi 0,5 giay), giu toi da 200 su kien.
     */
    public List<Map<String, Object>> events(long since) {
        startWatcher();
        synchronized (EVENTS) {
            List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
            for (Map<String, Object> e : EVENTS) {
                if ((Long) e.get("seq") > since) {
                    out.add(e);
                }
            }
            return out;
        }
    }

    private synchronized void startWatcher() {
        synchronized (EVENTS) {
            if (watcher != null) {
                return;
            }
            watcher = new Thread("pvtk-events") {
                public void run() {
                    Map<String, Object> last = new LinkedHashMap<String, Object>();
                    while (true) {
                        try {
                            Thread.sleep(500);
                            Map<String, Object> now = status();
                            Map<String, Object> flags = new LinkedHashMap<String, Object>();
                            flags.put("battle", now.get("inBattle"));
                            flags.put("connected", now.get("connected"));
                            flags.put("inGame", now.get("inGame"));
                            flags.put("windows", now.get("windows"));
                            if ((Boolean) now.get("inGame")) {
                                flags.put("dead", ((Number) character().get("hp")).intValue() <= 0);
                            }
                            for (Map.Entry<String, Object> f : flags.entrySet()) {
                                if (last.containsKey(f.getKey()) && !f.getValue().equals(last.get(f.getKey()))) {
                                    add(f.getKey(), f.getValue());
                                }
                                last.put(f.getKey(), f.getValue());
                            }
                        } catch (InterruptedException e) {
                            return;
                        } catch (Exception e) {
                            // game dang chuyen man: bo qua nhip nay
                        }
                    }
                }
            };
            watcher.setDaemon(true);
            watcher.start();
        }
    }

    private static void add(String type, Object value) {
        synchronized (EVENTS) {
            Map<String, Object> e = new LinkedHashMap<String, Object>();
            e.put("seq", ++sequence);
            e.put("type", type);
            e.put("value", value);
            EVENTS.add(e);
            if (EVENTS.size() > KEEP) {
                EVENTS.remove(0);
            }
        }
    }
}
