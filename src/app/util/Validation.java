package app.util;

import java.text.Normalizer;
import java.util.regex.Pattern;

/**
 * Cac ham kiem tra du lieu va chuan hoa chuoi dung chung.
 */
public class Validation {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern USERNAME_PATTERN =
            Pattern.compile("^[A-Za-z0-9_.-]{3,50}$");
    private static final Pattern DIACRITICS =
            Pattern.compile("\\p{InCombiningDiacriticalMarks}+");

    public static boolean soDienThoai(String s) {
        if (s == null) return false;
        String v = s.trim();
        return v.length() >= 9 && v.length() <= 11 && v.chars().allMatch(Character::isDigit);
    }

    public static boolean email(String s) {
        if (s == null) return false;
        String v = s.trim();
        return !v.isEmpty() && v.length() <= 100 && EMAIL_PATTERN.matcher(v).matches();
    }

    public static boolean tenDangNhap(String s) {
        if (s == null) return false;
        return USERNAME_PATTERN.matcher(s.trim()).matches();
    }

    public static boolean matKhau(String s) {
        return s != null && s.length() >= 6 && s.length() <= 255;
    }

    public static boolean hoTen(String s) {
        if (s == null) return false;
        String v = s.trim();
        return !v.isEmpty() && v.length() <= 100;
    }

    /** Chuyen chuoi thanh chu thuong khong dau de tim kiem tieng Viet. */
    public static String khongDau(String s) {
        if (s == null) return "";
        String norm = Normalizer.normalize(s.toLowerCase().replace('đ', 'd'), Normalizer.Form.NFD);
        return DIACRITICS.matcher(norm).replaceAll("");
    }
}
