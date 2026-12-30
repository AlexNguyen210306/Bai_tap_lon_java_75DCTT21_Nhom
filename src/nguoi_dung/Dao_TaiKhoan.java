package nguoi_dung;

import chung.DBConnect;
import chung.MatKhau;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Dao_TaiKhoan {

    // Chuyển 1 dòng ResultSet thành 1 đối tượng Model_TaiKhoan
    private Model_TaiKhoan docDong(ResultSet rs) throws SQLException {
        int maDG = rs.getInt("ma_doc_gia");
        Integer maDocGia = rs.wasNull() ? null : maDG;
        return new Model_TaiKhoan(
                rs.getInt("ma_tai_khoan"),
                rs.getString("ten_dang_nhap"),
                rs.getString("mat_khau"),
                rs.getString("quyen"),
                maDocGia,
                rs.getString("trang_thai"));
    }

    public List<Model_TaiKhoan> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT * FROM tai_khoan"
                   + " WHERE CAST(ma_tai_khoan AS CHAR) LIKE ?"
                   + " OR ten_dang_nhap LIKE ? OR quyen LIKE ? OR trang_thai LIKE ?"
                   + " ORDER BY ma_tai_khoan";
        List<Model_TaiKhoan> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String k = "%" + tuKhoa + "%";
            ps.setString(1, k);
            ps.setString(2, k);
            ps.setString(3, k);
            ps.setString(4, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ds.add(docDong(rs));
            }
        }
        return ds;
    }

    public List<Model_TaiKhoan> layTatCa() throws SQLException {
        return timKiem("");
    }

    public boolean them(Model_TaiKhoan tk) throws SQLException {
        String sql = "INSERT INTO tai_khoan"
                   + " (ten_dang_nhap, mat_khau, quyen, ma_doc_gia, trang_thai)"
                   + " VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tk.getTenDangNhap());
            ps.setString(2, MatKhau.bam(tk.getMatKhau()));
            ps.setString(3, tk.getQuyen());
            if (tk.getMaDocGia() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, tk.getMaDocGia());
            }
            ps.setString(5, tk.getTrangThai());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sua(Model_TaiKhoan tk) throws SQLException {
        boolean doiMatKhau = tk.getMatKhau() != null && !tk.getMatKhau().isEmpty();
        String sql = doiMatKhau
                ? "UPDATE tai_khoan SET ten_dang_nhap = ?, mat_khau = ?, quyen = ?, ma_doc_gia = ?, trang_thai = ? WHERE ma_tai_khoan = ?"
                : "UPDATE tai_khoan SET ten_dang_nhap = ?, quyen = ?, ma_doc_gia = ?, trang_thai = ? WHERE ma_tai_khoan = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            int i = 1;
            ps.setString(i++, tk.getTenDangNhap());
            if (doiMatKhau) {
                ps.setString(i++, MatKhau.bam(tk.getMatKhau()));
            }
            ps.setString(i++, tk.getQuyen());
            if (tk.getMaDocGia() == null) {
                ps.setNull(i++, Types.INTEGER);
            } else {
                ps.setInt(i++, tk.getMaDocGia());
            }
            ps.setString(i++, tk.getTrangThai());
            ps.setInt(i, tk.getMaTaiKhoan());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean doiTrangThai(int maTaiKhoan, String trangThai) throws SQLException {
        String sql = "UPDATE tai_khoan SET trang_thai = ? WHERE ma_tai_khoan = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, trangThai);
            ps.setInt(2, maTaiKhoan);
            return ps.executeUpdate() > 0;
        }
    }
}
