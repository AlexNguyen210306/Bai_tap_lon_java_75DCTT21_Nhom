package app.dao;

import app.db.DBConnect;
import app.model.DatSach;
import app.util.Session;
import app.util.Validation;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Quan ly dat truoc sach (chuyen toan bo sp_DuyetDatSach, sp_TuChoiDatSach, sp_NhanSach, sp_HetHanDatSach).
 */
public class DatSachDAO {

    public void capNhatHetHan() {
        String sql = "UPDATE datsach SET trang_thai='Hết hạn', "
                + "ly_do_tu_choi = IFNULL(ly_do_tu_choi, 'Quá ngày hẹn nhận sách') "
                + "WHERE trang_thai='Đã duyệt' AND ngay_hen < CURDATE()";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.executeUpdate();
        } catch (SQLException ignored) {
        }
    }

    public List<DatSach> danhSach(String tuKhoa, String trangThai) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT ma_dat, ma_dg, doc_gia, IFNULL(sdt,'') AS sdt, ma_sach, ten_sach, "
                + "ngay_dat, ngay_hen, so_luong, trang_thai, IFNULL(ly_do_tu_choi,'') AS ly_do, "
                + "kha_dung, qua_han_hen FROM vw_datsachchitiet WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (trangThai != null && !trangThai.isBlank() && !"Tất cả".equals(trangThai)) {
            sql.append("AND trang_thai = ? ");
            params.add(trangThai);
        } else {
            sql.append("AND trang_thai <> 'Từ chối' ");
        }
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            String p = "%" + tuKhoa.trim() + "%";
            sql.append("AND (ten_sach LIKE ? OR doc_gia LIKE ? OR sdt LIKE ?) ");
            params.add(p);
            params.add(p);
            params.add(p);
        }
        sql.append("ORDER BY ngay_dat DESC, ma_dat DESC");
        return truyVan(sql.toString(), params);
    }

    public List<DatSach> cuaDocGia(int maDG) throws SQLException {
        String sql = "SELECT ma_dat, ma_dg, doc_gia, IFNULL(sdt,'') AS sdt, ma_sach, ten_sach, "
                + "ngay_dat, ngay_hen, so_luong, trang_thai, IFNULL(ly_do_tu_choi,'') AS ly_do, "
                + "kha_dung, qua_han_hen FROM vw_datsachchitiet WHERE ma_dg=? ORDER BY ngay_dat DESC, ma_dat DESC";
        List<Object> params = new ArrayList<>();
        params.add(maDG);
        return truyVan(sql, params);
    }

    private List<DatSach> truyVan(String sql, List<Object> params) throws SQLException {
        List<DatSach> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DatSach d = new DatSach();
                    d.setMaDat(rs.getInt("ma_dat"));
                    d.setMaDG(rs.getInt("ma_dg"));
                    d.setDocGia(rs.getString("doc_gia"));
                    d.setSdt(rs.getString("sdt"));
                    d.setMaSach(rs.getInt("ma_sach"));
                    d.setTenSach(rs.getString("ten_sach"));
                    d.setNgayDat(rs.getDate("ngay_dat").toLocalDate());
                    d.setNgayHen(rs.getDate("ngay_hen").toLocalDate());
                    d.setSoLuong(rs.getInt("so_luong"));
                    d.setTrangThai(rs.getString("trang_thai"));
                    d.setLyDoTuChoi(rs.getString("ly_do"));
                    d.setKhaDung(rs.getInt("kha_dung"));
                    d.setQuaHanHen(rs.getInt("qua_han_hen") == 1);
                    ds.add(d);
                }
            }
        }
        return ds;
    }

    /** Chuyen toan bo gio sach thanh yeu cau dat sach "Cho duyet". */
    public String datTuGio(int maDG, String sdt, LocalDate ngayHen) {
        if (!Validation.soDienThoai(sdt)) return "Số điện thoại phải gồm 9 - 11 chữ số.";
        if (ngayHen.isBefore(LocalDate.now())) return "Ngày hẹn nhận không được trước hôm nay.";
        if (ngayHen.isAfter(LocalDate.now().plusDays(14))) return "Ngày hẹn nhận chỉ được trong vòng 14 ngày.";

        try (Connection c = DBConnect.getConnection()) {
            c.setAutoCommit(false);
            try {
                List<int[]> gio = new ArrayList<>(); // [maSach, soLuong, khaDung]
                List<String> tens = new ArrayList<>();
                List<String> tts = new ArrayList<>();
                String sqlGio = "SELECT g.ma_sach, v.ten_sach, g.so_luong, v.kha_dung, v.trang_thai "
                        + "FROM giosach g JOIN vw_khosachkhadung v ON v.ma_sach = g.ma_sach "
                        + "WHERE g.ma_dg=? FOR UPDATE";
                try (PreparedStatement ps = c.prepareStatement(sqlGio)) {
                    ps.setInt(1, maDG);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            gio.add(new int[]{rs.getInt(1), rs.getInt(3), rs.getInt(4)});
                            tens.add(rs.getString(2));
                            tts.add(rs.getString(5));
                        }
                    }
                }
                if (gio.isEmpty()) { c.rollback(); return "Giỏ sách đang trống, chưa có gì để đặt."; }

                for (int i = 0; i < gio.size(); i++) {
                    if (!"Đang phục vụ".equals(tts.get(i))) {
                        c.rollback(); return "Sách \"" + tens.get(i) + "\" đang tạm ngừng phục vụ.";
                    }
                    if (gio.get(i)[2] < gio.get(i)[1]) {
                        c.rollback();
                        return "Sách \"" + tens.get(i) + "\" chỉ còn " + gio.get(i)[2]
                                + " bản, giỏ đang để " + gio.get(i)[1] + " bản.";
                    }
                    // Kiem tra trung don dang cho/da duyet
                    try (PreparedStatement ps = c.prepareStatement(
                            "SELECT 1 FROM datsach WHERE ma_dg=? AND ma_sach=? AND trang_thai IN ('Chờ duyệt','Đã duyệt') LIMIT 1")) {
                        ps.setInt(1, maDG);
                        ps.setInt(2, gio.get(i)[0]);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                c.rollback();
                                return "Cuốn \"" + tens.get(i) + "\" đã có yêu cầu đặt đang chờ xử lý. Hủy yêu cầu cũ trước khi đặt lại.";
                            }
                        }
                    }
                }

                Integer maTK = Session.getMaTKOrNull();
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO datsach (ma_dg, sdt, ma_sach, ngay_dat, ngay_hen, so_luong, trang_thai, ma_tk) "
                        + "VALUES (?, ?, ?, CURDATE(), ?, ?, 'Chờ duyệt', ?)")) {
                    for (int[] item : gio) {
                        ps.setInt(1, maDG);
                        ps.setString(2, sdt.trim());
                        ps.setInt(3, item[0]);
                        ps.setDate(4, Date.valueOf(ngayHen));
                        ps.setInt(5, item[1]);
                        if (maTK == null) ps.setNull(6, Types.INTEGER); else ps.setInt(6, maTK);
                        ps.executeUpdate();
                    }
                }
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM giosach WHERE ma_dg=?")) {
                    ps.setInt(1, maDG);
                    ps.executeUpdate();
                }
                NhatKyDAO.ghi(c, "Đặt sách", "DatSach", null,
                        "Độc giả #" + maDG + " gửi " + gio.size() + " yêu cầu, hẹn " + ngayHen);
                c.commit();
                return null;
            } catch (SQLException ex) {
                c.rollback();
                return "Không gửi được yêu cầu đặt sách: " + ex.getMessage();
            }
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public String suaYeuCau(int maDat, String sdt, LocalDate ngayHen, int soLuong) {
        if (!Validation.soDienThoai(sdt)) return "Số điện thoại phải gồm 9 - 11 chữ số.";
        if (soLuong < 1) return "Số lượng phải lớn hơn 0.";
        if (ngayHen.isBefore(LocalDate.now())) return "Ngày hẹn nhận không được trước hôm nay.";
        String sql = "UPDATE datsach SET sdt=?, ngay_hen=?, so_luong=? WHERE ma_dat=? AND trang_thai='Chờ duyệt'";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, sdt.trim());
            ps.setDate(2, Date.valueOf(ngayHen));
            ps.setInt(3, soLuong);
            ps.setInt(4, maDat);
            if (ps.executeUpdate() == 0) return "Chỉ sửa được yêu cầu đang Chờ duyệt.";
            NhatKyDAO.ghi("Sửa yêu cầu đặt sách", "DatSach", maDat, "Cập nhật SĐT/hẹn/số lượng");
            return null;
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public String duyet(int maDat) {
        try (Connection c = DBConnect.getConnection()) {
            c.setAutoCommit(false);
            try {
                int maDG, maSach, soLuong;
                String trangThai;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT ma_dg, ma_sach, so_luong, trang_thai FROM datsach WHERE ma_dat=? FOR UPDATE")) {
                    ps.setInt(1, maDat);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { c.rollback(); return "Không tìm thấy yêu cầu đặt sách."; }
                        maDG = rs.getInt(1);
                        maSach = rs.getInt(2);
                        soLuong = rs.getInt(3);
                        trangThai = rs.getString(4);
                    }
                }
                if (!"Chờ duyệt".equals(trangThai)) {
                    c.rollback(); return "Chỉ duyệt được yêu cầu đang Chờ duyệt.";
                }
                try (PreparedStatement ps = c.prepareStatement("SELECT trang_thai FROM docgia WHERE ma_dg=?")) {
                    ps.setInt(1, maDG);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next() || !"Đang hoạt động".equals(rs.getString(1))) {
                            c.rollback(); return "Độc giả đang bị khóa hoặc tạm ngừng.";
                        }
                    }
                }
                int khaDung = 0;
                try (PreparedStatement ps = c.prepareStatement("SELECT kha_dung FROM vw_khosachkhadung WHERE ma_sach=?")) {
                    ps.setInt(1, maSach);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) khaDung = rs.getInt(1);
                    }
                }
                if (khaDung < soLuong) {
                    c.rollback();
                    return "Chỉ còn " + Math.max(0, khaDung) + " bản khả dụng, không thể giữ chỗ " + soLuong + " bản.";
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE datsach SET trang_thai='Đã duyệt', ma_tk=?, ly_do_tu_choi=NULL WHERE ma_dat=?")) {
                    Integer maTK = Session.getMaTKOrNull();
                    if (maTK == null) ps.setNull(1, Types.INTEGER); else ps.setInt(1, maTK);
                    ps.setInt(2, maDat);
                    ps.executeUpdate();
                }
                NhatKyDAO.ghi(c, "Duyệt đặt sách", "DatSach", maDat, "Duyệt yêu cầu #" + maDat);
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

    /** Tu choi yeu cau dat sach va tra sach ve gio sach cua doc gia voi trang thai "Bi tu choi". */
    public String tuChoi(int maDat, String lyDo) {
        if (lyDo == null || lyDo.isBlank()) return "Phải nhập lý do từ chối.";
        try (Connection c = DBConnect.getConnection()) {
            c.setAutoCommit(false);
            try {
                int maDG, maSach, soLuong;
                String trangThai;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT ma_dg, ma_sach, so_luong, trang_thai FROM datsach WHERE ma_dat=? FOR UPDATE")) {
                    ps.setInt(1, maDat);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { c.rollback(); return "Không tìm thấy yêu cầu đặt sách."; }
                        maDG = rs.getInt(1);
                        maSach = rs.getInt(2);
                        soLuong = rs.getInt(3);
                        trangThai = rs.getString(4);
                    }
                }
                if (!"Chờ duyệt".equals(trangThai) && !"Đã duyệt".equals(trangThai)) {
                    c.rollback(); return "Chỉ từ chối được yêu cầu Chờ duyệt hoặc Đã duyệt.";
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE datsach SET trang_thai='Từ chối', ly_do_tu_choi=?, ma_tk=? WHERE ma_dat=?")) {
                    ps.setString(1, lyDo.trim());
                    Integer maTK = Session.getMaTKOrNull();
                    if (maTK == null) ps.setNull(2, Types.INTEGER); else ps.setInt(2, maTK);
                    ps.setInt(3, maDat);
                    ps.executeUpdate();
                }
                // Tra sach ve giosach
                boolean daCo;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT 1 FROM giosach WHERE ma_dg=? AND ma_sach=? FOR UPDATE")) {
                    ps.setInt(1, maDG);
                    ps.setInt(2, maSach);
                    try (ResultSet rs = ps.executeQuery()) {
                        daCo = rs.next();
                    }
                }
                if (daCo) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE giosach SET so_luong=so_luong+?, trang_thai='Bị từ chối', ly_do_tu_choi=?, ngay_them=NOW() "
                            + "WHERE ma_dg=? AND ma_sach=?")) {
                        ps.setInt(1, soLuong);
                        ps.setString(2, lyDo.trim());
                        ps.setInt(3, maDG);
                        ps.setInt(4, maSach);
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO giosach (ma_dg, ma_sach, so_luong, trang_thai, ly_do_tu_choi, ngay_them) "
                            + "VALUES (?, ?, ?, 'Bị từ chối', ?, NOW())")) {
                        ps.setInt(1, maDG);
                        ps.setInt(2, maSach);
                        ps.setInt(3, soLuong);
                        ps.setString(4, lyDo.trim());
                        ps.executeUpdate();
                    }
                }
                NhatKyDAO.ghi(c, "Từ chối đặt sách", "DatSach", maDat, "Từ chối #" + maDat + ": " + lyDo.trim());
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

    public String huy(int maDat, String lyDo) {
        try (Connection c = DBConnect.getConnection()) {
            c.setAutoCommit(false);
            try {
                String trangThai;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT trang_thai FROM datsach WHERE ma_dat=? FOR UPDATE")) {
                    ps.setInt(1, maDat);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { c.rollback(); return "Không tìm thấy yêu cầu đặt sách."; }
                        trangThai = rs.getString(1);
                    }
                }
                if (!"Chờ duyệt".equals(trangThai) && !"Đã duyệt".equals(trangThai)) {
                    c.rollback(); return "Yêu cầu đã nhận sách hoặc đã đóng, không thể hủy.";
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE datsach SET trang_thai='Đã hủy', ly_do_tu_choi=?, ma_tk=? WHERE ma_dat=?")) {
                    if (lyDo == null || lyDo.isBlank()) ps.setNull(1, Types.VARCHAR); else ps.setString(1, lyDo.trim());
                    Integer maTK = Session.getMaTKOrNull();
                    if (maTK == null) ps.setNull(2, Types.INTEGER); else ps.setInt(2, maTK);
                    ps.setInt(3, maDat);
                    ps.executeUpdate();
                }
                NhatKyDAO.ghi(c, "Hủy đặt sách", "DatSach", maDat, "Hủy yêu cầu #" + maDat);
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

    /** Doc gia nhan sach: tao phieu muon 14 ngay va cap nhat don dat -> "Da nhan sach". */
    public String nhanSach(int maDat) {
        try (Connection c = DBConnect.getConnection()) {
            c.setAutoCommit(false);
            try {
                int maDG, maSach, soLuong;
                String trangThai;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT ma_dg, ma_sach, so_luong, trang_thai FROM datsach WHERE ma_dat=? FOR UPDATE")) {
                    ps.setInt(1, maDat);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { c.rollback(); return "Không tìm thấy yêu cầu đặt sách."; }
                        maDG = rs.getInt(1);
                        maSach = rs.getInt(2);
                        soLuong = rs.getInt(3);
                        trangThai = rs.getString(4);
                    }
                }
                if (!"Đã duyệt".equals(trangThai)) {
                    c.rollback(); return "Phải duyệt yêu cầu trước khi nhận sách.";
                }
                LocalDate homNay = LocalDate.now();
                String loiMuon = MuonTraDAO.muonTrongGiaoDich(c, maDG, maSach, soLuong, homNay, homNay.plusDays(14), maDat);
                if (loiMuon != null) {
                    c.rollback(); return loiMuon;
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE datsach SET trang_thai='Đã nhận sách', ma_tk=? WHERE ma_dat=?")) {
                    Integer maTK = Session.getMaTKOrNull();
                    if (maTK == null) ps.setNull(1, Types.INTEGER); else ps.setInt(1, maTK);
                    ps.setInt(2, maDat);
                    ps.executeUpdate();
                }
                NhatKyDAO.ghi(c, "Nhận sách đặt", "DatSach", maDat, "Chuyển đơn #" + maDat + " thành phiếu mượn 14 ngày");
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
}
