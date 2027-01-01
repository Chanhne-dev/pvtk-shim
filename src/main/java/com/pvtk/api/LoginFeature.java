package com.pvtk.api;

import java.util.Map;

/** Nhom co san "login": POST /api/login/start (account, password). */
final class LoginFeature implements Feature {
    private GameApi game;

    public String name() {
        return "login";
    }

    public void init(ApiContext context) {
        game = context.game();
    }

    public String handle(String action, Map<String, String> p) throws Exception {
        if (!action.equals("start")) {
            throw new IllegalArgumentException("khong co hanh dong " + action);
        }
        return "{\"ok\":" + game.login(p.get("account"), p.get("password")) + "}";
    }
}
