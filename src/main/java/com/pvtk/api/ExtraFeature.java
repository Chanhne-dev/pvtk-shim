package com.pvtk.api;

import java.util.Map;

/** Nhom co san "ui" va "info". */
final class ExtraFeature implements Feature {
    private final String name;
    private UiApi ui;
    private InfoApi info;
    private MissionApi mission;

    ExtraFeature(String name) {
        this.name = name;
    }

    public String name() {
        return name;
    }

    public void init(ApiContext context) {
        ui = context.game().ui();
        info = context.game().info();
        mission = context.game().mission();
    }

    public String handle(String action, Map<String, String> p) throws Exception {
        if (name.equals("mission")) {
            if (action.equals("list")) {
                return GameFeature.json(mission.list());
            } else if (action.equals("offers")) {
                return GameFeature.json(mission.offers(GameFeature.number(p, "npc")));
            } else if (action.equals("accept")) {
                return "{\"ok\":" + mission.accept(GameFeature.number(p, "npc"), GameFeature.number(p, "mission")) + "}";
            } else if (action.equals("submit")) {
                return "{\"ok\":" + mission.submit(GameFeature.number(p, "npc"), GameFeature.number(p, "mission"),
                        p.containsKey("reward") ? GameFeature.number(p, "reward") : -1) + "}";
            } else if (action.equals("path")) {
                return "{\"ok\":" + mission.path(GameFeature.number(p, "mission")) + "}";
            }
        } else if (name.equals("info")) {
            if (action.equals("status")) {
                return GameFeature.json(info.status());
            } else if (action.equals("char")) {
                return GameFeature.json(info.character());
            } else if (action.equals("missions")) {
                return GameFeature.json(info.missions());
            } else if (action.equals("events")) {
                return GameFeature.json(info.events(p.containsKey("since") ? Long.parseLong(p.get("since")) : 0));
            }
        } else if (action.equals("menu")) {
            return GameFeature.json(ui.menu());
        } else if (action.equals("choose")) {
            ui.choose(GameFeature.number(p, "index"));
            return "{\"ok\":true}";
        } else if (action.equals("confirm")) {
            return "{\"ok\":" + ui.confirm(GameFeature.number(p, "yes") != 0) + "}";
        } else if (action.equals("widgets")) {
            return GameFeature.json(ui.widgets());
        } else if (action.equals("screenshot")) {
            return "{\"png\":\"" + ui.screenshot() + "\"}";
        } else if (action.equals("tap")) {
            ui.tap(GameFeature.number(p, "x"), GameFeature.number(p, "y"));
            return "{\"ok\":true}";
        } else if (action.equals("click")) {
            return "{\"ok\":" + ui.click(p.get("text")) + "}";
        } else if (action.equals("key")) {
            ui.key(GameFeature.number(p, "code"));
            return "{\"ok\":true}";
        } else if (action.equals("close")) {
            ui.close();
            return "{\"ok\":true}";
        }
        throw new IllegalArgumentException("khong co hanh dong " + action);
    }
}
