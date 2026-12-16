package com.pvtk.desktop;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Vector;

/**
 * Chan doan UI: in cay widget cua cac UIHandler dang mo (qua reflection, chi doc).
 * Tu chay 1 lan khi paint nem loi (ArrayIndexOutOfBounds...), va khi bam F11.
 */
public final class UiProbe {
    private static boolean done;

    private UiProbe() {
    }

    public static synchronized void onPaintError(Throwable t) {
        if (done) {
            return;
        }
        done = true;
        dump("paint loi: " + t);
    }

    public static void dump(String why) {
        StringBuilder sb = new StringBuilder("===== UI PROBE (" + why + ") =====\n");
        try {
            Class<?> uh = Class.forName("com.hz.ui.UIHandler", true, Main.gameLoader != null ? Main.gameLoader : UiProbe.class.getClassLoader());
            Field f = uh.getDeclaredField("uiList");
            f.setAccessible(true);
            Vector<?> list = (Vector<?>) f.get(null);
            sb.append("uiList.size=").append(list == null ? -1 : list.size()).append('\n');
            if (list != null) {
                for (int i = 0; i < list.size(); i++) {
                    Object h = list.elementAt(i);
                    if (h == null) {
                        continue;
                    }
                    Object type = call(h, "getType");
                    sb.append("UI#").append(i).append(" type=").append(type).append('\n');
                    Object frame = get(h, "uiFrame");
                    walk(frame, 1, sb);
                }
            }
        } catch (Throwable e) {
            sb.append("probe loi: ").append(e).append('\n');
        }
        sb.append("===== HET UI PROBE =====");
        System.err.println(sb);
    }

    private static void walk(Object w, int depth, StringBuilder sb) {
        if (w == null || depth > 12) {
            return;
        }
        for (int i = 0; i < depth; i++) {
            sb.append("  ");
        }
        sb.append(w.getClass().getSimpleName());
        sb.append(" show=").append(call(w, "isShow"));
        int[] vm = (int[]) get(w, "vmData");
        if (vm != null && vm.length > 7) {
            sb.append(" pos=").append(vm[6]).append(',').append(vm[7]);
            sb.append(" size=").append(vm[4]).append('x').append(vm[5]);
        }
        sb.append(" colorTable=").append(len(get(w, "colorTable")));
        sb.append(" frag=").append(arr(get(w, "fragmentTable")));
        sb.append(" focusFrag=").append(arr(get(w, "focusFragmentTable")));
        sb.append(" shade=").append(len(get(w, "shadeColorTable")));
        sb.append('\n');
        Object ch = get(w, "children");
        if (ch instanceof Vector) {
            Vector<?> v = (Vector<?>) ch;
            for (int i = 0; i < v.size(); i++) {
                walk(v.elementAt(i), depth + 1, sb);
            }
        }
    }

    private static String len(Object o) {
        return o == null ? "null" : String.valueOf(((int[]) o).length);
    }

    private static String arr(Object o) {
        if (o == null) {
            return "null";
        }
        int[] a = (int[]) o;
        StringBuilder sb = new StringBuilder("[").append(a.length).append(':');
        for (int i = 0; i < a.length && i < 8; i++) {
            sb.append(i == 0 ? "" : ",").append(a[i]);
        }
        return sb.append(a.length > 8 ? ",..]" : "]").toString();
    }

    private static Object call(Object o, String name) {
        try {
            for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) {
                try {
                    Method m = c.getDeclaredMethod(name);
                    m.setAccessible(true);
                    return m.invoke(o);
                } catch (NoSuchMethodException e) {
                    // thu lop cha
                }
            }
        } catch (Throwable e) {
            return "?" + e;
        }
        return "n/a";
    }

    /** Doc field theo ten, tim trong ca lop cha; GLinePanel co colorTable rieng nen uu tien lop con. */
    private static Object get(Object o, String name) {
        for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(o);
            } catch (NoSuchFieldException e) {
                // thu lop cha
            } catch (Throwable e) {
                return null;
            }
        }
        return null;
    }
}
