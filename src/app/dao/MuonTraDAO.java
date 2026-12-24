package app.dao;

import app.db.DBConnect;
import app.model.PhieuMuon;
import app.model.PhieuTra;
import app.util.Session;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Nghiep vu Muon / Tra sach (chuyen logic sp_MuonSach, sp_TraSach, fn_TienPhat sang JDBC transaction).
 */
public class MuonTraDAO {

    /** Tinh tien phat giong fn_TienPhat ben C#. */
    public static BigDecimal tinhPhat(int soNgayTre, String tinhTrang) {
        long tien = 0;
        if (soNgayTre > 0) {
            tien = soNgayTre <= 7 ? soNgayTre * 5000L : 7 * 5000L + (soNgayTre - 7) * 10000L;
        }
        if ("Hư hỏng".equals(tinhTrang)) tien += 50000L;
        if ("Mất sách".equals(tinhTrang)) tien += 100000L;
        return BigDecimal.valueOf(tien);
    }

    // ----------------------- PHIEU MUON -----------------------

    public List<PhieuMuon> danhSachPhieuMuon(String tuKhoa, String trangThai) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT pm.ma_pm, pm.ma_dg, dg.ho_ten AS doc_gia, pm.ma_sach, ks.ten_sach, "
                + "pm.so_luong, IFNULL(t.da_tra, 0) AS da_tra, "
                + "(pm.so_luong - IFNULL(t.da_tra, 0)) AS con_lai, pm.ngay_muon, pm.han_tra, "
                + "CASE WHEN pm.trang_thai IN ('Đang mượn', 'Đã trả một phần', 'Quá hạn') AND pm.han_tra < CURDATE() "
                + "     THEN 'Quá hạn' ELSE pm.trang_thai END AS trang_thai_ht, "
                + "CASE WHEN pm.han_tra < CURDATE() THEN DATEDIFF(CURDATE(), pm.han_tra) ELSE 0 END AS tre "
                + "FROM phieumuon pm "
                + "JOIN docgia dg ON dg.ma_dg = pm.ma_dg "
                + "JOIN khosach ks ON ks.ma_sach = pm.ma_sach "
                + "LEFT JOIN (SELECT ma_pm, SUM(so_luong_tra) AS da_tra FROM phieutra WHERE trang_thai <> 'Đã hủy' GROUP BY ma_pm) t "
                + "ON t.ma_pm = pm.ma_pm WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (trangThai != null && !trangThai.isBlank() && !"Tất cả".equals(trangThai)) {
            if ("Quá hạn".equals(trangThai)) {
                sql.append("AND pm.trang_thai IN ('Đang mượn', 'Đã trả một phần', 'Quá hạn') AND pm.han_tra < CURDATE() ");
            } else {
                sql.append("AND pm.trang_thai = ? ");
                params.add(trangThai);
            }
        }
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            String p = "%" + tuKhoa.trim() + "%";
            sql.append("AND (dg.ho_ten LIKE ? OR ks.ten_sach LIKE ? OR CAST(pm.ma_pm AS CHAR) LIKE ?) ");
            params.add(p);
            params.add(p);
            params.add(p);
        }
        sql.append("ORDER BY pm.ngay_muon DESC, pm.ma_pm DESC");

        List<PhieuMuon> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PhieuMuon pm = new PhieuMuon();
                    pm.setMaPM(rs.getInt("ma_pm"));
                    pm.setMaDG(rs.getInt("ma_dg"));
                    pm.setDocGia(rs.getString("doc_gia"));
                    pm.setMaSach(rs.getInt("ma_sach"));
                    pm.setTenSach(rs.getString("ten_sach"));
                    pm.setSoLuong(rs.getInt("so_luong"));
                    pm.setDaTra(rs.getInt("da_tra"));
                    pm.setConLai(rs.getInt("con_lai"));
                    pm.setNgayMuon(rs.getDate("ngay_muon").toLocalDate());
                    pm.setHanTra(rs.getDate("han_tra").toLocalDate());
                    pm.setTrangThai(rs.getString("trang_thai_ht"));
                    pm.setSoNgayTre(rs.getInt("tre"));
                    ds.add(pm);
                }
            }
        }
        return ds;
    }

    public List<PhieuMuon> phieuMuonMo() throws SQLException {
        String sql = "SELECT ma_pm, ma_dg, doc_gia, ma_sach, ten_sach, so_luong, da_tra, con_lai, "
                + "ngay_muon, han_tra, trang_thai, so_ngay_tre FROM vw_phieumuonmo ORDER BY han_tra";
        List<PhieuMuon> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                PhieuMuon pm = new PhieuMuon();
                pm.setMaPM(rs.getInt("ma_pm"));
                pm.setMaDG(rs.getInt("ma_dg"));
                pm.setDocGia(rs.getString("doc_gia"));
                pm.setMaSach(rs.getInt("ma_sach"));
                pm.setTenSach(rs.getString("ten_sach"));
                pm.setSoLuong(rs.getInt("so_luong"));
                pm.setDaTra(rs.getInt("da_tra"));
                pm.setConLai(rs.getInt("con_lai"));
                pm.setNgayMuon(rs.getDate("ngay_muon").toLocalDate());
                pm.setHanTra(rs.getDate("han_tra").toLocalDate());
                pm.setTrangThai(rs.getString("trang_thai"));
                pm.setSoNgayTre(rs.getInt("so_ngay_tre"));
                ds.add(pm);
            }
        }
        return ds;
    }

    public String muon(int maDG, int maSach, int soLuong, LocalDate ngayMuon, LocalDate hanTra) {
        try (Connection c = DBConnect.getConnection()) {
            c.setAutoCommit(false);
            try {
                String loi = muonTrongGiaoDich(c, maDG, maSach, soLuong, ngayMuon, hanTra, null);
                if (loi != null) {
                    c.rollback();
                    return loi;
                }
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

    /** Dung chung cho muon truc tiep va nhan sach tu don dat (sp_NhanSach). */
    static String muonTrongGiaoDich(Connection c, int maDG, int maSach, int soLuong,
                                    LocalDate ngayMuon, LocalDate hanTra, Integer maDat) throws SQLException {
        if (soLuong < 1) return "Số lượng mượn phải lớn hơn 0.";
        if (hanTra.isBefore(ngayMuon)) return "Hạn trả không được trước ngày mượn.";
        if (ngayMuon.isAfter(LocalDate.now())) return "Ngày mượn không được ở tương lai.";

        // Kiem tra doc gia
        try (PreparedStatement ps = c.prepareStatement("SELECT trang_thai FROM docgia WHERE ma_dg=? FOR UPDATE")) {
            ps.setInt(1, maDG);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return "Không tìm thấy độc giả.";
                if (!"Đang hoạt động".equals(rs.getString(1))) {
                    return "Độc giả đang bị khóa hoặc tạm ngừng, không thể mượn sách.";
                }
            }
        }
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM vipham WHERE ma_dg=? AND trang_thai='Chưa xử lý' LIMIT 1")) {
            ps.setInt(1, maDG);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return "Độc giả còn vi phạm chưa xử lý, không thể mượn sách.";
            }
        }

        // Kiem tra sach & ton kha dung
        int tong;
        try (PreparedStatement ps = c.prepareStatement("SELECT so_luong, trang_thai FROM khosach WHERE ma_sach=? FOR UPDATE")) {
            ps.setInt(1, maSach);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return "Không tìm thấy sách.";
                tong = rs.getInt(1);
                if (!"Đang phục vụ".equals(rs.getString(2))) {
                    return "Sách đang tạm ngừng phục vụ, không thể mượn.";
                }
            }
        }
        int dangMuon = 0;
        String sqlDM = "SELECT IFNULL(SUM(pm.so_luong - IFNULL(t.sl, 0)), 0) FROM phieumuon pm "
                + "LEFT JOIN (SELECT ma_pm, SUM(so_luong_tra) AS sl FROM phieutra WHERE trang_thai <> 'Đã hủy' GROUP BY ma_pm) t "
                + "ON t.ma_pm = pm.ma_pm WHERE pm.ma_sach=? AND pm.trang_thai IN ('Đang mượn', 'Đã trả một phần', 'Quá hạn')";
        try (PreparedStatement ps = c.prepareStatement(sqlDM)) {
            ps.setInt(1, maSach);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) dangMuon = rs.getInt(1);
            }
        }
        int giuCho = 0;
        String sqlGC = "SELECT IFNULL(SUM(so_luong), 0) FROM datsach WHERE ma_sach=? AND trang_thai='Đã duyệt'"
                + (maDat == null ? "" : " AND ma_dat <> ?");
        try (PreparedStatement ps = c.prepareStatement(sqlGC)) {
            ps.setInt(1, maSach);
            if (maDat != null) ps.setInt(2, maDat);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) giuCho = rs.getInt(1);
            }
        }
        int khaDung = tong - dangMuon - giuCho;
        if (khaDung < soLuong) {
            return "Sách chỉ còn " + Math.max(0, khaDung) + " bản khả dụng, không đủ để mượn " + soLuong + " bản.";
        }

        int maPM;
        String sqlIns = "INSERT INTO phieumuon (ma_dg, ma_sach, so_luong, ngay_muon, han_tra, trang_thai, ma_tk, ma_dat) "
                + "VALUES (?, ?, ?, ?, ?, 'Đang mượn', ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sqlIns, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, maDG);
            ps.setInt(2, maSach);
            ps.setInt(3, soLuong);
            ps.setDate(4, Date.valueOf(ngayMuon));
            ps.setDate(5, Date.valueOf(hanTra));
            Integer maTK = Session.getMaTKOrNull();
            if (maTK == null) ps.setNull(6, Types.INTEGER); else ps.setInt(6, maTK);
            if (maDat == null) ps.setNull(7, Types.INTEGER); else ps.setInt(7, maDat);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                maPM = keys.next() ? keys.getInt(1) : 0;
            }
        }
        NhatKyDAO.ghi(c, "Lập phiếu mượn", "PhieuMuon", maPM,
                "Mượn " + soLuong + " bản sách #" + maSach + " cho độc giả #" + maDG + ", hạn " + hanTra);
        return null;
    }

    public String giaHan(int maPM, LocalDate hanTraMoi) {
        try (Connection c = DBConnect.getConnection()) {
            LocalDate ngayMuon, hanCu;
            String trangThai;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT ngay_muon, han_tra, trang_thai FROM phieumuon WHERE ma_pm=?")) {
                ps.setInt(1, maPM);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return "Không tìm thấy phiếu mượn.";
                    ngayMuon = rs.getDate("ngay_muon").toLocalDate();
                    hanCu = rs.getDate("han_tra").toLocalDate();
                    trangThai = rs.getString("trang_thai");
                }
            }
            if (!"Đang mượn".equals(trangThai) && !"Đã trả một phần".equals(trangThai) && !"Quá hạn".equals(trangThai)) {
                return "Chỉ gia hạn được phiếu đang mở.";
            }
            if (hanTraMoi.isBefore(ngayMuon)) return "Hạn trả mới không được trước ngày mượn.";
            if (!hanTraMoi.isAfter(hanCu)) return "Hạn trả mới phải sau hạn trả hiện tại.";

            try (PreparedStatement ps = c.prepareStatement("UPDATE phieumuon SET han_tra=? WHERE ma_pm=?")) {
                ps.setDate(1, Date.valueOf(hanTraMoi));
                ps.setInt(2, maPM);
                ps.executeUpdate();
            }
            NhatKyDAO.ghi("Gia hạn mượn", "PhieuMuon", maPM, "Dời hạn trả từ " + hanCu + " sang " + hanTraMoi);
            return null;
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public String huyPhieuMuon(int maPM, String lyDo) {
        try (Connection c = DBConnect.getConnection()) {
            c.setAutoCommit(false);
            try {
                String trangThai;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT trang_thai FROM phieumuon WHERE ma_pm=? FOR UPDATE")) {
                    ps.setInt(1, maPM);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { c.rollback(); return "Không tìm thấy phiếu mượn."; }
                        trangThai = rs.getString(1);
                    }
                }
                if (!"Đang mượn".equals(trangThai) && !"Đã trả một phần".equals(trangThai) && !"Quá hạn".equals(trangThai)) {
                    c.rollback(); return "Chỉ hủy được phiếu đang mở.";
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT COUNT(*) FROM phieutra WHERE ma_pm=? AND trang_thai <> 'Đã hủy'")) {
                    ps.setInt(1, maPM);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            c.rollback(); return "Phiếu đã có phiếu trả, không thể hủy. Hãy xử lý phiếu trả trước.";
                        }
                    }
                }
                try (PreparedStatement ps = c.prepareStatement("UPDATE phieumuon SET trang_thai='Đã hủy' WHERE ma_pm=?")) {
                    ps.setInt(1, maPM);
                    ps.executeUpdate();
                }
                NhatKyDAO.ghi(c, "Hủy phiếu mượn", "PhieuMuon", maPM,
                        "Hủy phiếu #" + maPM + (lyDo == null || lyDo.isBlank() ? "" : ": " + lyDo.trim()));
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

    // ----------------------- PHIEU TRA -----------------------

    public List<PhieuTra> danhSachPhieuTra(String tuKhoa, String trangThai) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT ma_pt, ma_pm, ma_dg, doc_gia, ma_sach, ten_sach, ngay_muon, han_tra, ngay_tra, "
                + "so_luong_tra, tinh_trang, tien_phat, trang_thai, so_luong_muon "
                + "FROM vw_phieutrachitiet WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (trangThai != null && !trangThai.isBlank() && !"Tất cả".equals(trangThai)) {
            sql.append("AND trang_thai = ? ");
            params.add(trangThai);
        }
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            String p = "%" + tuKhoa.trim() + "%";
            sql.append("AND (ten_sach LIKE ? OR doc_gia LIKE ? OR CAST(ma_pt AS CHAR) LIKE ?) ");
            params.add(p);
            params.add(p);
            params.add(p);
        }
        sql.append("ORDER BY ngay_tra DESC, ma_pt DESC");

        List<PhieuTra> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PhieuTra pt = new PhieuTra();
                    pt.setMaPT(rs.getInt("ma_pt"));
                    pt.setMaPM(rs.getInt("ma_pm"));
                    pt.setMaDG(rs.getInt("ma_dg"));
                    pt.setDocGia(rs.getString("doc_gia"));
                    pt.setMaSach(rs.getInt("ma_sach"));
                    pt.setTenSach(rs.getString("ten_sach"));
                    Date nm = rs.getDate("ngay_muon");
                    if (nm != null) pt.setNgayMuon(nm.toLocalDate());
                    Date ht = rs.getDate("han_tra");
                    if (ht != null) pt.setHanTra(ht.toLocalDate());
                    pt.setNgayTra(rs.getDate("ngay_tra").toLocalDate());
                    pt.setSoLuongTra(rs.getInt("so_luong_tra"));
                    pt.setTinhTrang(rs.getString("tinh_trang"));
                    pt.setTienPhat(rs.getBigDecimal("tien_phat"));
                    pt.setTrangThai(rs.getString("trang_thai"));
                    pt.setSoLuongMuon(rs.getInt("so_luong_muon"));
                    ds.add(pt);
                }
            }
        }
        return ds;
    }

    /** Lap phieu tra, tra ve mang [loi (String hoac null), tienPhat (BigDecimal)]. */
    public Object[] tra(int maPM, int soLuongTra, LocalDate ngayTra, String tinhTrang) {
        if (soLuongTra < 1) return new Object[]{"Số lượng trả phải lớn hơn 0.", BigDecimal.ZERO};
        try (Connection c = DBConnect.getConnection()) {
            c.setAutoCommit(false);
            try {
                int maDG, maSach, soLuong;
                LocalDate ngayMuon, hanTra;
                String trangThaiPM;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT ma_dg, ma_sach, so_luong, ngay_muon, han_tra, trang_thai FROM phieumuon WHERE ma_pm=? FOR UPDATE")) {
                    ps.setInt(1, maPM);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { c.rollback(); return new Object[]{"Không tìm thấy phiếu mượn.", BigDecimal.ZERO}; }
                        maDG = rs.getInt("ma_dg");
                        maSach = rs.getInt("ma_sach");
                        soLuong = rs.getInt("so_luong");
                        ngayMuon = rs.getDate("ngay_muon").toLocalDate();
                        hanTra = rs.getDate("han_tra").toLocalDate();
                        trangThaiPM = rs.getString("trang_thai");
                    }
                }
                if (!"Đang mượn".equals(trangThaiPM) && !"Đã trả một phần".equals(trangThaiPM) && !"Quá hạn".equals(trangThaiPM)) {
                    c.rollback(); return new Object[]{"Phiếu mượn đã đóng, không thể lập phiếu trả.", BigDecimal.ZERO};
                }
                if (ngayTra.isBefore(ngayMuon)) {
                    c.rollback(); return new Object[]{"Ngày trả không được trước ngày mượn.", BigDecimal.ZERO};
                }
                if (ngayTra.isAfter(LocalDate.now())) {
                    c.rollback(); return new Object[]{"Ngày trả không được ở tương lai.", BigDecimal.ZERO};
                }
                int daTra = 0;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT IFNULL(SUM(so_luong_tra), 0) FROM phieutra WHERE ma_pm=? AND trang_thai <> 'Đã hủy'")) {
                    ps.setInt(1, maPM);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) daTra = rs.getInt(1);
                    }
                }
                if (soLuongTra > soLuong - daTra) {
                    c.rollback();
                    return new Object[]{"Phiếu mượn chỉ còn " + (soLuong - daTra) + " bản chưa trả.", BigDecimal.ZERO};
                }

                int soNgayTre = ngayTra.isAfter(hanTra) ? (int) ChronoUnit.DAYS.between(hanTra, ngayTra) : 0;
                String trangThaiPT = "Mất sách".equals(tinhTrang) ? "Chưa hoàn tất"
                        : (soNgayTre > 0 ? "Hoàn tất (Trễ hạn)" : "Hoàn tất (Đúng hạn)");
                BigDecimal tienPhat = tinhPhat(soNgayTre, tinhTrang);

                int maPT;
                String sqlIns = "INSERT INTO phieutra (ma_pm, ma_dg, ma_sach, ngay_muon, han_tra, ngay_tra, "
                        + "so_luong_tra, tinh_trang, tien_phat, trang_thai, ma_tk) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = c.prepareStatement(sqlIns, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, maPM);
                    ps.setInt(2, maDG);
                    ps.setInt(3, maSach);
                    ps.setDate(4, Date.valueOf(ngayMuon));
                    ps.setDate(5, Date.valueOf(hanTra));
                    ps.setDate(6, Date.valueOf(ngayTra));
                    ps.setInt(7, soLuongTra);
                    ps.setString(8, tinhTrang);
                    ps.setBigDecimal(9, tienPhat);
                    ps.setString(10, trangThaiPT);
                    Integer maTK = Session.getMaTKOrNull();
                    if (maTK == null) ps.setNull(11, Types.INTEGER); else ps.setInt(11, maTK);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        maPT = keys.next() ? keys.getInt(1) : 0;
                    }
                }

                if ("Mất sách".equals(tinhTrang)) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE khosach SET so_luong = GREATEST(0, so_luong - ?) WHERE ma_sach=?")) {
                        ps.setInt(1, soLuongTra);
                        ps.setInt(2, maSach);
                        ps.executeUpdate();
                    }
                }

                int conLai = soLuong - daTra - soLuongTra;
                String ttMoi = conLai <= 0 ? "Đã trả đủ" : "Đã trả một phần";
                try (PreparedStatement ps = c.prepareStatement("UPDATE phieumuon SET trang_thai=? WHERE ma_pm=?")) {
                    ps.setString(1, ttMoi);
                    ps.setInt(2, maPM);
                    ps.executeUpdate();
                }

                if (tienPhat.compareTo(BigDecimal.ZERO) > 0) {
                    String loi = "Mất sách".equals(tinhTrang) ? "Mất sách khi đang mượn"
                            : ("Hư hỏng".equals(tinhTrang) ? "Làm hư hỏng sách"
                            : "Trả sách quá hạn " + soNgayTre + " ngày");
                    String hinhThuc = "Tốt".equals(tinhTrang) ? "Phạt tiền mặt" : "Bồi thường";
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO vipham (ma_dg, ma_sach, loi_vi_pham, hinh_thuc_xu_ly, so_tien_phat, trang_thai, ma_pm, ma_pt) "
                            + "VALUES (?, ?, ?, ?, ?, 'Chưa xử lý', ?, ?)")) {
                        ps.setInt(1, maDG);
                        ps.setInt(2, maSach);
                        ps.setString(3, loi);
                        ps.setString(4, hinhThuc);
                        ps.setBigDecimal(5, tienPhat);
                        ps.setInt(6, maPM);
                        ps.setInt(7, maPT);
                        ps.executeUpdate();
                    }
                }

                NhatKyDAO.ghi(c, "Lập phiếu trả", "PhieuTra", maPT,
                        "Trả " + soLuongTra + " bản cho PM #" + maPM + ", tình trạng " + tinhTrang + ", phạt " + tienPhat + "đ");
                c.commit();
                return new Object[]{null, tienPhat};
            } catch (SQLException ex) {
                c.rollback();
                return new Object[]{ex.getMessage(), BigDecimal.ZERO};
            }
        } catch (SQLException e) {
            return new Object[]{e.getMessage(), BigDecimal.ZERO};
        }
    }

    public String huyPhieuTra(int maPT, String lyDo) {
        try (Connection c = DBConnect.getConnection()) {
            c.setAutoCommit(false);
            try {
                int maPM, maSach, soLuongTra;
                String tinhTrang, trangThai;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT ma_pm, ma_sach, so_luong_tra, tinh_trang, trang_thai FROM phieutra WHERE ma_pt=? FOR UPDATE")) {
                    ps.setInt(1, maPT);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { c.rollback(); return "Không tìm thấy phiếu trả."; }
                        maPM = rs.getInt("ma_pm");
                        maSach = rs.getInt("ma_sach");
                        soLuongTra = rs.getInt("so_luong_tra");
                        tinhTrang = rs.getString("tinh_trang");
                        trangThai = rs.getString("trang_thai");
                    }
                }
                if ("Đã hủy".equals(trangThai)) {
                    c.rollback(); return "Phiếu trả đã được hủy trước đó.";
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT COUNT(*) FROM vipham WHERE ma_pt=? AND trang_thai <> 'Chưa xử lý'")) {
                    ps.setInt(1, maPT);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            c.rollback(); return "Vi phạm của phiếu trả đã được xử lý, không thể hủy phiếu.";
                        }
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE vipham SET trang_thai='Đã hủy', ghi_chu=? WHERE ma_pt=? AND trang_thai='Chưa xử lý'")) {
                    ps.setString(1, "Hủy cùng phiếu trả #" + maPT);
                    ps.setInt(2, maPT);
                    ps.executeUpdate();
                }
                if ("Mất sách".equals(tinhTrang)) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE khosach SET so_luong = so_luong + ? WHERE ma_sach=?")) {
                        ps.setInt(1, soLuongTra);
                        ps.setInt(2, maSach);
                        ps.executeUpdate();
                    }
                }
                try (PreparedStatement ps = c.prepareStatement("UPDATE phieutra SET trang_thai='Đã hủy' WHERE ma_pt=?")) {
                    ps.setInt(1, maPT);
                    ps.executeUpdate();
                }
                // Tinh lai trang thai phieu muon
                int soLuongMuon = 0, daTra = 0;
                try (PreparedStatement ps = c.prepareStatement("SELECT so_luong FROM phieumuon WHERE ma_pm=? FOR UPDATE")) {
                    ps.setInt(1, maPM);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) soLuongMuon = rs.getInt(1);
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT IFNULL(SUM(so_luong_tra), 0) FROM phieutra WHERE ma_pm=? AND trang_thai <> 'Đã hủy'")) {
                    ps.setInt(1, maPM);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) daTra = rs.getInt(1);
                    }
                }
                String ttMoi = (soLuongMuon - daTra) <= 0 ? "Đã trả đủ" : (daTra > 0 ? "Đã trả một phần" : "Đang mượn");
                try (PreparedStatement ps = c.prepareStatement("UPDATE phieumuon SET trang_thai=? WHERE ma_pm=?")) {
                    ps.setString(1, ttMoi);
                    ps.setInt(2, maPM);
                    ps.executeUpdate();
                }
                NhatKyDAO.ghi(c, "Hủy phiếu trả", "PhieuTra", maPT,
                        "Hủy phiếu trả #" + maPT + (lyDo == null || lyDo.isBlank() ? "" : ": " + lyDo.trim()));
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
