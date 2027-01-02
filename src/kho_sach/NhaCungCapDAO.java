package kho_sach;

import chung.DBConnect;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Chứa toàn bộ câu lệnh SQL của bảng nha_cung_cap
public class NhaCungCapDAO {

    // Tìm theo mã, tên, địa chỉ hoặc số điện thoại. Từ khóa rỗng thì lấy tất cả
    public List<NhaCungCap> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT * FROM nha_cung_cap"
                   + " WHERE ma_nha_cung_cap LIKE ? OR ten_nha_cung_cap LIKE ?"
                   + " OR dia_chi LIKE ? OR so_dien_thoai LIKE ?"
                   + " ORDER BY ma_nha_cung_cap";
        List<NhaCungCap> ds = new ArrayList<>();
        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String k = "%" + tuKhoa + "%";
            ps.setString(1, k);
            ps.setString(2, k);
            ps.setString(3, k);
            ps.setString(4, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new NhaCungCap(
                            rs.getInt("ma_nha_cung_cap"),
                            rs.getString("ten_nha_cung_cap"),
                            rs.getString("dia_chi"),
                            rs.getString("so_dien_thoai")));
                }
            }
        }
        return ds;
    }

    // Không truyền ma_nha_cung_cap vì MySQL tự tăng
    public boolean them(NhaCungCap ncc) throws SQLException {
        String sql = "INSERT INTO nha_cung_cap (ten_nha_cung_cap, dia_chi, so_dien_thoai)"
                   + " VALUES (?, ?, ?)";
        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ncc.getTenNhaCungCap());
            ps.setString(2, ncc.getDiaChi());
            ps.setString(3, ncc.getSoDienThoai());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sua(NhaCungCap ncc) throws SQLException {
        String sql = "UPDATE nha_cung_cap SET ten_nha_cung_cap = ?, dia_chi = ?, so_dien_thoai = ?"
                   + " WHERE ma_nha_cung_cap = ?";
        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ncc.getTenNhaCungCap());
            ps.setString(2, ncc.getDiaChi());
            ps.setString(3, ncc.getSoDienThoai());
            ps.setInt(4, ncc.getMaNhaCungCap());
            return ps.executeUpdate() > 0;
        }
    }

    // Nhà cung cấp đang có sách thì MySQL báo lỗi 1451 (khóa ngoại), không xóa được
    public boolean xoa(int maNhaCungCap) throws SQLException {
        String sql = "DELETE FROM nha_cung_cap WHERE ma_nha_cung_cap = ?";
        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, maNhaCungCap);
            return ps.executeUpdate() > 0;
        }
    }
}
