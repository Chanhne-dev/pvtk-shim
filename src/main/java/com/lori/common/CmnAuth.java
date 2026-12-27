package com.lori.common;

/**
 * Dang nhap tai khoan CMN (SDK PVTK2). May chu xac thuc cua SDK: id.cmn.vn / apisdk.cmn.vn (HTTPS, da thay trong goi bat).
 * Noi dung request/response chua biet (HTTPS) nen CHUA goi duoc; lop nay tra loi co ma loi ro rang.
 * Khi biet API (tu online.cmn.sdk trong classes.dex hoac mitmproxy), chi can viet lai login().
 */
public final class CmnAuth {
    public static final class AuthException extends Exception {
        public final String code;

        public AuthException(String code, String msg) {
            super(msg);
            this.code = code;
        }
    }

    private CmnAuth() {
    }

    /** Tra ve access token, hoac nem AuthException(ma loi, nguyen nhan). */
    public static String login(String user, String pass) throws AuthException {
        if (user == null || user.length() == 0) {
            throw new AuthException("E_EMPTY_USER", "chưa nhập tài khoản");
        }
        if (pass == null || pass.length() == 0) {
            throw new AuthException("E_EMPTY_PASS", "chưa nhập mật khẩu");
        }
        throw new AuthException("E_NO_API", "bản desktop chưa biết API xác thực của SDK (id.cmn.vn dùng HTTPS). "
                + "Hãy dùng \"Dán access token\".");
    }
}
