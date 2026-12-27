package org.json;

import java.util.ArrayList;
import java.util.List;

/** Ban rut gon cua org.json.JSONArray (tuong thich API Android). */
public class JSONArray {
    private final List<Object> list = new ArrayList<Object>();

    public JSONArray() {
    }

    public JSONArray(String json) throws JSONException {
        Object v = new JSONObject.Parser(json).parseValue();
        if (!(v instanceof JSONArray)) {
            throw new JSONException("Value is not a JSONArray: " + json);
        }
        list.addAll(((JSONArray) v).list);
    }

    public int length() {
        return list.size();
    }

    public JSONArray put(Object v) {
        list.add(v);
        return this;
    }

    public JSONArray put(boolean v) {
        return put(Boolean.valueOf(v));
    }

    public JSONArray put(int v) {
        return put(Integer.valueOf(v));
    }

    public JSONArray put(long v) {
        return put(Long.valueOf(v));
    }

    public JSONArray put(double v) {
        return put(Double.valueOf(v));
    }

    public Object opt(int i) {
        return i >= 0 && i < list.size() ? list.get(i) : null;
    }

    public Object get(int i) throws JSONException {
        Object v = opt(i);
        if (v == null) {
            throw new JSONException("Index " + i + " out of range");
        }
        return v;
    }

    public boolean isNull(int i) {
        Object v = opt(i);
        return v == null || v == JSONObject.NULL;
    }

    public String optString(int i) {
        return optString(i, "");
    }

    public String optString(int i, String d) {
        Object v = opt(i);
        return (v == null || v == JSONObject.NULL) ? d : String.valueOf(v);
    }

    public String getString(int i) throws JSONException {
        return String.valueOf(get(i));
    }

    public int optInt(int i) {
        return optInt(i, 0);
    }

    public int optInt(int i, int d) {
        Object v = opt(i);
        if (v instanceof Number) {
            return ((Number) v).intValue();
        }
        try {
            return v == null ? d : (int) Double.parseDouble(String.valueOf(v));
        } catch (NumberFormatException e) {
            return d;
        }
    }

    public int getInt(int i) throws JSONException {
        Object v = get(i);
        if (v instanceof Number) {
            return ((Number) v).intValue();
        }
        try {
            return (int) Double.parseDouble(String.valueOf(v));
        } catch (NumberFormatException e) {
            throw new JSONException("Value at " + i + " is not a number");
        }
    }

    public long optLong(int i) {
        Object v = opt(i);
        return v instanceof Number ? ((Number) v).longValue() : 0L;
    }

    public double optDouble(int i) {
        Object v = opt(i);
        return v instanceof Number ? ((Number) v).doubleValue() : Double.NaN;
    }

    public boolean optBoolean(int i) {
        Object v = opt(i);
        return v instanceof Boolean && ((Boolean) v).booleanValue();
    }

    public JSONObject optJSONObject(int i) {
        Object v = opt(i);
        return v instanceof JSONObject ? (JSONObject) v : null;
    }

    public JSONObject getJSONObject(int i) throws JSONException {
        Object v = get(i);
        if (v instanceof JSONObject) {
            return (JSONObject) v;
        }
        throw new JSONException("Value at " + i + " is not a JSONObject");
    }

    public JSONArray optJSONArray(int i) {
        Object v = opt(i);
        return v instanceof JSONArray ? (JSONArray) v : null;
    }

    public JSONArray getJSONArray(int i) throws JSONException {
        Object v = get(i);
        if (v instanceof JSONArray) {
            return (JSONArray) v;
        }
        throw new JSONException("Value at " + i + " is not a JSONArray");
    }

    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            JSONObject.write(sb, list.get(i));
        }
        return sb.append(']').toString();
    }

    public String toString(int indent) {
        return toString();
    }
}
