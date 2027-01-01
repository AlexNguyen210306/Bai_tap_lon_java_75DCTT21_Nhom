package nguoi_dung;

import chung.DBConnect;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Dao_Docgia {

    // Chuyển 1 dòng ResultSet thành 1 đối tượng Model_Docgia
    private Model_Docgia docDong(ResultSet rs) throws SQLException {
        Date d = rs.getDate("ngay_sinh");
        LocalDate ngaySinh = (d == null) ? null : d.toLocalDate();
        return new Model_Docgia(
                rs.getInt("ma_doc_gia"),
                rs.getString("ho_ten"),
                rs.getString("so_dien_thoai"),
                ngaySinh,
                rs.getString("gioi_tinh"),
                rs.getString("dia_chi"),
                rs.getString("email"),
                rs.getString("trang_thai"));
    }

    public List<Model_Docgia> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT * FROM doc_gia"
                   + " WHERE CAST(ma_doc_gia AS CHAR) LIKE ?"
                   + " OR ho_ten LIKE ? OR so_dien_thoai LIKE ? OR email LIKE ?"
                   + " ORDER BY ma_doc_gia";
        List<Model_Docgia> ds = new ArrayList<>();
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

    public List<Model_Docgia> layTatCa() throws SQLException {
        return timKiem("");
    }

    public boolean them(Model_Docgia dg) throws SQLException {
        return themLayMa(dg) > 0;
    }

    // Thêm độc giả mới và trả về ma_doc_gia vừa sinh (hoặc -1 nếu thất bại)
    public int themLayMa(Model_Docgia dg) throws SQLException {
        String sql = "INSERT INTO doc_gia"
                   + " (ho_ten, so_dien_thoai, ngay_sinh, gioi_tinh, dia_chi, email, trang_thai)"
                   + " VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ganThamSo(ps, dg);
            if (ps.executeUpdate() == 0) return -1;
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public boolean sua(Model_Docgia dg) throws SQLException {
        String sql = "UPDATE doc_gia SET ho_ten = ?, so_dien_thoai = ?,"
                   + " ngay_sinh = ?, gioi_tinh = ?, dia_chi = ?, email = ?, trang_thai = ?"
                   + " WHERE ma_doc_gia = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ganThamSo(ps, dg);
            ps.setInt(8, dg.getMaDocGia());
            return ps.executeUpdate() > 0;
        }
    }

    private void ganThamSo(PreparedStatement ps, Model_Docgia dg) throws SQLException {
        ps.setString(1, dg.getHoTen());
        ps.setString(2, dg.getSoDienThoai());
        if (dg.getNgaySinh() == null) {
            ps.setNull(3, Types.DATE);
        } else {
            ps.setDate(3, Date.valueOf(dg.getNgaySinh()));
        }
        ps.setString(4, dg.getGioiTinh());
        ps.setString(5, dg.getDiaChi());
        ps.setString(6, dg.getEmail());
        ps.setString(7, dg.getTrangThai());
    }

    public boolean xoa(int maDocGia) throws SQLException {
        String sql = "DELETE FROM doc_gia WHERE ma_doc_gia = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maDocGia);
            return ps.executeUpdate() > 0;
        }
    }
}
