package com.pvtk.api;

import java.util.Map;

/** Nhom co san "combat": POST /api/combat/{action} goi {@link CombatApi}. */
final class CombatFeature implements Feature {
    private CombatApi combat;

    public String name() {
        return "combat";
    }

    public void init(ApiContext context) {
        combat = context.game().combat();
    }

    public String handle(String action, Map<String, String> p) throws Exception {
        if (action.equals("state")) {
            return GameFeature.json(combat.state());
        } else if (action.equals("skills")) {
            return GameFeature.json(combat.skills());
        } else if (action.equals("attack")) {
            combat.attack(GameFeature.number(p, "target"));
        } else if (action.equals("skill")) {
            combat.skill(GameFeature.number(p, "skill"), GameFeature.number(p, "target"));
        } else if (action.equals("item")) {
            combat.item(GameFeature.number(p, "slot"), GameFeature.number(p, "target"));
        } else if (action.equals("escape")) {
            combat.escape();
        } else if (action.equals("auto")) {
            combat.auto(GameFeature.number(p, "on") != 0);
        } else {
            throw new IllegalArgumentException("khong co hanh dong " + action);
        }
        return "{\"ok\":true}";
    }
}
