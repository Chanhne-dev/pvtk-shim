package org.json;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/** Ban rut gon cua org.json.JSONObject (tuong thich API Android). */
public class JSONObject {
    public static final Object NULL = new Object() {
        public boolean equals(Object o) {
            return o == this || o == null;
        }

        public String toString() {
            return "null";
        }
    };

    private final Map<String, Object> map = new LinkedHashMap<String, Object>();

    public JSONObject() {
    }

    public JSONObject(String json) throws JSONException {
        Object v = new Parser(json).parseValue();
        if (!(v instanceof JSONObject)) {
            throw new JSONException("Value is not a JSONObject: " + json);
        }
        map.putAll(((JSONObject) v).map);
    }

    public JSONObject(Map<?, ?> m) {
        for (Map.Entry<?, ?> e : m.entrySet()) {
            map.put(String.valueOf(e.getKey()), e.getValue());
        }
    }

    public int length() {
        return map.size();
    }

    public JSONObject put(String k, Object v) throws JSONException {
        if (k == null) {
            throw new JSONException("Names must be non-null");
        }
        if (v == null) {
            map.remove(k);
        } else {
            map.put(k, v);
        }
        return this;
    }

    public JSONObject put(String k, boolean v) throws JSONException {
        return put(k, Boolean.valueOf(v));
    }

    public JSONObject put(String k, int v) throws JSONException {
        return put(k, Integer.valueOf(v));
    }

    public JSONObject put(String k, long v) throws JSONException {
        return put(k, Long.valueOf(v));
    }

    public JSONObject put(String k, double v) throws JSONException {
        return put(k, Double.valueOf(v));
    }

    public JSONObject putOpt(String k, Object v) throws JSONException {
        return (k == null || v == null) ? this : put(k, v);
    }

    public Object remove(String k) {
        return map.remove(k);
    }

    public boolean has(String k) {
        return map.containsKey(k);
    }

    public boolean isNull(String k) {
        Object v = map.get(k);
        return v == null || v == NULL;
    }

    public Object opt(String k) {
        return map.get(k);
    }

    public Object get(String k) throws JSONException {
        Object v = map.get(k);
        if (v == null) {
            throw new JSONException("No value for " + k);
        }
        return v;
    }

    public String optString(String k) {
        return optString(k, "");
    }

    public String optString(String k, String d) {
        Object v = map.get(k);
        return (v == null || v == NULL) ? d : String.valueOf(v);
    }

    public String getString(String k) throws JSONException {
        return String.valueOf(get(k));
    }

    public int optInt(String k) {
        return optInt(k, 0);
    }

    public int optInt(String k, int d) {
        return (int) optLong(k, d);
    }

    public int getInt(String k) throws JSONException {
        return (int) getLong(k);
    }

    public long optLong(String k) {
        return optLong(k, 0L);
    }

    public long optLong(String k, long d) {
        Object v = map.get(k);
        if (v instanceof Number) {
            return ((Number) v).longValue();
        }
        if (v instanceof String) {
            try {
                return (long) Double.parseDouble((String) v);
            } catch (NumberFormatException e) {
                return d;
            }
        }
        return d;
    }

    public long getLong(String k) throws JSONException {
        Object v = get(k);
        if (v instanceof Number) {
            return ((Number) v).longValue();
        }
        try {
            return (long) Double.parseDouble(String.valueOf(v));
        } catch (NumberFormatException e) {
            throw new JSONException("Value for " + k + " is not a number");
        }
    }

    public double optDouble(String k) {
        return optDouble(k, Double.NaN);
    }

    public double optDouble(String k, double d) {
        Object v = map.get(k);
        if (v instanceof Number) {
            return ((Number) v).doubleValue();
        }
        try {
            return v == null ? d : Double.parseDouble(String.valueOf(v));
        } catch (NumberFormatException e) {
            return d;
        }
    }

    public double getDouble(String k) throws JSONException {
        double d = optDouble(k, Double.NaN);
        if (Double.isNaN(d)) {
            throw new JSONException("Value for " + k + " is not a number");
        }
        return d;
    }

    public boolean optBoolean(String k) {
        return optBoolean(k, false);
    }

    public boolean optBoolean(String k, boolean d) {
        Object v = map.get(k);
        if (v instanceof Boolean) {
            return ((Boolean) v).booleanValue();
        }
        if (v instanceof String) {
            return "true".equalsIgnoreCase((String) v);
        }
        return d;
    }

    public boolean getBoolean(String k) throws JSONException {
        Object v = get(k);
        if (v instanceof Boolean) {
            return ((Boolean) v).booleanValue();
        }
        throw new JSONException("Value for " + k + " is not a boolean");
    }

    public JSONObject optJSONObject(String k) {
        Object v = map.get(k);
        return v instanceof JSONObject ? (JSONObject) v : null;
    }

    public JSONObject getJSONObject(String k) throws JSONException {
        Object v = get(k);
        if (v instanceof JSONObject) {
            return (JSONObject) v;
        }
        throw new JSONException("Value for " + k + " is not a JSONObject");
    }

    public JSONArray optJSONArray(String k) {
        Object v = map.get(k);
        return v instanceof JSONArray ? (JSONArray) v : null;
    }

    public JSONArray getJSONArray(String k) throws JSONException {
        Object v = get(k);
        if (v instanceof JSONArray) {
            return (JSONArray) v;
        }
        throw new JSONException("Value for " + k + " is not a JSONArray");
    }

    public Iterator<String> keys() {
        return map.keySet().iterator();
    }

    public JSONArray names() {
        if (map.isEmpty()) {
            return null;
        }
        JSONArray a = new JSONArray();
        for (String k : map.keySet()) {
            a.put(k);
        }
        return a;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Object> e : map.entrySet()) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            quote(sb, e.getKey());
            sb.append(':');
            write(sb, e.getValue());
        }
        return sb.append('}').toString();
    }

    public String toString(int indent) {
        return toString();
    }

    static void write(StringBuilder sb, Object v) {
        if (v == null || v == NULL) {
            sb.append("null");
        } else if (v instanceof Number || v instanceof Boolean || v instanceof JSONObject || v instanceof JSONArray) {
            sb.append(v);
        } else {
            quote(sb, String.valueOf(v));
        }
    }

    static void quote(StringBuilder sb, String s) {
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        sb.append('"');
    }

    /** Bo phan tich JSON toi thieu. */
    static final class Parser {
        private final String s;
        private int p;

        Parser(String s) {
            this.s = s == null ? "" : s;
        }

        private void ws() {
            while (p < s.length() && Character.isWhitespace(s.charAt(p))) {
                p++;
            }
        }

        Object parseValue() throws JSONException {
            ws();
            if (p >= s.length()) {
                throw new JSONException("End of input");
            }
            char c = s.charAt(p);
            if (c == '{') {
                p++;
                JSONObject o = new JSONObject();
                ws();
                if (p < s.length() && s.charAt(p) == '}') {
                    p++;
                    return o;
                }
                while (true) {
                    ws();
                    Object k = parseValue();
                    ws();
                    if (p >= s.length() || s.charAt(p) != ':') {
                        throw new JSONException("Expected ':' at " + p);
                    }
                    p++;
                    Object v = parseValue();
                    o.map.put(String.valueOf(k), v == null ? NULL : v);
                    ws();
                    if (p < s.length() && s.charAt(p) == ',') {
                        p++;
                        continue;
                    }
                    if (p < s.length() && s.charAt(p) == '}') {
                        p++;
                        return o;
                    }
                    throw new JSONException("Unterminated object at " + p);
                }
            }
            if (c == '[') {
                p++;
                JSONArray a = new JSONArray();
                ws();
                if (p < s.length() && s.charAt(p) == ']') {
                    p++;
                    return a;
                }
                while (true) {
                    Object v = parseValue();
                    a.put(v == null ? NULL : v);
                    ws();
                    if (p < s.length() && s.charAt(p) == ',') {
                        p++;
                        continue;
                    }
                    if (p < s.length() && s.charAt(p) == ']') {
                        p++;
                        return a;
                    }
                    throw new JSONException("Unterminated array at " + p);
                }
            }
            if (c == '"' || c == '\'') {
                p++;
                StringBuilder sb = new StringBuilder();
                while (p < s.length() && s.charAt(p) != c) {
                    char ch = s.charAt(p++);
                    if (ch == '\\' && p < s.length()) {
                        char e = s.charAt(p++);
                        switch (e) {
                            case 'n':
                                sb.append('\n');
                                break;
                            case 'r':
                                sb.append('\r');
                                break;
                            case 't':
                                sb.append('\t');
                                break;
                            case 'b':
                                sb.append('\b');
                                break;
                            case 'f':
                                sb.append('\f');
                                break;
                            case 'u':
                                if (p + 4 > s.length()) {
                                    throw new JSONException("Bad unicode escape");
                                }
                                sb.append((char) Integer.parseInt(s.substring(p, p + 4), 16));
                                p += 4;
                                break;
                            default:
                                sb.append(e);
                        }
                    } else {
                        sb.append(ch);
                    }
                }
                if (p >= s.length()) {
                    throw new JSONException("Unterminated string");
                }
                p++;
                return sb.toString();
            }
            int st = p;
            while (p < s.length() && ",:]} \t\r\n".indexOf(s.charAt(p)) < 0) {
                p++;
            }
            String t = s.substring(st, p);
            if (t.length() == 0) {
                throw new JSONException("Unexpected character at " + p);
            }
            if (t.equals("true")) {
                return Boolean.TRUE;
            }
            if (t.equals("false")) {
                return Boolean.FALSE;
            }
            if (t.equals("null")) {
                return NULL;
            }
            try {
                if (t.indexOf('.') < 0 && t.indexOf('e') < 0 && t.indexOf('E') < 0) {
                    long l = Long.parseLong(t);
                    return (l == (int) l) ? (Object) Integer.valueOf((int) l) : (Object) Long.valueOf(l);
                }
                return Double.valueOf(t);
            } catch (NumberFormatException e) {
                return t;
            }
        }
    }
}
