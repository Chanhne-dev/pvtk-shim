package android.support.v4.view;

/** Chi gom hang so (code game dung SOURCE_CLASS_MASK = 255 lam mat na bit). */
public final class InputDeviceCompat {
    public static final int SOURCE_CLASS_MASK = 0x000000ff;
    public static final int SOURCE_CLASS_NONE = 0x00000000;
    public static final int SOURCE_CLASS_BUTTON = 0x00000001;
    public static final int SOURCE_CLASS_POINTER = 0x00000002;
    public static final int SOURCE_CLASS_TRACKBALL = 0x00000004;
    public static final int SOURCE_CLASS_POSITION = 0x00000008;
    public static final int SOURCE_CLASS_JOYSTICK = 0x00000010;
    public static final int SOURCE_ANY = 0xffffff00;
    public static final int SOURCE_UNKNOWN = 0x00000000;
    public static final int SOURCE_KEYBOARD = 0x00000101;
    public static final int SOURCE_DPAD = 0x00000201;
    public static final int SOURCE_GAMEPAD = 0x00000401;
    public static final int SOURCE_TOUCHSCREEN = 0x00001002;
    public static final int SOURCE_MOUSE = 0x00002002;
    public static final int SOURCE_STYLUS = 0x00004002;
    public static final int SOURCE_TRACKBALL = 0x00010004;
    public static final int SOURCE_TOUCHPAD = 0x00100008;
    public static final int SOURCE_TOUCH_NAVIGATION = 0x00200000;
    public static final int SOURCE_JOYSTICK = 0x01000010;
    public static final int KEYBOARD_TYPE_NONE = 0;
    public static final int KEYBOARD_TYPE_NON_ALPHABETIC = 1;
    public static final int KEYBOARD_TYPE_ALPHABETIC = 2;

    private InputDeviceCompat() {
    }
}
