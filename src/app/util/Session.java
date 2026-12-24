package app.util;

import app.model.DocGia;

/**
 * Thong tin phien dang nhap hien tai cua nguoi dung.
 */
public class Session {
    private static int maTK;
    private static String tenDangNhap = "";
    private static String hoTen = "";
    private static String vaiTro = "";
    private static Integer maDG;
    private static DocGia hoSoDocGia;

    public static void dangNhap(int maTK, String tenDangNhap, String hoTen, String vaiTro, Integer maDG, DocGia hoSo) {
        Session.maTK = maTK;
        Session.tenDangNhap = tenDangNhap;
        Session.hoTen = hoTen;
        Session.vaiTro = vaiTro;
        Session.maDG = maDG;
        Session.hoSoDocGia = hoSo;
    }

    public static void dangXuat() {
        maTK = 0;
        tenDangNhap = "";
        hoTen = "";
        vaiTro = "";
        maDG = null;
        hoSoDocGia = null;
    }

    public static int getMaTK() { return maTK; }
    public static Integer getMaTKOrNull() { return maTK > 0 ? maTK : null; }
    public static String getTenDangNhap() { return tenDangNhap; }
    public static String getHoTen() { return hoTen; }
    public static String getVaiTro() { return vaiTro; }
    public static Integer getMaDG() { return maDG; }
    public static DocGia getHoSoDocGia() { return hoSoDocGia; }

    public static void setHoSoDocGia(DocGia hoSo) {
        hoSoDocGia = hoSo;
        if (hoSo != null) hoTen = hoSo.getHoTen();
    }

    public static boolean laQuanTri() { return "Quản trị viên".equals(vaiTro); }
    public static boolean laThuThu() { return "Thủ thư".equals(vaiTro); }
    public static boolean laDocGia() { return "Độc giả".equals(vaiTro); }
    public static boolean coQuyenQuanLyTaiKhoan() { return laQuanTri(); }
}
