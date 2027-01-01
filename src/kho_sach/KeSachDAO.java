package kho_sach;

import chung.DBConnect;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Chứa toàn bộ câu lệnh SQL của bảng ke_sach
public class KeSachDAO {

    // Tìm theo mã, tên kệ hoặc vị trí. Từ khóa rỗng thì lấy tất cả
    public List<KeSach> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT * FROM ke_sach"
                   + " WHERE ma_ke LIKE ? OR ten_ke LIKE ? OR vi_tri LIKE ?"
                   + " ORDER BY ma_ke";
        List<KeSach> ds = new ArrayList<>();
        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String k = "%" + tuKhoa + "%";
            ps.setString(1, k);
            ps.setString(2, k);
            ps.setString(3, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new KeSach(
                            rs.getInt("ma_ke"),
                            rs.getString("ten_ke"),
                            rs.getString("vi_tri"),
                            rs.getInt("suc_chua")));
                }
            }
        }
        return ds;
    }

    // Không truyền ma_ke vì MySQL tự tăng
    public boolean them(KeSach ke) throws SQLException {
        String sql = "INSERT INTO ke_sach (ten_ke, vi_tri, suc_chua) VALUES (?, ?, ?)";
        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ke.getTenKe());
            ps.setString(2, ke.getViTri());
            ps.setInt(3, ke.getSucChua());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sua(KeSach ke) throws SQLException {
        String sql = "UPDATE ke_sach SET ten_ke = ?, vi_tri = ?, suc_chua = ? WHERE ma_ke = ?";
        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ke.getTenKe());
            ps.setString(2, ke.getViTri());
            ps.setInt(3, ke.getSucChua());
            ps.setInt(4, ke.getMaKe());
            return ps.executeUpdate() > 0;
        }
    }

    // Kệ đang có sách thì MySQL báo lỗi 1451 (khóa ngoại), không xóa được
    public boolean xoa(int maKe) throws SQLException {
        String sql = "DELETE FROM ke_sach WHERE ma_ke = ?";
        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, maKe);
            return ps.executeUpdate() > 0;
        }
    }
}
