package com.pvtk.api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import java.util.concurrent.Callable;

import static com.pvtk.api.GameApi.field;
import static com.pvtk.api.GameApi.get;
import static com.pvtk.api.GameApi.invoke;

/**
 * Ra lenh trong tran danh theo luot, qua dung ham BattlePanel.doOrderAction cua game. Moi lenh ap dung cho nhan
 * vat dang toi luot (nguoi choi, roi toi pet neu khong tu danh). Khong dung luot thi nem IllegalStateException.
 * "target" la vi tri (position) trong {@link #state()}.
 */
public final class CombatApi {
    // lenh cua doOrderAction, nhu khi bam nut trong tran
    private static final byte ATTACK = 1;
    private static final byte SKILL = 2;
    private static final byte ITEM = 3;
    private static final byte ESCAPE = 6;
    private static final int TAG_ALL_END = 1;
    private static final int TAG_PLAN_END = 2;
    private static final int TAG_AUTO_FIGHT = 4096;
    private final GameApi game;

    CombatApi(GameApi game) {
        this.game = game;
    }

    /** inBattle, canOrder, round, auto, actor (dang toi luot), units (moi nhan vat trong tran). */
    public Map<String, Object> state() throws Exception {
        return GameThread.call(new Callable<Map<String, Object>>() {
            public Map<String, Object> call() throws Exception {
                Map<String, Object> out = new LinkedHashMap<String, Object>();
                Object ani = ani();
                out.put("inBattle", ani != null);
                if (ani == null) {
                    return out;
                }
                Object panel = get(ani, "battlePanel");
                Object battle = get(panel, "battle");
                Object actor = invoke(panel, "getOrderPlayer");
                out.put("canOrder", canOrder(ani, battle, actor));
                out.put("round", get(battle, "round"));
                out.put("auto", invoke(ani, "isTag", TAG_AUTO_FIGHT));
                out.put("actor", actor == null ? null : get(actor, "position"));
                List<Map<String, Object>> units = new ArrayList<Map<String, Object>>();
                Object me = get(game.type("com.hz.main.GameWorld"), "myPlayer");
                for (Object unit : (Object[]) get(battle, "playerList")) {
                    if (unit != null) {
                        Map<String, Object> m = unit(unit);
                        // phe dich: khac phe voi nhan vat cua minh (ham cua game)
                        m.put("enemy", me == null ? null
                                : !(Boolean) invoke(game.type("com.hz.battle.Battle"), "isSameSide",
                                        ((Number) get(me, "position")).intValue(),
                                        ((Number) get(unit, "position")).intValue()));
                        units.add(m);
                    }
                }
                out.put("units", units);
                return out;
            }
        });
    }

    /** Ky nang cua nhan vat dang toi luot: id, name, level, type. */
    public List<Map<String, Object>> skills() throws Exception {
        return GameThread.call(new Callable<List<Map<String, Object>>>() {
            public List<Map<String, Object>> call() throws Exception {
                Object panel = get(battle(), "battlePanel");
                List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
                for (Object skill : skillList(invoke(panel, "getOrderPlayer"))) {
                    Map<String, Object> m = new LinkedHashMap<String, Object>();
                    m.put("id", get(skill, "id"));
                    m.put("name", get(skill, "name"));
                    m.put("level", get(skill, "level"));
                    m.put("type", get(skill, "type"));
                    out.add(m);
                }
                return out;
            }
        });
    }

    /** Danh thuong. */
    public void attack(final int target) throws Exception {
        order(new Order() {
            public void run(Object panel, Object battle, Object actor) throws Exception {
                aim(panel, battle, target);
                send(panel, ATTACK);
            }
        });
    }

    /** Dung ky nang. Game/server quyet dinh ky nang co dung duoc khong (mana, loai). */
    public void skill(final int skillId, final int target) throws Exception {
        order(new Order() {
            public void run(Object panel, Object battle, Object actor) throws Exception {
                for (Object skill : skillList(actor)) {
                    if (((Number) get(skill, "id")).intValue() == skillId) {
                        aim(panel, battle, target);
                        invoke(panel, "setSelectSkill", skill);
                        send(panel, SKILL);
                        return;
                    }
                }
                throw new IllegalArgumentException("khong co ky nang " + skillId);
            }
        });
    }

    /** Dung vat pham o o tui slot (xem GameApi.bag()). */
    public void item(final int slot, final int target) throws Exception {
        order(new Order() {
            public void run(Object panel, Object battle, Object actor) throws Exception {
                Object item = game.bagItem(game.player(), slot);
                aim(panel, battle, target);
                invoke(panel, "setSelectItem", item);
                send(panel, ITEM); // game tu tru tui
            }
        });
    }

    /** Bo chay (co the that bai). */
    public void escape() throws Exception {
        order(new Order() {
            public void run(Object panel, Object battle, Object actor) throws Exception {
                send(panel, ESCAPE);
            }
        });
    }

    /** Bat/tat tu danh cua game. */
    public void auto(final boolean on) throws Exception {
        GameThread.call(new Callable<Object>() {
            public Object call() throws Exception {
                Object ani = battle();
                Object panel = get(ani, "battlePanel");
                field(game.type("com.hz.main.GameWorld"), "TAG_IS_AUTO_FIGHT_FLAG").set(null, on);
                invoke(ani, "setTag", TAG_AUTO_FIGHT, on);
                invoke(panel, "updateAutoFightText", on);
                if (on) {
                    invoke(panel, "doAutoFight");
                }
                return null;
            }
        });
    }

    // ---- noi bo ----

    private interface Order {
        void run(Object panel, Object battle, Object actor) throws Exception;
    }

    private void order(final Order order) throws Exception {
        GameThread.call(new Callable<Object>() {
            public Object call() throws Exception {
                Object ani = battle();
                Object panel = get(ani, "battlePanel");
                Object battle = get(panel, "battle");
                Object actor = invoke(panel, "getOrderPlayer");
                if (!canOrder(ani, battle, actor)) {
                    throw new IllegalStateException("chua toi luot ra lenh");
                }
                order.run(panel, battle, actor);
                return null;
            }
        });
    }

    private static void send(Object panel, byte order) throws Exception {
        invoke(panel, "doOrderAction", order, null);
    }

    /** Dat con tro chon muc tieu cua game vao vi tri target. */
    private static void aim(Object panel, Object battle, int target) throws Exception {
        checkTarget(battle, target);
        field(panel.getClass(), "cursor").set(panel, (byte) target);
    }

    private Object ani() throws Exception {
        Object ani = get(game.type("com.hz.main.GameCanvas"), "battleAni");
        return ani == null || get(ani, "battlePanel") == null ? null : ani;
    }

    private Object battle() throws Exception {
        Object ani = ani();
        if (ani == null) {
            throw new IllegalStateException("khong trong tran danh");
        }
        return ani;
    }

    private static boolean canOrder(Object ani, Object battle, Object actor) throws Exception {
        return actor != null && !(Boolean) invoke(battle, "isRemoteWaiting")
                && !(Boolean) invoke(ani, "isTag", TAG_ALL_END) && !(Boolean) invoke(ani, "isTag", TAG_PLAN_END)
                && invoke(battle, "getPlanData", ((Number) get(actor, "position")).intValue()) == null
                && (Boolean) invoke(battle, "isValidBattlePlayer", actor);
    }

    private static void checkTarget(Object battle, int target) throws Exception {
        for (Object unit : (Object[]) get(battle, "playerList")) {
            if (unit != null && ((Number) get(unit, "position")).intValue() == target) {
                return;
            }
        }
        throw new IllegalArgumentException("khong co muc tieu " + target);
    }

    private static List<Object> skillList(Object actor) throws Exception {
        List<Object> out = new ArrayList<Object>();
        Vector<?> list = actor == null ? null : (Vector<?>) get(actor, "skillList");
        if (list != null) {
            for (Object skill : list) {
                if (skill != null) {
                    out.add(skill);
                }
            }
        }
        return out;
    }

    private Map<String, Object> unit(Object u) throws Exception {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("position", get(u, "position"));
        m.put("name", invoke(u, "getName"));
        m.put("hp", get(u, "hp"));
        m.put("hpMax", get(u, "hpMax"));
        m.put("mp", get(u, "mp"));
        m.put("mpMax", get(u, "mpMax"));
        m.put("dead", invoke(u, "isDead"));
        m.put("me", u == get(game.type("com.hz.main.GameWorld"), "myPlayer"));
        return m;
    }
}
