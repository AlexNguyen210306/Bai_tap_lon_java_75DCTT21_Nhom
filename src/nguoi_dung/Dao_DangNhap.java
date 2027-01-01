package nguoi_dung;

import chung.DBConnect;
import chung.MatKhau;
import java.sql.*;

public class Dao_DangNhap {

    // Trả về Model_TaiKhoan nếu đúng tên đăng nhập & mật khẩu, null nếu sai
    public Model_TaiKhoan dangNhap(String tenDN, char[] matKhau) throws SQLException {
        String sql = "SELECT ma_tai_khoan, ten_dang_nhap, mat_khau, quyen, ma_doc_gia, trang_thai"
                   + " FROM tai_khoan WHERE ten_dang_nhap = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tenDN);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                String bam = MatKhau.bam(matKhau);
                if (!bam.equals(rs.getString("mat_khau"))) return null;
                int maDG = rs.getInt("ma_doc_gia");
                Integer maDocGia = rs.wasNull() ? null : maDG;
                return new Model_TaiKhoan(
                        rs.getInt("ma_tai_khoan"),
                        rs.getString("ten_dang_nhap"),
                        "",
                        rs.getString("quyen"),
                        maDocGia,
                        rs.getString("trang_thai"));
            }
        }
    }

    // Đăng ký tài khoản DOC_GIA kèm thông tin độc giả trong cùng 1 transaction
    public boolean dangKy(String tenDN, char[] matKhau, Model_Docgia dg) throws SQLException {
        String sqlDG = "INSERT INTO doc_gia"
                     + " (ho_ten, so_dien_thoai, ngay_sinh, gioi_tinh, dia_chi, email, trang_thai)"
                     + " VALUES (?, ?, ?, ?, ?, ?, 'HOAT_DONG')";
        String sqlTK = "INSERT INTO tai_khoan"
                     + " (ten_dang_nhap, mat_khau, quyen, ma_doc_gia, trang_thai)"
                     + " VALUES (?, ?, 'DOC_GIA', ?, 'HOAT_DONG')";

        try (Connection c = DBConnect.getConnection()) {
            c.setAutoCommit(false);
            try {
                int maDocGia;
                try (PreparedStatement psDG = c.prepareStatement(sqlDG, Statement.RETURN_GENERATED_KEYS)) {
                    psDG.setString(1, dg.getHoTen());
                    psDG.setString(2, dg.getSoDienThoai());
                    if (dg.getNgaySinh() == null) {
                        psDG.setNull(3, Types.DATE);
                    } else {
                        psDG.setDate(3, Date.valueOf(dg.getNgaySinh()));
                    }
                    psDG.setString(4, dg.getGioiTinh());
                    psDG.setString(5, dg.getDiaChi());
                    psDG.setString(6, dg.getEmail());
                    if (psDG.executeUpdate() == 0) {
                        c.rollback();
                        return false;
                    }
                    try (ResultSet keys = psDG.getGeneratedKeys()) {
                        if (!keys.next()) {
                            c.rollback();
                            return false;
                        }
                        maDocGia = keys.getInt(1);
                    }
                }

                try (PreparedStatement psTK = c.prepareStatement(sqlTK)) {
                    psTK.setString(1, tenDN);
                    psTK.setString(2, MatKhau.bam(matKhau));
                    psTK.setInt(3, maDocGia);
                    if (psTK.executeUpdate() == 0) {
                        c.rollback();
                        return false;
                    }
                }

                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }
}
