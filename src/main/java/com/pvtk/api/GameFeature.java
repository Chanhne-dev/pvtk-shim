package com.pvtk.api;

import java.util.List;
import java.util.Map;

/** Nhom co san "game": POST /api/game/{action} goi {@link GameApi}. */
final class GameFeature implements Feature {
    private GameApi game;

    public String name() {
        return "game";
    }

    public void init(ApiContext context) {
        game = context.game();
    }

    public String handle(String action, Map<String, String> p) throws Exception {
        if (action.equals("state")) {
            return json(game.state());
        } else if (action.equals("npcs")) {
            return json(game.npcs());
        } else if (action.equals("bag")) {
            return json(game.bag());
        } else if (action.equals("equipment")) {
            return json(game.equipment());
        }
        boolean ok = true;
        if (action.equals("move")) {
            ok = game.moveTo(number(p, "x"), number(p, "y"));
        } else if (action.equals("go")) {
            game.go(number(p, "map"), number(p, "npc"));
        } else if (action.equals("stop")) {
            game.stop();
        } else if (action.equals("talk")) {
            ok = game.talk(number(p, "npc"));
        } else if (action.equals("open-bag")) {
            ok = game.openBag();
        } else if (action.equals("equip")) {
            ok = game.equip(number(p, "slot"));
        } else if (action.equals("unequip")) {
            ok = game.unequip(number(p, "slot"));
        } else if (action.equals("use")) {
            ok = game.use(number(p, "slot"));
        } else if (action.equals("sell")) {
            ok = game.sell(number(p, "slot"), p.containsKey("quantity") ? number(p, "quantity") : 0);
        } else {
            throw new IllegalArgumentException("khong co hanh dong " + action);
        }
        return "{\"ok\":" + ok + "}";
    }

    static int number(Map<String, String> p, String key) {
        String v = p.get(key);
        if (v == null) {
            throw new IllegalArgumentException("thieu " + key);
        }
        return Integer.parseInt(v.trim());
    }

    static String json(Object v) {
        if (v == null || v instanceof Number || v instanceof Boolean) {
            return String.valueOf(v);
        }
        StringBuilder s = new StringBuilder();
        if (v instanceof Map) {
            for (Map.Entry<?, ?> e : ((Map<?, ?>) v).entrySet()) {
                s.append(s.length() == 0 ? "" : ",").append(json(String.valueOf(e.getKey()))).append(':')
                        .append(json(e.getValue()));
            }
            return "{" + s + "}";
        }
        if (v instanceof List) {
            for (Object o : (List<?>) v) {
                s.append(s.length() == 0 ? "" : ",").append(json(o));
            }
            return "[" + s + "]";
        }
        for (char c : v.toString().toCharArray()) {
            if (c == '"' || c == '\\') {
                s.append('\\').append(c);
            } else if (c < 32) {
                s.append(String.format("\\u%04x", (int) c));
            } else {
                s.append(c);
            }
        }
        return "\"" + s + "\"";
    }
}
