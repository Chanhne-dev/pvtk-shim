package com.pvtk.api;

import java.util.Map;

/** Nhom co san "login": POST /api/login/{start|servers|select|characters|character|ping}. */
final class LoginFeature implements Feature {
    private GameApi game;

    public String name() {
        return "login";
    }

    public void init(ApiContext context) {
        game = context.game();
    }

    public String handle(String action, Map<String, String> p) throws Exception {
        if (action.equals("start")) {
            return "{\"ok\":" + game.login(p.get("account"), p.get("password")) + "}";
        } else if (action.equals("servers")) {
            return GameFeature.json(game.servers());
        } else if (action.equals("select")) {
            return "{\"ok\":" + game.selectServer(p.get("line")) + "}";
        } else if (action.equals("characters")) {
            return GameFeature.json(game.characters());
        } else if (action.equals("character")) {
            return "{\"ok\":" + game.selectCharacter(p.get("character")) + "}";
        } else if (action.equals("ping")) {
            return Ping.json(p.get("server"));
        }
        throw new IllegalArgumentException("khong co hanh dong " + action);
    }
}
