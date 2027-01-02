package com.pvtk.api;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import java.util.concurrent.Callable;

/**
 * Dieu khien nhan vat bang chinh cac ham cua game. Goi duoc tu moi luong: viec duoc chuyen sang luong game.
 * Chua vao game thi nem IllegalStateException; tham so sai thi nem IllegalArgumentException.
 * Ham tra false: game tu choi (game tu hien thong bao neu co).
 */
public final class GameApi {
    private static final byte BAG_SCREEN = 1; // menu "tui do" cua game goi createBagOperateUI(1, ...)
    private static final byte LOGIN = 0; // GameWorld.LOGIN
    private static final int STAGE_MAIN_MENU = 5; // GameWorld.STAGE_MAIN_MENU
    private final ClassLoader loader;

    public GameApi(ClassLoader gameLoader) {
        this.loader = gameLoader;
    }

    /**
     * Dang nhap tu man hinh chinh. false neu server tu choi (game hien thong bao). Game tu luu tai khoan trong
     * thu muc du lieu nhu khi go tay.
     */
    public boolean login(final String account, final String password) throws Exception {
        if (account == null || account.isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("thieu tai khoan hoac mat khau");
        }
        return GameThread.call(new Callable<Boolean>() {
            public Boolean call() throws Exception {
                if (((Number) get(type("com.hz.main.GameCanvas"), "gStage")).intValue() != STAGE_MAIN_MENU) {
                    throw new IllegalStateException("chua o man hinh chinh");
                }
                Class<?> world = type("com.hz.main.GameWorld");
                field(world, "username").set(null, null);
                field(world, "tempUsername").set(null, account);
                field(world, "tempPassword").set(null, password);
                invoke(world, "doLoginServer", LOGIN);
                return account.equals(get(world, "username")); // game chi gan khi dang nhap thanh cong
            }
        });
    }

    /**
     * Danh sach may chu game (chi co sau khi dang nhap): key ("khuvuc/may"), area, name, state, status.
     */
    public List<Map<String, Object>> servers() throws Exception {
        return GameThread.call(new Callable<List<Map<String, Object>>>() {
            public List<Map<String, Object>> call() throws Exception {
                List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
                for (Map.Entry<String, Object[]> e : lines().entrySet()) {
                    Object line = e.getValue()[1];
                    Map<String, Object> m = new LinkedHashMap<String, Object>();
                    m.put("key", e.getKey());
                    m.put("area", get(e.getValue()[0], "name"));
                    m.put("name", get(line, "name"));
                    m.put("state", get(line, "state"));
                    m.put("status", get(line, "stateStr"));
                    out.add(m);
                }
                return out;
            }
        });
    }

    /**
     * Vao may chu da chon (toi man danh sach nhan vat). server la "key" hoac ten may trong {@link #servers()}.
     * false neu game tu choi (may dong, khong ket noi duoc...).
     */
    public boolean selectServer(final String server) throws Exception {
        if (server == null || server.trim().isEmpty()) {
            throw new IllegalArgumentException("thieu may chu");
        }
        return GameThread.call(new Callable<Boolean>() {
            public Boolean call() throws Exception {
                Map<String, Object[]> all = lines();
                Object[] found = all.get(server.trim());
                if (found == null) {
                    for (Object[] e : all.values()) {
                        if (server.trim().equalsIgnoreCase(String.valueOf(get(e[1], "name")))) {
                            if (found != null) {
                                throw new IllegalArgumentException("trung ten may chu, hay dung key");
                            }
                            found = e;
                        }
                    }
                }
                if (found == null) {
                    throw new IllegalArgumentException("khong co may chu " + server);
                }
                return (Boolean) invoke(type("com.hz.ui.UIAction"), "doPlayerListMsg", null, found[1], true);
            }
        });
    }

    /** key -> {khu vuc, may}; khu vuc khong chia may thi chinh no la may. */
    private Map<String, Object[]> lines() throws Exception {
        Vector<?> areas = (Vector<?>) get(type("com.hz.main.ServerInfo"), "gameAreaList");
        if (areas == null || areas.isEmpty()) {
            throw new IllegalStateException("chua co danh sach may chu (hay dang nhap)");
        }
        Map<String, Object[]> out = new LinkedHashMap<String, Object[]>();
        for (Object area : areas) {
            Vector<?> list = (Vector<?>) get(area, "lineList");
            if (list == null || list.isEmpty()) {
                out.put(get(area, "id") + "/0", new Object[] {area, area});
            } else {
                for (Object line : list) {
                    out.put(get(area, "id") + "/" + get(line, "id"), new Object[] {area, line});
                }
            }
        }
        return out;
    }

    /** Nhan vat cua tai khoan (o man chon nhan vat): slot, id, name, level, class, map. */
    public List<Map<String, Object>> characters() throws Exception {
        return GameThread.call(new Callable<List<Map<String, Object>>>() {
            public List<Map<String, Object>> call() throws Exception {
                List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
                List<Object> all = characterList();
                for (int slot = 0; slot < all.size(); slot++) {
                    Object c = all.get(slot);
                    Map<String, Object> m = new LinkedHashMap<String, Object>();
                    m.put("slot", slot);
                    m.put("id", invoke(c, "getId"));
                    m.put("name", invoke(c, "getName"));
                    m.put("level", get(c, "level"));
                    m.put("class", invoke(c, "getJobStr"));
                    m.put("map", invoke(c, "getMapName"));
                    out.add(m);
                }
                return out;
            }
        });
    }

    /** Vao game bang nhan vat co ten hoac id nay. Game co the hien hop xac nhan. */
    public boolean selectCharacter(final String character) throws Exception {
        if (character == null || character.trim().isEmpty()) {
            throw new IllegalArgumentException("thieu nhan vat");
        }
        return GameThread.call(new Callable<Boolean>() {
            public Boolean call() throws Exception {
                String want = character.trim();
                for (Object c : characterList()) {
                    if (want.equals(String.valueOf(invoke(c, "getId")))
                            || want.equalsIgnoreCase(String.valueOf(invoke(c, "getName")))) {
                        invoke(type("com.hz.ui.UIAction"), "doPlayerListEnterGame", c);
                        return true;
                    }
                }
                throw new IllegalArgumentException("khong co nhan vat " + want);
            }
        });
    }

    private List<Object> characterList() throws Exception {
        Vector<?> all = (Vector<?>) get(type("com.hz.main.GameCanvas"), "allPlayerList");
        if (all == null || all.isEmpty()) {
            throw new IllegalStateException("chua o man chon nhan vat");
        }
        return new ArrayList<Object>(all);
    }

    /** Tu tim duong toi NPC npcId o ban do mapId (ke ca ban do khac), nhu chuc nang chi duong cua game. */
    public void go(final int mapId, final int npcId) throws Exception {
        GameThread.call(new Callable<Object>() {
            public Object call() throws Exception {
                Object p = player();
                return invoke(type("com.hz.core.SpriteGuide"), "doSpriteGuideAutoMove", mapId, npcId, p);
            }
        });
    }

    /** Nhiem vu. */
    public MissionApi mission() {
        return new MissionApi(this);
    }

    /** Doc va bam giao dien, chup man hinh. */
    public UiApi ui() {
        return new UiApi(this);
    }

    /** Trang thai, nhan vat, nhiem vu, su kien. */
    public InfoApi info() {
        return new InfoApi(this);
    }

    /** Ra lenh trong tran danh. */
    public CombatApi combat() {
        return new CombatApi(this);
    }

    /** Ban do, toa do o va ten nhan vat. */
    public Map<String, Object> state() throws Exception {
        return GameThread.call(new Callable<Map<String, Object>>() {
            public Map<String, Object> call() throws Exception {
                Object p = player();
                Map<String, Object> m = model(p);
                Object map = map();
                m.put("mapId", get(map, "mapID"));
                m.put("map", get(map, "name"));
                m.put("mapColumns", get(map, "mapColumns"));
                m.put("mapRows", get(map, "mapRows"));
                return m;
            }
        });
    }

    /** Di bo toi o (x, y) tren ban do hien tai, nhu khi cham vao man hinh. false neu khong co duong. */
    public boolean moveTo(final int x, final int y) throws Exception {
        return GameThread.call(new Callable<Boolean>() {
            public Boolean call() throws Exception {
                Object p = player();
                Object map = map();
                if (x < 0 || y < 0 || x >= (Integer) get(map, "mapColumns") || y >= (Integer) get(map, "mapRows")) {
                    throw new IllegalArgumentException("toa do ngoai ban do");
                }
                if (!(Boolean) invoke(p, "isCanMove")) {
                    return false;
                }
                Vector<?> path = (Vector<?>) invoke(map, "findPath", invoke(p, "getGx"), invoke(p, "getGy"), x, y, 24);
                if (path == null || path.isEmpty()) {
                    return false;
                }
                Object speed = invoke(type("com.hz.main.GameWorld"), "getSpeed", p);
                Object move = invoke(type("com.hz.main.WorldPanel"), "changeDirMoveVectorToPixelMove", p,
                        ((Number) speed).intValue(), path);
                field(type("com.hz.main.WorldPanel"), "myMoveVector").set(null, move);
                return true;
            }
        });
    }

    /** Dung di. */
    public void stop() throws Exception {
        GameThread.call(new Callable<Object>() {
            public Object call() throws Exception {
                player();
                return invoke(type("com.hz.main.WorldPanel"), "clearMyMove");
            }
        });
    }

    /** NPC tren ban do: id, name, x, y. */
    public List<Map<String, Object>> npcs() throws Exception {
        return GameThread.call(new Callable<List<Map<String, Object>>>() {
            public List<Map<String, Object>> call() throws Exception {
                player();
                List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
                Object[] list = (Object[]) invoke(type("com.hz.main.GameWorld"), "getNPCList");
                if (list != null) {
                    for (Object npc : list) {
                        if (npc != null) {
                            out.add(model(npc));
                        }
                    }
                }
                return out;
            }
        });
    }

    /** Noi chuyen voi NPC (mo menu NPC cua game). Nen di toi canh NPC truoc. */
    public boolean talk(final int npcId) throws Exception {
        return GameThread.call(new Callable<Boolean>() {
            public Boolean call() throws Exception {
                player();
                Object npc = invoke(type("com.hz.main.GameWorld"), "getNpcByID", npcId);
                if (npc == null) {
                    throw new IllegalArgumentException("khong co NPC " + npcId);
                }
                return (Boolean) invoke(type("com.hz.actor.NPC"), "doNpc", npc);
            }
        });
    }

    /** Mo man hinh tui do. */
    public boolean openBag() throws Exception {
        return GameThread.call(new Callable<Boolean>() {
            public Boolean call() throws Exception {
                player();
                return invoke(type("com.hz.ui.UIHandler"), "createBagOperateUI", BAG_SCREEN, null, null) != null;
            }
        });
    }

    /** Do trong tui: slot, id, name, quantity, price. */
    public List<Map<String, Object>> bag() throws Exception {
        return GameThread.call(new Callable<List<Map<String, Object>>>() {
            public List<Map<String, Object>> call() throws Exception {
                Object p = player();
                Object bag = get(p, "bag");
                Class<?> type = type("com.hz.core.PlayerBag");
                int start = ((Number) get(type, "BAG_START")).intValue();
                int size = ((Number) get(p, "numBag")).intValue() * ((Number) get(type, "EACH_BAG_SIZE")).intValue();
                List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
                for (int slot = start; slot < start + size; slot++) {
                    Object item = invoke(bag, "getBagItemBySlotPos", (short) slot);
                    if (item != null) {
                        out.add(item(item));
                    }
                }
                return out;
            }
        });
    }

    /** Do dang mac. */
    public List<Map<String, Object>> equipment() throws Exception {
        return GameThread.call(new Callable<List<Map<String, Object>>>() {
            public List<Map<String, Object>> call() throws Exception {
                List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
                for (Object item : equipped(player())) {
                    out.add(item(item));
                }
                return out;
            }
        });
    }

    /** Mac do o o tui slot. */
    public boolean equip(final int slot) throws Exception {
        return GameThread.call(new Callable<Boolean>() {
            public Boolean call() throws Exception {
                Object p = player();
                return (Boolean) invoke(type("com.hz.main.GameWorld"), "doEquipAction", p, bagItem(p, slot));
            }
        });
    }

    /** Thao do dang mac; slot lay tu {@link #equipment()}. */
    public boolean unequip(final int slot) throws Exception {
        return GameThread.call(new Callable<Boolean>() {
            public Boolean call() throws Exception {
                Object p = player();
                for (Object item : equipped(p)) {
                    if (item != null && ((Number) get(item, "slotPos")).intValue() == slot) {
                        return (Boolean) invoke(type("com.hz.main.GameWorld"), "doUnEquipAction", p, item);
                    }
                }
                throw new IllegalArgumentException("khong co do mac o slot " + slot);
            }
        });
    }

    /** Su dung vat pham. */
    public boolean use(final int slot) throws Exception {
        return GameThread.call(new Callable<Boolean>() {
            public Boolean call() throws Exception {
                Object p = player();
                return (Boolean) invoke(type("com.hz.main.GameWorld"), "doWorldUseItemAction", p, bagItem(p, slot),
                        false);
            }
        });
    }

    /** Ban vat pham; quantity <= 0 la ban ca chong. Game van hien hop xac nhan va khoa an toan. */
    public boolean sell(final int slot, final int quantity) throws Exception {
        return GameThread.call(new Callable<Boolean>() {
            public Boolean call() throws Exception {
                Object p = player();
                Object item = bagItem(p, slot);
                int have = ((Number) get(item, "quantity")).intValue();
                if (quantity > have) {
                    throw new IllegalArgumentException("chi co " + have);
                }
                return (Boolean) invoke(type("com.hz.main.GameWorld"), "doVIPSellEquipAction", p, item,
                        (short) (quantity <= 0 ? have : quantity));
            }
        });
    }

    // ---- noi bo ----

    Class<?> type(String name) throws Exception {
        return Class.forName(name, true, loader);
    }

    Object player() throws Exception {
        Object p = get(type("com.hz.main.GameWorld"), "myPlayer");
        if (p == null || get(p, "bag") == null) {
            throw new IllegalStateException("chua vao game");
        }
        return p;
    }

    private Object map() throws Exception {
        Object map = get(type("com.hz.main.GameWorld"), "gameMap");
        if (map == null) {
            throw new IllegalStateException("chua vao ban do");
        }
        return map;
    }

    Object bagItem(Object player, int slot) throws Exception {
        Object item = invoke(get(player, "bag"), "getBagItemBySlotPos", (short) slot);
        if (item == null) {
            throw new IllegalArgumentException("o tui " + slot + " trong");
        }
        return item;
    }

    private List<Object> equipped(Object player) throws Exception {
        List<Object> out = new ArrayList<Object>();
        Vector<?> all = (Vector<?>) invoke(get(player, "bag"), "getAllEquip");
        if (all != null) {
            // getAllEquip() gom ca trang bi nam trong tui: chi lay mon o vi tri mac tren nguoi
            for (Object item : all) {
                if (item != null && (Boolean) invoke(type("com.hz.core.PlayerBag"), "isValidEquipPos",
                        ((Number) get(item, "slotPos")).shortValue())) {
                    out.add(item);
                }
            }
        }
        return out;
    }

    private Map<String, Object> model(Object m) throws Exception {
        Map<String, Object> out = new LinkedHashMap<String, Object>();
        out.put("id", invoke(m, "getId"));
        out.put("name", invoke(m, "getName"));
        out.put("x", invoke(m, "getGx"));
        out.put("y", invoke(m, "getGy"));
        return out;
    }

    private Map<String, Object> item(Object item) throws Exception {
        Map<String, Object> out = new LinkedHashMap<String, Object>();
        out.put("slot", get(item, "slotPos"));
        out.put("id", get(item, "id"));
        out.put("name", get(item, "name"));
        out.put("quantity", get(item, "quantity"));
        out.put("price", get(item, "price"));
        return out;
    }

    static Field field(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                // tim o lop cha
            }
        }
        throw new NoSuchFieldException(type.getName() + "." + name);
    }

    static Object get(Object target, String name) throws Exception {
        boolean isStatic = target instanceof Class;
        return field(isStatic ? (Class<?>) target : target.getClass(), name).get(isStatic ? null : target);
    }

    /** Goi ham theo ten va kieu tham so phu hop; target la Class thi goi ham static. */
    static Object invoke(Object target, String name, Object... args) throws Exception {
        boolean isStatic = target instanceof Class;
        for (Class<?> c = isStatic ? (Class<?>) target : target.getClass(); c != null; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                if (m.getName().equals(name) && fits(m.getParameterTypes(), args)) {
                    m.setAccessible(true);
                    try {
                        return m.invoke(isStatic ? null : target, args);
                    } catch (java.lang.reflect.InvocationTargetException e) {
                        throw new IllegalStateException("game loi khi goi " + name, e.getCause());
                    }
                }
            }
        }
        throw new NoSuchMethodException(name);
    }

    private static boolean fits(Class<?>[] types, Object[] args) {
        if (types.length != args.length) {
            return false;
        }
        for (int i = 0; i < types.length; i++) {
            Class<?> t = types[i];
            if (t.isPrimitive()) {
                t = t == int.class ? Integer.class : t == short.class ? Short.class : t == byte.class ? Byte.class
                        : t == boolean.class ? Boolean.class : Void.class;
                if (!t.isInstance(args[i])) {
                    return false;
                }
            } else if (args[i] != null && !t.isInstance(args[i])) {
                return false;
            }
        }
        return true;
    }
}
