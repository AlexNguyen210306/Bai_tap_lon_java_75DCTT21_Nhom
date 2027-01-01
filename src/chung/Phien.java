package chung;

public class Phien {

    // Thông tin người đang đăng nhập
    private static String tenDangNhap;//chỗ cất thông tin
    private static String quyen;
    private static Integer maDocGia;

    // Đăng nhập đúng thì cất thông tin vào đây
    public static void batDau(String ten, String q, Integer ma) {
        tenDangNhap = ten;
        quyen = q;
        maDocGia = ma;
    }

    // Đăng xuất thì xóa hết
    public static void ketThuc() {
        batDau(null, null, null);
    }

    // Có phải quản lý không
    public static boolean laQuanLy() {
        return "ADMIN".equals(quyen);
    }

    public static String getTenDangNhap() {
        return tenDangNhap;
    }

    public static Integer getMaDocGia() {
        return maDocGia;
    }
}