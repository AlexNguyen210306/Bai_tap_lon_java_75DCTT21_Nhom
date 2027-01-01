package nguoi_dung;

import chung.DBConnect;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Dao_NoiQuy {

    // Chuyển 1 dòng ResultSet thành 1 đối tượng Model_NoiQuy
    private Model_NoiQuy docDong(ResultSet rs) throws SQLException {
        int gt = rs.getInt("gia_tri");
        Integer giaTri = rs.wasNull() ? null : gt;
        return new Model_NoiQuy(
                rs.getInt("ma_noi_quy"),
                rs.getString("ten_noi_quy"),
                rs.getString("noi_dung"),
                giaTri);
    }

    public List<Model_NoiQuy> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT * FROM noi_quy"
                   + " WHERE CAST(ma_noi_quy AS CHAR) LIKE ?"
                   + " OR ten_noi_quy LIKE ? OR noi_dung LIKE ?"
                   + " ORDER BY ma_noi_quy";
        List<Model_NoiQuy> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String k = "%" + tuKhoa + "%";
            ps.setString(1, k);
            ps.setString(2, k);
            ps.setString(3, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ds.add(docDong(rs));
            }
        }
        return ds;
    }

    public List<Model_NoiQuy> layTatCa() throws SQLException {
        return timKiem("");
    }

    public boolean them(Model_NoiQuy nq) throws SQLException {
        String sql = "INSERT INTO noi_quy (ten_noi_quy, noi_dung, gia_tri) VALUES (?, ?, ?)";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nq.getTenNoiQuy());
            ps.setString(2, nq.getNoiDung());
            if (nq.getGiaTri() == null) {
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(3, nq.getGiaTri());
            }
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sua(Model_NoiQuy nq) throws SQLException {
        String sql = "UPDATE noi_quy SET ten_noi_quy = ?, noi_dung = ?, gia_tri = ?"
                   + " WHERE ma_noi_quy = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nq.getTenNoiQuy());
            ps.setString(2, nq.getNoiDung());
            if (nq.getGiaTri() == null) {
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(3, nq.getGiaTri());
            }
            ps.setInt(4, nq.getMaNoiQuy());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean xoa(int maNoiQuy) throws SQLException {
        String sql = "DELETE FROM noi_quy WHERE ma_noi_quy = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maNoiQuy);
            return ps.executeUpdate() > 0;
        }
    }
}
