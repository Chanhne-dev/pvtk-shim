package com.pvtk.api;

import java.util.Map;

/**
 * Mot nhom tinh nang do plugin cung cap. Ten nhom la mot trong {@link ApiServer#FEATURES}.
 * Khai bao lop trong META-INF/services/com.pvtk.api.Feature cua jar roi dat jar vao userdata/plugins/.
 */
public interface Feature {
    /** Vi du "move"; yeu cau POST /api/move/{action} se toi day. */
    String name();

    /** Goi mot lan khi nap plugin. */
    default void init(ApiContext context) {
    }

    /**
     * Chay tren luong cua API (khong phai luong game): tu dong bo khi doc/ghi trang thai game.
     *
     * @return chuoi JSON tra ve cho ben goi
     * @throws IllegalArgumentException tham so sai (HTTP 400)
     */
    String handle(String action, Map<String, String> params) throws Exception;
}
