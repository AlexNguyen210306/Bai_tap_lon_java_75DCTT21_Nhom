package app.dao;

import app.db.DBConnect;
import app.model.ViPham;
import app.util.Session;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Quan ly vi pham va tien phat.
 */
public class ViPhamDAO {

    public List<ViPham> danhSach(String tuKhoa, String trangThai) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT vp.ma_vp, vp.ma_dg, dg.ho_ten AS doc_gia, vp.ma_sach, ks.ten_sach, "
                + "vp.loi_vi_pham, vp.so_tien_phat, vp.hinh_thuc_xu_ly, vp.trang_thai, "
                + "vp.ma_pm, vp.ma_pt, IFNULL(vp.ghi_chu, '') AS ghi_chu, vp.ngay_xu_ly "
                + "FROM vipham vp JOIN docgia dg ON dg.ma_dg = vp.ma_dg "
                + "LEFT JOIN khosach ks ON ks.ma_sach = vp.ma_sach WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (trangThai != null && !trangThai.isBlank() && !"Tất cả".equals(trangThai)) {
            sql.append("AND vp.trang_thai = ? ");
            params.add(trangThai);
        }
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            String p = "%" + tuKhoa.trim() + "%";
            sql.append("AND (dg.ho_ten LIKE ? OR vp.loi_vi_pham LIKE ? OR ks.ten_sach LIKE ?) ");
            params.add(p);
            params.add(p);
            params.add(p);
        }
        sql.append("ORDER BY vp.ma_vp DESC");

        List<ViPham> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ViPham vp = new ViPham();
                    vp.setMaVP(rs.getInt("ma_vp"));
                    vp.setMaDG(rs.getInt("ma_dg"));
                    vp.setDocGia(rs.getString("doc_gia"));
                    int ms = rs.getInt("ma_sach");
                    vp.setMaSach(rs.wasNull() ? null : ms);
                    vp.setTenSach(rs.getString("ten_sach"));
                    vp.setLoiViPham(rs.getString("loi_vi_pham"));
                    vp.setSoTienPhat(rs.getBigDecimal("so_tien_phat"));
                    vp.setHinhThucXuLy(rs.getString("hinh_thuc_xu_ly"));
                    vp.setTrangThai(rs.getString("trang_thai"));
                    int mpm = rs.getInt("ma_pm");
                    vp.setMaPM(rs.wasNull() ? null : mpm);
                    int mpt = rs.getInt("ma_pt");
                    vp.setMaPT(rs.wasNull() ? null : mpt);
                    vp.setGhiChu(rs.getString("ghi_chu"));
                    Timestamp ts = rs.getTimestamp("ngay_xu_ly");
                    if (ts != null) vp.setNgayXuLy(ts.toLocalDateTime());
                    ds.add(vp);
                }
            }
        }
        return ds;
    }

    public BigDecimal tongNo(int maDG) throws SQLException {
        String sql = "SELECT IFNULL(SUM(so_tien_phat), 0) FROM vipham WHERE ma_dg=? AND trang_thai='Chưa xử lý'";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maDG);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
            }
        }
    }

    public String them(int maDG, Integer maSach, String loiVP, String hinhThuc, BigDecimal tien) {
        if (loiVP == null || loiVP.isBlank()) return "Nhập lỗi vi phạm.";
        if (tien == null || tien.compareTo(BigDecimal.ZERO) < 0) return "Số tiền phạt không được âm.";
        String sql = "INSERT INTO vipham (ma_dg, ma_sach, loi_vi_pham, hinh_thuc_xu_ly, so_tien_phat, trang_thai) "
                + "VALUES (?, ?, ?, ?, ?, 'Chưa xử lý')";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maDG);
            if (maSach == null) ps.setNull(2, Types.INTEGER); else ps.setInt(2, maSach);
            ps.setString(3, loiVP.trim());
            ps.setString(4, hinhThuc);
            ps.setBigDecimal(5, tien);
            ps.executeUpdate();
            NhatKyDAO.ghi("Thêm vi phạm", "ViPham", null, "Độc giả #" + maDG + ": " + loiVP.trim());
            return null;
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public String suaTien(int maVP, BigDecimal tien, String ghiChu) {
        if (tien == null || tien.compareTo(BigDecimal.ZERO) < 0) return "Số tiền phạt không được âm.";
        String sql = "UPDATE vipham SET so_tien_phat=?, ghi_chu=? WHERE ma_vp=? AND trang_thai='Chưa xử lý'";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBigDecimal(1, tien);
            if (ghiChu == null || ghiChu.isBlank()) ps.setNull(2, Types.VARCHAR); else ps.setString(2, ghiChu.trim());
            ps.setInt(3, maVP);
            if (ps.executeUpdate() == 0) return "Chỉ sửa được vi phạm chưa xử lý.";
            NhatKyDAO.ghi("Sửa vi phạm", "ViPham", maVP, "Đổi tiền phạt thành " + tien + "đ");
            return null;
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public String xuLy(int maVP, String trangThaiMoi, String ghiChu) {
        if ("Được miễn".equals(trangThaiMoi) && (ghiChu == null || ghiChu.isBlank())) {
            return "Miễn phạt phải ghi lý do.";
        }
        String sql = "UPDATE vipham SET trang_thai=?, ngay_xu_ly=NOW(), ma_tk_xu_ly=?, ghi_chu=? "
                + "WHERE ma_vp=? AND trang_thai='Chưa xử lý'";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, trangThaiMoi);
            Integer maTK = Session.getMaTKOrNull();
            if (maTK == null) ps.setNull(2, Types.INTEGER); else ps.setInt(2, maTK);
            if (ghiChu == null || ghiChu.isBlank()) ps.setNull(3, Types.VARCHAR); else ps.setString(3, ghiChu.trim());
            ps.setInt(4, maVP);
            if (ps.executeUpdate() == 0) return "Chỉ xử lý được vi phạm đang Chưa xử lý.";
            NhatKyDAO.ghi("Xử lý vi phạm", "ViPham", maVP, "Chuyển sang " + trangThaiMoi);
            return null;
        } catch (SQLException e) {
            return e.getMessage();
        }
    }
}
