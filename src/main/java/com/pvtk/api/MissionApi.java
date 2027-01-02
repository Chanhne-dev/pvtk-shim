package com.pvtk.api;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import java.util.concurrent.Callable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.pvtk.api.GameApi.get;
import static com.pvtk.api.GameApi.invoke;

/** Nhiem vu: chi tiet va tien do, NPC dang co gi, nhan, tra, tu di lam. */
public final class MissionApi {
    private static final Pattern PROGRESS = Pattern.compile("(\\d+)\\s*/\\s*(\\d+)");
    private final GameApi game;

    MissionApi(GameApi game) {
        this.game = game;
    }

    /** Nhiem vu dang nhan: id, name, desc, complete, mapId, npcId (noi tra), goals [text, have, need]. */
    public List<Map<String, Object>> list() throws Exception {
        return GameThread.call(new Callable<List<Map<String, Object>>>() {
            public List<Map<String, Object>> call() throws Exception {
                Object p = game.player();
                Object all = get(p, "missionList");
                List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
                for (int i = 0; all != null && i < Array.getLength(all); i++) {
                    Object mission = Array.get(all, i);
                    if (mission != null) {
                        out.add(describe(p, mission));
                    }
                }
                return out;
            }
        });
    }

    /** Nhiem vu NPC dang giu (nen "talk" voi NPC truoc de game tai du lieu). */
    public List<Map<String, Object>> offers(final int npcId) throws Exception {
        return GameThread.call(new Callable<List<Map<String, Object>>>() {
            public List<Map<String, Object>> call() throws Exception {
                Object p = game.player();
                Vector<?> all = (Vector<?>) get(npc(npcId), "missions");
                List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
                for (int i = 0; all != null && i < all.size(); i++) {
                    Map<String, Object> m = describe(p, all.elementAt(i));
                    m.put("status", invoke(all.elementAt(i), "getMissionStatus", p));
                    out.add(m);
                }
                return out;
            }
        });
    }

    /** Nhan nhiem vu tu NPC. */
    public boolean accept(final int npcId, final int missionId) throws Exception {
        return GameThread.call(new Callable<Boolean>() {
            public Boolean call() throws Exception {
                Object p = game.player();
                Object npc = npc(npcId);
                Object mission = invoke(npc, "getMissonById", (short) missionId);
                if (mission == null) {
                    throw new IllegalArgumentException("NPC khong co nhiem vu " + missionId + " (hay talk truoc)");
                }
                return (Boolean) invoke(game.type("com.hz.core.Mission"), "doAcceptMissionMsg", p, npc, mission);
            }
        });
    }

    /** Tra nhiem vu cho NPC; reward la thu tu qua tu chon (-1 neu khong co). */
    public boolean submit(final int npcId, final int missionId, final int reward) throws Exception {
        return GameThread.call(new Callable<Boolean>() {
            public Boolean call() throws Exception {
                Object p = game.player();
                Object mission = invoke(p, "getMissionById", (short) missionId);
                if (mission == null) {
                    throw new IllegalArgumentException("chua nhan nhiem vu " + missionId);
                }
                Object items = get(mission, "selectItems");
                Object item = null;
                if (items != null && Array.getLength(items) > 0) {
                    if (reward < 0 || reward >= Array.getLength(items)) {
                        throw new IllegalArgumentException("chon reward tu 0 den " + (Array.getLength(items) - 1));
                    }
                    item = Array.get(items, reward);
                }
                return (Boolean) invoke(game.type("com.hz.core.Mission"), "doSubmitMissionMsg", p, npc(npcId),
                        mission, item);
            }
        });
    }

    /** Game tu di toi muc tieu cua nhiem vu. */
    public boolean path(final int missionId) throws Exception {
        return GameThread.call(new Callable<Boolean>() {
            public Boolean call() throws Exception {
                game.player();
                return (Boolean) invoke(game.type("com.hz.core.Mission"), "doMissionAutoPathMsg", missionId);
            }
        });
    }

    private Object npc(int id) throws Exception {
        Object npc = invoke(game.type("com.hz.main.GameWorld"), "getNpcByID", id);
        if (npc == null) {
            throw new IllegalArgumentException("ban do nay khong co NPC " + id);
        }
        return npc;
    }

    private static Map<String, Object> describe(Object player, Object mission) throws Exception {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("id", get(mission, "id"));
        m.put("name", get(mission, "name"));
        m.put("desc", plain((String) get(mission, "desc")));
        m.put("complete", invoke(mission, "isComplete", player));
        m.put("mapId", get(mission, "mapId"));
        m.put("npcId", get(mission, "npcId"));
        List<Map<String, Object>> goals = new ArrayList<Map<String, Object>>();
        Object conditions = get(mission, "submitCondition");
        for (int i = 0; conditions != null && i < Array.getLength(conditions); i++) {
            Object c = Array.get(conditions, i);
            if (c == null) {
                continue;
            }
            String text = plain((String) invoke(c, "getConditionDesc"));
            Map<String, Object> goal = new LinkedHashMap<String, Object>();
            goal.put("type", invoke(c, "getType"));
            goal.put("text", text);
            Matcher progress = PROGRESS.matcher(text == null ? "" : text);
            if (progress.find()) {
                goal.put("have", Integer.parseInt(progress.group(1)));
                goal.put("need", Integer.parseInt(progress.group(2)));
            }
            goals.add(goal);
        }
        m.put("goals", goals);
        return m;
    }

    /** Bo ma mau cua game: /#rrggbb...; giu nguyen dau "/" trong tien do 3/10. */
    static String plain(String text) {
        return text == null ? null : text.replaceAll("/[#c][0-9a-fA-F]{6}|/[pbn](?![0-9])", "").trim();
    }
}
