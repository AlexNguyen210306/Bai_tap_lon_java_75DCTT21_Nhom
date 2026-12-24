package app.dao;

import app.db.DBConnect;
import app.model.DeXuat;
import app.util.Session;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Quan ly de xuat bo sung sach (bao gom tuy chon tao dau sach khi chap nhan).
 */
public class DeXuatDAO {

    public List<DeXuat> danhSach(String tuKhoa, String trangThai) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT dx.ma_dx, dx.ten_sach_dx, IFNULL(dg.ho_ten, dx.nguoi_de_xuat) AS nguoi_dx, "
                + "dx.trang_thai, IFNULL(dx.ly_do_tu_choi,'') AS ly_do_tc, dx.ma_dg, "
                + "ks.ten_sach AS sach_kq, dx.ngay_gui, IFNULL(dx.tac_gia_sach,'') AS tac_gia, "
                + "IFNULL(dx.ly_do_dx,'') AS ly_do_dx "
                + "FROM dexuat dx LEFT JOIN docgia dg ON dg.ma_dg = dx.ma_dg "
                + "LEFT JOIN khosach ks ON ks.ma_sach = dx.ma_sach_kq WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (trangThai != null && !trangThai.isBlank() && !"Tất cả".equals(trangThai)) {
            sql.append("AND dx.trang_thai = ? ");
            params.add(trangThai);
        }
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            String p = "%" + tuKhoa.trim() + "%";
            sql.append("AND (dx.ten_sach_dx LIKE ? OR dg.ho_ten LIKE ? OR dx.nguoi_de_xuat LIKE ?) ");
            params.add(p);
            params.add(p);
            params.add(p);
        }
        sql.append("ORDER BY dx.ngay_gui DESC, dx.ma_dx DESC");
        return truyVan(sql.toString(), params);
    }

    public List<DeXuat> cuaDocGia(int maDG) throws SQLException {
        String sql = "SELECT dx.ma_dx, dx.ten_sach_dx, IFNULL(dg.ho_ten, dx.nguoi_de_xuat) AS nguoi_dx, "
                + "dx.trang_thai, IFNULL(dx.ly_do_tu_choi,'') AS ly_do_tc, dx.ma_dg, "
                + "NULL AS sach_kq, dx.ngay_gui, IFNULL(dx.tac_gia_sach,'') AS tac_gia, "
                + "IFNULL(dx.ly_do_dx,'') AS ly_do_dx "
                + "FROM dexuat dx LEFT JOIN docgia dg ON dg.ma_dg = dx.ma_dg "
                + "WHERE dx.ma_dg=? ORDER BY dx.ngay_gui DESC, dx.ma_dx DESC";
        List<Object> params = new ArrayList<>();
        params.add(maDG);
        return truyVan(sql, params);
    }

    private List<DeXuat> truyVan(String sql, List<Object> params) throws SQLException {
        List<DeXuat> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DeXuat d = new DeXuat();
                    d.setMaDX(rs.getInt("ma_dx"));
                    d.setTenSachDX(rs.getString("ten_sach_dx"));
                    d.setNguoiDeXuat(rs.getString("nguoi_dx"));
                    d.setTrangThai(rs.getString("trang_thai"));
                    d.setLyDoTuChoi(rs.getString("ly_do_tc"));
                    int mdg = rs.getInt("ma_dg");
                    d.setMaDG(rs.wasNull() ? null : mdg);
                    d.setSachKetQua(rs.getString("sach_kq"));
                    Timestamp ts = rs.getTimestamp("ngay_gui");
                    if (ts != null) d.setNgayGui(ts.toLocalDateTime());
                    d.setTacGiaSach(rs.getString("tac_gia"));
                    d.setLyDoDX(rs.getString("ly_do_dx"));
                    ds.add(d);
                }
            }
        }
        return ds;
    }

    private String kiemTraSachDaCo(Connection c, String tenSach) throws SQLException {
        String sql = "SELECT ten_sach FROM khosach WHERE LOWER(ten_sach) = LOWER(?) "
                + "OR LOWER(ten_sach) LIKE CONCAT(LOWER(?), '%') LIMIT 1";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tenSach.trim());
            ps.setString(2, tenSach.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    public String gui(int maDG, String tenSach, String tacGia, String lyDo) {
        String ten = tenSach == null ? "" : tenSach.trim();
        if (ten.isEmpty() || ten.length() > 200) return "Nhập tên sách đề xuất, tối đa 200 ký tự.";
        try (Connection c = DBConnect.getConnection()) {
            String co = kiemTraSachDaCo(c, ten);
            if (co != null) return "Sách \"" + co + "\" đã có trong thư viện, không cần đề xuất.";
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT 1 FROM dexuat WHERE ma_dg=? AND ten_sach_dx=? AND ngay_gui >= DATE_SUB(NOW(), INTERVAL 7 DAY) LIMIT 1")) {
                ps.setInt(1, maDG);
                ps.setString(2, ten);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return "Bạn đã đề xuất cuốn này trong 7 ngày gần đây.";
                }
            }
            String hoTen = "";
            try (PreparedStatement ps = c.prepareStatement("SELECT ho_ten FROM docgia WHERE ma_dg=?")) {
                ps.setInt(1, maDG);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) hoTen = rs.getString(1);
                }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO dexuat (ten_sach_dx, nguoi_de_xuat, ma_dg, trang_thai, tac_gia_sach, ly_do_dx) "
                    + "VALUES (?, ?, ?, 'Chờ xử lý', ?, ?)")) {
                ps.setString(1, ten);
                ps.setString(2, hoTen);
                ps.setInt(3, maDG);
                if (tacGia == null || tacGia.isBlank()) ps.setNull(4, Types.VARCHAR); else ps.setString(4, tacGia.trim());
                if (lyDo == null || lyDo.isBlank()) ps.setNull(5, Types.VARCHAR); else ps.setString(5, lyDo.trim());
                ps.executeUpdate();
            }
            NhatKyDAO.ghi("Gửi đề xuất", "DeXuat", null, "Độc giả #" + maDG + " đề xuất \"" + ten + "\"");
            return null;
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public String sua(int maDX, int maDG, String tenSach, String tacGia, String lyDo) {
        String ten = tenSach == null ? "" : tenSach.trim();
        if (ten.isEmpty() || ten.length() > 200) return "Nhập tên sách đề xuất, tối đa 200 ký tự.";
        try (Connection c = DBConnect.getConnection()) {
            String co = kiemTraSachDaCo(c, ten);
            if (co != null) return "Sách \"" + co + "\" đã có trong thư viện, không cần đề xuất.";
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE dexuat SET ten_sach_dx=?, tac_gia_sach=?, ly_do_dx=? "
                    + "WHERE ma_dx=? AND ma_dg=? AND trang_thai='Chờ xử lý'")) {
                ps.setString(1, ten);
                if (tacGia == null || tacGia.isBlank()) ps.setNull(2, Types.VARCHAR); else ps.setString(2, tacGia.trim());
                if (lyDo == null || lyDo.isBlank()) ps.setNull(3, Types.VARCHAR); else ps.setString(3, lyDo.trim());
                ps.setInt(4, maDX);
                ps.setInt(5, maDG);
                if (ps.executeUpdate() == 0) return "Chỉ chỉnh sửa được đề xuất đang Chờ xử lý của chính bạn.";
            }
            NhatKyDAO.ghi("Sửa đề xuất", "DeXuat", maDX, "Sửa đề xuất #" + maDX);
            return null;
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public String rut(int maDX, int maDG) {
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE dexuat SET trang_thai='Đã hủy' WHERE ma_dx=? AND ma_dg=? AND trang_thai='Chờ xử lý'")) {
            ps.setInt(1, maDX);
            ps.setInt(2, maDG);
            if (ps.executeUpdate() == 0) return "Chỉ rút được đề xuất đang Chờ xử lý của chính bạn.";
            NhatKyDAO.ghi("Rút đề xuất", "DeXuat", maDX, "Độc giả #" + maDG + " rút đề xuất #" + maDX);
            return null;
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    /** Duyet hoac tu choi de xuat; co the tao luon dau sach moi trong kho. */
    public String duyet(int maDX, boolean chapNhan, String lyDoTuChoi, boolean taoSach,
                        Integer maTL, Integer maTG, Integer maNXB, Integer namXB, Integer soLuong) {
        try (Connection c = DBConnect.getConnection()) {
            c.setAutoCommit(false);
            try {
                String trangThai, tenSach;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT trang_thai, ten_sach_dx FROM dexuat WHERE ma_dx=? FOR UPDATE")) {
                    ps.setInt(1, maDX);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { c.rollback(); return "Không tìm thấy đề xuất."; }
                        trangThai = rs.getString(1);
                        tenSach = rs.getString(2);
                    }
                }
                if (!"Chờ xử lý".equals(trangThai)) {
                    c.rollback(); return "Đề xuất đã được xử lý.";
                }
                Integer maTK = Session.getMaTKOrNull();
                if (!chapNhan) {
                    if (lyDoTuChoi == null || lyDoTuChoi.isBlank()) {
                        c.rollback(); return "Phải nhập lý do từ chối.";
                    }
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE dexuat SET trang_thai='Từ chối', ly_do_tu_choi=?, ma_tk=?, thoi_diem_xu_ly=NOW() WHERE ma_dx=?")) {
                        ps.setString(1, lyDoTuChoi.trim());
                        if (maTK == null) ps.setNull(2, Types.INTEGER); else ps.setInt(2, maTK);
                        ps.setInt(3, maDX);
                        ps.executeUpdate();
                    }
                    NhatKyDAO.ghi(c, "Từ chối đề xuất", "DeXuat", maDX, "Từ chối đề xuất #" + maDX + ": " + lyDoTuChoi.trim());
                    c.commit();
                    return null;
                }

                Integer maSachKQ = null;
                if (taoSach) {
                    if (maTL == null || maTG == null || maNXB == null) {
                        c.rollback(); return "Phải chọn đủ thể loại, tác giả và nhà xuất bản.";
                    }
                    if (soLuong == null || soLuong < 1) {
                        c.rollback(); return "Số lượng phải lớn hơn 0.";
                    }
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO khosach (ten_sach, ma_tl, ma_tg, ma_nxb, nam_xuat_ban, so_luong, trang_thai) "
                            + "VALUES (?, ?, ?, ?, ?, ?, 'Đang phục vụ')", Statement.RETURN_GENERATED_KEYS)) {
                        ps.setString(1, tenSach);
                        ps.setInt(2, maTL);
                        ps.setInt(3, maTG);
                        ps.setInt(4, maNXB);
                        if (namXB == null) ps.setNull(5, Types.INTEGER); else ps.setInt(5, namXB);
                        ps.setInt(6, soLuong);
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (keys.next()) maSachKQ = keys.getInt(1);
                        }
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE dexuat SET trang_thai='Chấp nhận', ly_do_tu_choi=NULL, ma_tk=?, ma_sach_kq=?, thoi_diem_xu_ly=NOW() WHERE ma_dx=?")) {
                    if (maTK == null) ps.setNull(1, Types.INTEGER); else ps.setInt(1, maTK);
                    if (maSachKQ == null) ps.setNull(2, Types.INTEGER); else ps.setInt(2, maSachKQ);
                    ps.setInt(3, maDX);
                    ps.executeUpdate();
                }
                NhatKyDAO.ghi(c, "Duyệt đề xuất", "DeXuat", maDX,
                        "Chấp nhận đề xuất #" + maDX + (maSachKQ == null ? "" : ", tạo sách #" + maSachKQ));
                c.commit();
                return null;
            } catch (SQLException ex) {
                c.rollback();
                if (ex.getErrorCode() == 1062) return "Đầu sách cùng tên và tác giả đã có trong kho.";
                return ex.getMessage();
            }
        } catch (SQLException e) {
            return e.getMessage();
        }
    }
}
