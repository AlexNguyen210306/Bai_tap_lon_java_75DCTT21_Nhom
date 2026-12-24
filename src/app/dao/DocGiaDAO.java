package app.dao;

import app.db.DBConnect;
import app.model.DocGia;
import app.util.Validation;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Quan ly ho so doc gia.
 */
public class DocGiaDAO {

    public List<DocGia> danhSach(String tuKhoa, String trangThai) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT dg.ma_dg, dg.ho_ten, dg.ngay_sinh, IFNULL(dg.gioi_tinh, '') AS gioi_tinh, "
                + "IFNULL(dg.so_dien_thoai, '') AS sdt, IFNULL(dg.email, '') AS email, "
                + "IFNULL(dg.dia_chi, '') AS dia_chi, dg.trang_thai, "
                + "CASE WHEN tk.ma_tk IS NULL THEN 'Chưa có' ELSE 'Đã có' END AS tai_khoan, "
                + "(SELECT COUNT(*) FROM phieumuon pm WHERE pm.ma_dg = dg.ma_dg "
                + " AND pm.trang_thai IN ('Đang mượn', 'Đã trả một phần', 'Quá hạn')) AS dang_muon, "
                + "(SELECT IFNULL(SUM(vp.so_tien_phat), 0) FROM vipham vp WHERE vp.ma_dg = dg.ma_dg "
                + " AND vp.trang_thai = 'Chưa xử lý') AS no_phat "
                + "FROM docgia dg LEFT JOIN taikhoan tk ON tk.ma_dg = dg.ma_dg WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (trangThai != null && !trangThai.isBlank() && !"Tất cả".equals(trangThai)) {
            sql.append("AND dg.trang_thai = ? ");
            params.add(trangThai);
        }
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            String p = "%" + tuKhoa.trim() + "%";
            sql.append("AND (dg.ho_ten LIKE ? OR dg.so_dien_thoai LIKE ? OR dg.email LIKE ?) ");
            params.add(p);
            params.add(p);
            params.add(p);
        }
        sql.append("ORDER BY dg.ho_ten");

        List<DocGia> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date d = rs.getDate("ngay_sinh");
                    DocGia dg = new DocGia(
                            rs.getInt("ma_dg"), rs.getString("ho_ten"),
                            d == null ? null : d.toLocalDate(),
                            rs.getString("gioi_tinh"), rs.getString("dia_chi"),
                            rs.getString("sdt"), rs.getString("email"),
                            rs.getString("trang_thai"));
                    dg.setTaiKhoan(rs.getString("tai_khoan"));
                    dg.setDangMuon(rs.getInt("dang_muon"));
                    dg.setNoPhat(rs.getBigDecimal("no_phat"));
                    ds.add(dg);
                }
            }
        }
        return ds;
    }

    public List<DocGia> danhSachChuaCoTaiKhoan() throws SQLException {
        String sql = "SELECT ma_dg, ho_ten, IFNULL(so_dien_thoai, '') AS sdt FROM docgia dg "
                + "WHERE NOT EXISTS (SELECT 1 FROM taikhoan tk WHERE tk.ma_dg = dg.ma_dg) "
                + "ORDER BY ho_ten";
        List<DocGia> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                DocGia dg = new DocGia();
                dg.setMaDG(rs.getInt("ma_dg"));
                dg.setHoTen(rs.getString("ho_ten"));
                dg.setSoDienThoai(rs.getString("sdt"));
                ds.add(dg);
            }
        }
        return ds;
    }

    public DocGia layTheoMa(int maDG) throws SQLException {
        String sql = "SELECT ma_dg, ho_ten, ngay_sinh, IFNULL(gioi_tinh,'') AS gioi_tinh, "
                + "IFNULL(dia_chi,'') AS dia_chi, IFNULL(so_dien_thoai,'') AS sdt, "
                + "IFNULL(email,'') AS email, trang_thai FROM docgia WHERE ma_dg = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maDG);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Date d = rs.getDate("ngay_sinh");
                return new DocGia(
                        rs.getInt("ma_dg"), rs.getString("ho_ten"),
                        d == null ? null : d.toLocalDate(),
                        rs.getString("gioi_tinh"), rs.getString("dia_chi"),
                        rs.getString("sdt"), rs.getString("email"),
                        rs.getString("trang_thai"));
            }
        }
    }

    public int demPhieuMo(int maDG) throws SQLException {
        String sql = "SELECT COUNT(*) FROM phieumuon WHERE ma_dg = ? "
                + "AND trang_thai IN ('Đang mượn', 'Đã trả một phần', 'Quá hạn')";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maDG);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public String them(String hoTen, LocalDate ngaySinh, String gioiTinh,
                       String sdt, String email, String diaChi, String trangThai) {
        String loi = kiemTra(hoTen, sdt, email, diaChi, ngaySinh);
        if (loi != null) return loi;
        String sql = "INSERT INTO docgia (ho_ten, ngay_sinh, gioi_tinh, dia_chi, so_dien_thoai, email, trang_thai) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, hoTen.trim());
            if (ngaySinh == null) ps.setNull(2, Types.DATE); else ps.setDate(2, Date.valueOf(ngaySinh));
            setNullable(ps, 3, gioiTinh);
            setNullable(ps, 4, diaChi);
            setNullable(ps, 5, sdt);
            setNullable(ps, 6, email);
            ps.setString(7, trangThai);
            ps.executeUpdate();
            NhatKyDAO.ghi("Thêm độc giả", "DocGia", null, "Thêm độc giả " + hoTen.trim());
            return null;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) return "Số điện thoại hoặc email đã thuộc về độc giả khác.";
            return e.getMessage();
        }
    }

    public String sua(int maDG, String hoTen, LocalDate ngaySinh, String gioiTinh,
                      String sdt, String email, String diaChi, String trangThai) {
        String loi = kiemTra(hoTen, sdt, email, diaChi, ngaySinh);
        if (loi != null) return loi;
        String sql = "UPDATE docgia SET ho_ten=?, ngay_sinh=?, gioi_tinh=?, dia_chi=?, "
                + "so_dien_thoai=?, email=?, trang_thai=? WHERE ma_dg=?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, hoTen.trim());
            if (ngaySinh == null) ps.setNull(2, Types.DATE); else ps.setDate(2, Date.valueOf(ngaySinh));
            setNullable(ps, 3, gioiTinh);
            setNullable(ps, 4, diaChi);
            setNullable(ps, 5, sdt);
            setNullable(ps, 6, email);
            ps.setString(7, trangThai);
            ps.setInt(8, maDG);
            if (ps.executeUpdate() == 0) return "Không tìm thấy độc giả.";
            NhatKyDAO.ghi("Sửa độc giả", "DocGia", maDG, "Cập nhật hồ sơ " + hoTen.trim() + " (" + trangThai + ")");
            return null;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) return "Số điện thoại hoặc email đã thuộc về độc giả khác.";
            return e.getMessage();
        }
    }

    public String capNhatHoSo(DocGia hoSo) {
        if (!Validation.hoTen(hoSo.getHoTen())) return "Họ tên bắt buộc, tối đa 100 ký tự.";
        if (!Validation.soDienThoai(hoSo.getSoDienThoai())) return "Số điện thoại phải gồm 9 - 11 chữ số.";
        if (!Validation.email(hoSo.getEmail())) return "Email không đúng định dạng.";
        String sql = "UPDATE docgia SET ho_ten=?, ngay_sinh=?, gioi_tinh=?, dia_chi=?, so_dien_thoai=?, email=? WHERE ma_dg=?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, hoSo.getHoTen().trim());
            if (hoSo.getNgaySinh() == null) ps.setNull(2, Types.DATE); else ps.setDate(2, Date.valueOf(hoSo.getNgaySinh()));
            setNullable(ps, 3, hoSo.getGioiTinh());
            setNullable(ps, 4, hoSo.getDiaChi());
            ps.setString(5, hoSo.getSoDienThoai().trim());
            ps.setString(6, hoSo.getEmail().trim());
            ps.setInt(7, hoSo.getMaDG());
            ps.executeUpdate();
            NhatKyDAO.ghi("Cập nhật hồ sơ", "DocGia", hoSo.getMaDG(), "Độc giả tự cập nhật thông tin cá nhân");
            return null;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) return "Số điện thoại hoặc email đã thuộc về độc giả khác.";
            return e.getMessage();
        }
    }

    public String xoa(int maDG) {
        String check = "SELECT (SELECT COUNT(*) FROM taikhoan WHERE ma_dg=?) "
                + "+ (SELECT COUNT(*) FROM phieumuon WHERE ma_dg=?) "
                + "+ (SELECT COUNT(*) FROM phieutra WHERE ma_dg=?) "
                + "+ (SELECT COUNT(*) FROM datsach WHERE ma_dg=?) "
                + "+ (SELECT COUNT(*) FROM giosach WHERE ma_dg=?) "
                + "+ (SELECT COUNT(*) FROM vipham WHERE ma_dg=?) "
                + "+ (SELECT COUNT(*) FROM dexuat WHERE ma_dg=?)";
        try (Connection c = DBConnect.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(check)) {
                for (int i = 1; i <= 7; i++) ps.setInt(i, maDG);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return "Độc giả đã có tài khoản hoặc giao dịch, không thể xóa. Hãy chuyển trạng thái sang Bị khóa.";
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM docgia WHERE ma_dg=?")) {
                ps.setInt(1, maDG);
                if (ps.executeUpdate() == 0) return "Không tìm thấy độc giả.";
            }
            NhatKyDAO.ghi("Xóa độc giả", "DocGia", maDG, "Xóa hồ sơ #" + maDG);
            return null;
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    private String kiemTra(String hoTen, String sdt, String email, String diaChi, LocalDate ngaySinh) {
        if (!Validation.hoTen(hoTen)) return "Họ tên bắt buộc, tối đa 100 ký tự.";
        if (sdt != null && !sdt.isBlank() && !Validation.soDienThoai(sdt)) return "Số điện thoại phải gồm 9 - 11 chữ số.";
        if (email != null && !email.isBlank() && !Validation.email(email)) return "Email không đúng định dạng.";
        if (diaChi != null && diaChi.length() > 255) return "Địa chỉ tối đa 255 ký tự.";
        if (ngaySinh != null && ngaySinh.isAfter(LocalDate.now())) return "Ngày sinh không được ở tương lai.";
        return null;
    }

    private void setNullable(PreparedStatement ps, int index, String val) throws SQLException {
        if (val == null || val.isBlank()) ps.setNull(index, Types.VARCHAR);
        else ps.setString(index, val.trim());
    }
}
