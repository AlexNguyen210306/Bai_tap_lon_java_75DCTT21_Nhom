package app.dao;

import app.db.DBConnect;
import app.model.GioSach;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Quan ly gio sach cua doc gia.
 */
public class GioSachDAO {

    public List<GioSach> cuaDocGia(int maDG, String tuKhoa) throws SQLException {
        String k = tuKhoa == null ? "" : tuKhoa.trim();
        String sql = "SELECT ma_gio, ma_dg, doc_gia, ma_sach, ten_sach, IFNULL(tac_gia, '') AS tac_gia, "
                + "so_luong, kha_dung, trang_thai, IFNULL(ly_do_tu_choi, '') AS ly_do "
                + "FROM vw_giosachchitiet WHERE ma_dg = ? "
                + (k.isEmpty() ? "" : "AND (ten_sach LIKE ? OR doc_gia LIKE ?) ")
                + "ORDER BY ngay_them";
        List<GioSach> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maDG);
            if (!k.isEmpty()) {
                ps.setString(2, "%" + k + "%");
                ps.setString(3, "%" + k + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    GioSach g = new GioSach();
                    g.setMaGio(rs.getInt("ma_gio"));
                    g.setMaDG(rs.getInt("ma_dg"));
                    g.setDocGia(rs.getString("doc_gia"));
                    g.setMaSach(rs.getInt("ma_sach"));
                    g.setTenSach(rs.getString("ten_sach"));
                    g.setTacGia(rs.getString("tac_gia"));
                    g.setSoLuong(rs.getInt("so_luong"));
                    g.setKhaDung(rs.getInt("kha_dung"));
                    g.setTrangThai(rs.getString("trang_thai"));
                    g.setLyDoTuChoi(rs.getString("ly_do"));
                    ds.add(g);
                }
            }
        }
        return ds;
    }

    public int tongSoBan(int maDG) throws SQLException {
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT IFNULL(SUM(so_luong), 0) FROM giosach WHERE ma_dg=?")) {
            ps.setInt(1, maDG);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public String them(int maDG, int maSach, int soLuong) {
        if (soLuong < 1) return "Số lượng phải lớn hơn 0.";
        try (Connection c = DBConnect.getConnection()) {
            c.setAutoCommit(false);
            try {
                int khaDung;
                String trangThai;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT kha_dung, trang_thai FROM vw_khosachkhadung WHERE ma_sach=?")) {
                    ps.setInt(1, maSach);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { c.rollback(); return "Không tìm thấy sách."; }
                        khaDung = rs.getInt("kha_dung");
                        trangThai = rs.getString("trang_thai");
                    }
                }
                if (!"Đang phục vụ".equals(trangThai)) {
                    c.rollback(); return "Sách đang tạm ngừng phục vụ.";
                }
                Integer daCo = null;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT so_luong FROM giosach WHERE ma_dg=? AND ma_sach=? FOR UPDATE")) {
                    ps.setInt(1, maDG);
                    ps.setInt(2, maSach);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) daCo = rs.getInt(1);
                    }
                }
                int moi = (daCo == null ? 0 : daCo) + soLuong;
                if (moi > khaDung) {
                    c.rollback();
                    return "Chỉ còn " + khaDung + " bản khả dụng"
                            + (daCo == null ? "." : "; giỏ đã có " + daCo + " bản.");
                }
                if (daCo == null) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO giosach (ma_dg, ma_sach, so_luong, trang_thai, ly_do_tu_choi) VALUES (?, ?, ?, 'Trong giỏ', NULL)")) {
                        ps.setInt(1, maDG);
                        ps.setInt(2, maSach);
                        ps.setInt(3, soLuong);
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE giosach SET so_luong=?, trang_thai='Trong giỏ', ly_do_tu_choi=NULL WHERE ma_dg=? AND ma_sach=?")) {
                        ps.setInt(1, moi);
                        ps.setInt(2, maDG);
                        ps.setInt(3, maSach);
                        ps.executeUpdate();
                    }
                }
                NhatKyDAO.ghi(c, "Thêm vào giỏ", "GioSach", maSach,
                        "Độc giả #" + maDG + " thêm " + soLuong + " bản sách #" + maSach);
                c.commit();
                return null;
            } catch (SQLException ex) {
                c.rollback();
                return "Không thêm được vào giỏ: " + ex.getMessage();
            }
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public String sua(int maGio, int soLuong) {
        if (soLuong < 1) return "Số lượng phải lớn hơn 0.";
        try (Connection c = DBConnect.getConnection()) {
            c.setAutoCommit(false);
            try {
                int maDG, maSach;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT ma_dg, ma_sach FROM giosach WHERE ma_gio=? FOR UPDATE")) {
                    ps.setInt(1, maGio);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { c.rollback(); return "Không tìm thấy dòng giỏ sách."; }
                        maDG = rs.getInt("ma_dg");
                        maSach = rs.getInt("ma_sach");
                    }
                }
                int khaDung;
                String trangThai;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT kha_dung, trang_thai FROM vw_khosachkhadung WHERE ma_sach=?")) {
                    ps.setInt(1, maSach);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { c.rollback(); return "Không tìm thấy sách."; }
                        khaDung = rs.getInt("kha_dung");
                        trangThai = rs.getString("trang_thai");
                    }
                }
                if (!"Đang phục vụ".equals(trangThai)) {
                    c.rollback(); return "Sách đang tạm ngừng phục vụ.";
                }
                if (soLuong > khaDung) {
                    c.rollback(); return "Sách chỉ còn " + khaDung + " bản khả dụng.";
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE giosach SET so_luong=?, trang_thai='Trong giỏ', ly_do_tu_choi=NULL WHERE ma_gio=?")) {
                    ps.setInt(1, soLuong);
                    ps.setInt(2, maGio);
                    ps.executeUpdate();
                }
                NhatKyDAO.ghi(c, "Sửa giỏ sách", "GioSach", maGio,
                        "Độc giả #" + maDG + " đổi sách #" + maSach + " thành " + soLuong + " bản");
                c.commit();
                return null;
            } catch (SQLException ex) {
                c.rollback();
                return ex.getMessage();
            }
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public String xoa(int maGio) {
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM giosach WHERE ma_gio=?")) {
            ps.setInt(1, maGio);
            if (ps.executeUpdate() == 0) return "Không tìm thấy dòng giỏ sách.";
            NhatKyDAO.ghi("Xóa khỏi giỏ", "GioSach", maGio, "Xóa dòng giỏ #" + maGio);
            return null;
        } catch (SQLException e) {
            return e.getMessage();
        }
    }
}
