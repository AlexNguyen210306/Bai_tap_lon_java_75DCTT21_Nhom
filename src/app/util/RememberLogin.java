package app.util;

import java.util.prefs.Preferences;

/**
 * Luu va doc "Nho dang nhap" don gian bang Java Preferences.
 */
public class RememberLogin {
    private static final Preferences PREF = Preferences.userNodeForPackage(RememberLogin.class);
    private static final String KEY_USER = "remember_user";
    private static final String KEY_ON = "remember_on";

    public static void luu(String tenDangNhap) {
        if (tenDangNhap == null || tenDangNhap.isBlank()) {
            xoa();
            return;
        }
        PREF.put(KEY_USER, tenDangNhap.trim());
        PREF.putBoolean(KEY_ON, true);
    }

    public static void xoa() {
        PREF.remove(KEY_USER);
        PREF.putBoolean(KEY_ON, false);
    }

    public static boolean dangBat() {
        return PREF.getBoolean(KEY_ON, false);
    }

    public static String getTenDangNhap() {
        return PREF.get(KEY_USER, "");
    }
}
