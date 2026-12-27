package org.json;

/** Ban rut gon cua org.json (Android co san, JDK desktop khong co). */
public class JSONException extends Exception {
    public JSONException(String s) {
        super(s);
    }
}
