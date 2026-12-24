package app.dao;

import app.db.DBConnect;
import app.model.NhatKy;
import app.util.Session;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Ghi va tra cuu nhat ky he thong (chi doc).
 */
public class NhatKyDAO {

    public static void ghi(String hanhDong, String bangTacDong, Integer maDoiTuong, String chiTiet) {
        try (Connection c = DBConnect.getConnection()) {
            ghi(c, hanhDong, bangTacDong, maDoiTuong, chiTiet);
        } catch (SQLException ignored) {
            // Nhat ky khong duoc lam gian doan nghiep vu chinh.
        }
    }

    public static void ghi(Connection c, String hanhDong, String bangTacDong, Integer maDoiTuong, String chiTiet) {
        String sql = "INSERT INTO nhatky (ma_tk, thoi_gian, hanh_dong, bang_tac_dong, ma_doi_tuong, chi_tiet, dia_chi_ip) "
                + "VALUES (?, NOW(), ?, ?, ?, ?, '127.0.0.1')";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            Integer maTK = Session.getMaTKOrNull();
            if (maTK == null) ps.setNull(1, Types.INTEGER);
            else ps.setInt(1, maTK);
            ps.setString(2, hanhDong);
            ps.setString(3, bangTacDong);
            if (maDoiTuong == null) ps.setNull(4, Types.INTEGER);
            else ps.setInt(4, maDoiTuong);
            ps.setString(5, chiTiet);
            ps.executeUpdate();
        } catch (SQLException ignored) {
        }
    }

    public List<NhatKy> timKiem(LocalDate tuNgay, LocalDate denNgay, String vaiTro,
                                String bangTacDong, String hanhDong, String tuKhoa) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT nk.ma_nk, nk.thoi_gian, IFNULL(tk.ten_dang_nhap, '(hệ thống)') AS ten_dn, "
                + "IFNULL(tk.vai_tro, '—') AS vai_tro, nk.hanh_dong, nk.bang_tac_dong, "
                + "nk.ma_doi_tuong, IFNULL(nk.chi_tiet, '') AS chi_tiet "
                + "FROM nhatky nk LEFT JOIN taikhoan tk ON tk.ma_tk = nk.ma_tk "
                + "WHERE nk.thoi_gian >= ? AND nk.thoi_gian < ? ");
        List<Object> params = new ArrayList<>();
        params.add(Timestamp.valueOf(tuNgay.atStartOfDay()));
        params.add(Timestamp.valueOf(denNgay.plusDays(1).atStartOfDay()));

        if (vaiTro != null && !vaiTro.isBlank() && !"Tất cả vai trò".equals(vaiTro)) {
            sql.append("AND tk.vai_tro = ? ");
            params.add(vaiTro);
        }
        if (bangTacDong != null && !bangTacDong.isBlank() && !"Tất cả bảng".equals(bangTacDong)) {
            sql.append("AND nk.bang_tac_dong = ? ");
            params.add(bangTacDong);
        }
        if (hanhDong != null && !hanhDong.isBlank() && !"Tất cả hành động".equals(hanhDong)) {
            sql.append("AND nk.hanh_dong LIKE ? ");
            params.add("%" + hanhDong + "%");
        }
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            String k = "%" + tuKhoa.trim() + "%";
            sql.append("AND (nk.chi_tiet LIKE ? OR tk.ten_dang_nhap LIKE ? OR nk.hanh_dong LIKE ? OR nk.bang_tac_dong LIKE ?) ");
            params.add(k);
            params.add(k);
            params.add(k);
            params.add(k);
        }
        sql.append("ORDER BY nk.thoi_gian DESC, nk.ma_nk DESC");

        List<NhatKy> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    NhatKy nk = new NhatKy();
                    nk.setMaNK(rs.getInt("ma_nk"));
                    Timestamp ts = rs.getTimestamp("thoi_gian");
                    if (ts != null) nk.setThoiGian(ts.toLocalDateTime());
                    nk.setTenDangNhap(rs.getString("ten_dn"));
                    nk.setVaiTro(rs.getString("vai_tro"));
                    nk.setHanhDong(rs.getString("hanh_dong"));
                    nk.setBangTacDong(rs.getString("bang_tac_dong"));
                    int maDT = rs.getInt("ma_doi_tuong");
                    nk.setMaDoiTuong(rs.wasNull() ? null : maDT);
                    nk.setChiTiet(rs.getString("chi_tiet"));
                    ds.add(nk);
                }
            }
        }
        return ds;
    }
}
