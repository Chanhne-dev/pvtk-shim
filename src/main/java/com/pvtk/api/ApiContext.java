package com.pvtk.api;

import java.io.File;

/** Nhung gi plugin duoc cung cap. */
public final class ApiContext {
    private final ClassLoader gameLoader;
    private final File dataDir;

    ApiContext(ClassLoader gameLoader, File dataDir) {
        this.gameLoader = gameLoader;
        this.dataDir = dataDir;
    }

    /** Nap lop game (com.hz.*) bang loader nay de dung chung trang thai voi game dang chay. */
    public ClassLoader gameLoader() {
        return gameLoader;
    }

    /** Di chuyen, tui do, vat pham, NPC (xem docs/API.md). */
    public GameApi game() {
        return new GameApi(gameLoader);
    }

    /** Thu muc userdata. */
    public File dataDir() {
        return dataDir;
    }
}
