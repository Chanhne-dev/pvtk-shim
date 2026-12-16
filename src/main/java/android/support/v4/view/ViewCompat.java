package android.support.v4.view;

/** Chi gom hang so (code game dung ViewCompat.MEASURED_STATE_MASK lam mau den 0xFF000000). */
public final class ViewCompat {
    public static final int MEASURED_SIZE_MASK = 0x00ffffff;
    public static final int MEASURED_STATE_MASK = 0xff000000;
    public static final int MEASURED_HEIGHT_STATE_SHIFT = 16;
    public static final int MEASURED_STATE_TOO_SMALL = 0x01000000;

    private ViewCompat() {
    }
}
