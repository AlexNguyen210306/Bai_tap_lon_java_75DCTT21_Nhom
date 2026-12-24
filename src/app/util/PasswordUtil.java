package app.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

public class PasswordUtil {
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String taoSalt() {
        byte[] bytes = new byte[6];
        RANDOM.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    public static String bam(String salt, String matKhau) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] b = md.digest((salt + matKhau).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(b);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static boolean kiemTra(String salt, String matKhauLuu, String matKhauNhap) {
        if (matKhauLuu == null || matKhauNhap == null) return false;
        String thucTe = bam(salt == null ? "" : salt, matKhauNhap);
        return thucTe.equalsIgnoreCase(matKhauLuu.trim());
    }
}
