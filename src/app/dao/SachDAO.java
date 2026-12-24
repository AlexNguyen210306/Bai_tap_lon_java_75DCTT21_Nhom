package app.dao;

import app.db.DBConnect;
import app.model.Sach;
import app.util.Validation;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Truy van va cap nhat dau sach thong qua view vw_khosachkhadung.
 */
public class SachDAO {

    private static final String BASE_SELECT =
            "SELECT v.ma_sach, v.ten_sach, v.ma_tl, tl.ten_tl, v.ma_tg, tg.ten_tg, "
            + "v.ma_nxb, nxb.ten_nxb, v.nam_xuat_ban, v.tong, v.dang_muon, v.giu_cho, "
            + "v.kha_dung, v.trang_thai "
            + "FROM vw_khosachkhadung v "
            + "JOIN theloai tl ON tl.ma_tl = v.ma_tl "
            + "JOIN tacgia tg ON tg.ma_tg = v.ma_tg "
            + "JOIN nhaxuatban nxb ON nxb.ma_nxb = v.ma_nxb ";

    private Sach docDong(ResultSet rs) throws SQLException {
        int nam = rs.getInt("nam_xuat_ban");
        Integer namObj = rs.wasNull() ? null : nam;
        return new Sach(
                rs.getInt("ma_sach"), rs.getString("ten_sach"),
                rs.getInt("ma_tl"), rs.getString("ten_tl"),
                rs.getInt("ma_tg"), rs.getString("ten_tg"),
                rs.getInt("ma_nxb"), rs.getString("ten_nxb"),
                namObj, rs.getInt("tong"), rs.getInt("dang_muon"),
                rs.getInt("giu_cho"), rs.getInt("kha_dung"),
                rs.getString("trang_thai"));
    }

    public List<Sach> danhSach(String tuKhoa, boolean chiKhaDung) throws SQLException {
        String k = tuKhoa == null ? "" : tuKhoa.trim();
        String sql = BASE_SELECT
                + (chiKhaDung ? "WHERE v.kha_dung > 0 AND v.trang_thai = 'Đang phục vụ' " : "WHERE 1=1 ")
                + (k.isEmpty() ? "" : "AND (v.ten_sach LIKE ? OR tg.ten_tg LIKE ? OR tl.ten_tl LIKE ? "
                + "OR nxb.ten_nxb LIKE ? OR CAST(v.nam_xuat_ban AS CHAR) LIKE ?) ")
                + "ORDER BY v.ten_sach";
        List<Sach> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (!k.isEmpty()) {
                String p = "%" + k + "%";
                for (int i = 1; i <= 5; i++) ps.setString(i, p);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ds.add(docDong(rs));
            }
        }
        return ds;
    }

    /** Tim sach khong phan biet dau tieng Viet cho doc gia. */
    public List<Sach> timSachKhongDau(String tuKhoa) throws SQLException {
        String key = Validation.khongDau(tuKhoa == null ? "" : tuKhoa.trim());
        List<Sach> ds = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE v.trang_thai = 'Đang phục vụ' ORDER BY v.ten_sach";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Sach s = docDong(rs);
                if (key.isEmpty() || Validation.khongDau(
                        s.getTenSach() + " " + s.getTenTL() + " " + s.getTenTG() + " " + s.getTenNXB()).contains(key)) {
                    ds.add(s);
                }
            }
        }
        return ds;
    }

    public List<Sach> sachNoiBat(int limit) throws SQLException {
        List<Sach> ds = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE v.trang_thai = 'Đang phục vụ' ORDER BY v.kha_dung DESC, v.ten_sach LIMIT ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ds.add(docDong(rs));
            }
        }
        return ds;
    }

    public int demDauSach() throws SQLException {
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM khosach WHERE trang_thai = 'Đang phục vụ'");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int demBanKhaDung() throws SQLException {
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT IFNULL(SUM(kha_dung), 0) FROM vw_khosachkhadung WHERE trang_thai = 'Đang phục vụ'");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int luu(Integer ma, String tenSach, int maTL, int maTG, int maNXB,
                   Integer namXB, int soLuong, String trangThai) throws SQLException {
        if (ma != null) {
            String sql = "UPDATE khosach SET ten_sach=?, ma_tl=?, ma_tg=?, ma_nxb=?, nam_xuat_ban=?, so_luong=?, trang_thai=? WHERE ma_sach=?";
            try (Connection c = DBConnect.getConnection();
                 PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, tenSach.trim());
                ps.setInt(2, maTL);
                ps.setInt(3, maTG);
                ps.setInt(4, maNXB);
                if (namXB == null) ps.setNull(5, Types.INTEGER); else ps.setInt(5, namXB);
                ps.setInt(6, soLuong);
                ps.setString(7, trangThai);
                ps.setInt(8, ma);
                ps.executeUpdate();
            }
            NhatKyDAO.ghi("Sửa đầu sách", "KhoSach", ma, "Cập nhật \"" + tenSach.trim() + "\": tổng " + soLuong + " bản");
            return ma;
        }
        String sql = "INSERT INTO khosach (ten_sach, ma_tl, ma_tg, ma_nxb, nam_xuat_ban, so_luong, trang_thai) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, tenSach.trim());
            ps.setInt(2, maTL);
            ps.setInt(3, maTG);
            ps.setInt(4, maNXB);
            if (namXB == null) ps.setNull(5, Types.INTEGER); else ps.setInt(5, namXB);
            ps.setInt(6, soLuong);
            ps.setString(7, trangThai);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                int id = keys.next() ? keys.getInt(1) : 0;
                NhatKyDAO.ghi("Thêm đầu sách", "KhoSach", id, "Thêm \"" + tenSach.trim() + "\" (" + soLuong + " bản)");
                return id;
            }
        }
    }

    public int demThamChieu(int maSach) throws SQLException {
        String sql = "SELECT (SELECT COUNT(*) FROM phieumuon WHERE ma_sach=?) "
                + "+ (SELECT COUNT(*) FROM phieutra WHERE ma_sach=?) "
                + "+ (SELECT COUNT(*) FROM giosach WHERE ma_sach=?) "
                + "+ (SELECT COUNT(*) FROM datsach WHERE ma_sach=?) "
                + "+ (SELECT COUNT(*) FROM vipham WHERE ma_sach=?) "
                + "+ (SELECT COUNT(*) FROM dexuat WHERE ma_sach_kq=?)";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 1; i <= 6; i++) ps.setInt(i, maSach);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public void ngungLuuThong(int maSach) throws SQLException {
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE khosach SET trang_thai='Ngừng lưu thông' WHERE ma_sach=?")) {
            ps.setInt(1, maSach);
            ps.executeUpdate();
        }
        NhatKyDAO.ghi("Ngừng lưu thông", "KhoSach", maSach, "Chuyển sách #" + maSach + " sang Ngừng lưu thông");
    }

    public void xoa(int maSach) throws SQLException {
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM khosach WHERE ma_sach=?")) {
            ps.setInt(1, maSach);
            ps.executeUpdate();
        }
        NhatKyDAO.ghi("Xóa đầu sách", "KhoSach", maSach, "Xóa sách #" + maSach);
    }
}
