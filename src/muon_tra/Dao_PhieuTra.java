package muon_tra;

import chung.DBConnect;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Câu lệnh SQL của bảng phieu_tra và chi_tiet_phieu_tra
public class Dao_PhieuTra {

    // Tìm theo mã phiếu trả, mã phiếu mượn hoặc tên độc giả
    public List<Model_PhieuTra> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT pt.*, pm.han_tra, dg.ho_ten,"
                   + " GROUP_CONCAT(CONCAT(s.ten_sach, ' (', ct.so_luong, ')') SEPARATOR ', ') AS cac_sach"
                   + " FROM phieu_tra pt"
                   + " JOIN phieu_muon pm ON pt.ma_phieu_muon = pm.ma_phieu_muon"
                   + " JOIN doc_gia dg ON pm.ma_doc_gia = dg.ma_doc_gia"
                   + " LEFT JOIN chi_tiet_phieu_tra ct ON pt.ma_phieu_tra = ct.ma_phieu_tra"
                   + " LEFT JOIN sach s ON ct.ma_sach = s.ma_sach"
                   + " WHERE pt.ma_phieu_tra LIKE ? OR pt.ma_phieu_muon LIKE ? OR dg.ho_ten LIKE ?"
                   + " GROUP BY pt.ma_phieu_tra"
                   + " ORDER BY pt.ma_phieu_tra DESC";
        List<Model_PhieuTra> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String k = "%" + tuKhoa + "%";
            ps.setString(1, k);
            ps.setString(2, k);
            ps.setString(3, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Model_PhieuTra pt = new Model_PhieuTra(
                            rs.getInt("ma_phieu_tra"),
                            rs.getInt("ma_phieu_muon"),
                            rs.getDate("ngay_tra").toLocalDate(),
                            null);
                    pt.setHanTra(rs.getDate("han_tra").toLocalDate());
                    pt.setTenDocGia(rs.getString("ho_ten"));
                    pt.setTenCacSach(rs.getString("cac_sach"));
                    ds.add(pt);
                }
            }
        }
        return ds;
    }

    // Các sách nằm trong một phiếu trả
    public List<Model_ChiTietSach> layChiTiet(int maPhieuTra) throws SQLException {
        return docSach("SELECT ct.ma_sach, s.ten_sach, ct.so_luong, ct.tinh_trang"
                + " FROM chi_tiet_phieu_tra ct JOIN sach s ON ct.ma_sach = s.ma_sach"
                + " WHERE ct.ma_phieu_tra = ? ORDER BY ct.ma_sach", maPhieuTra);
    }

    // Sách còn phải trả của một phiếu mượn = số đã mượn - số đã trả ở các phiếu trả khác.
    // maBoQua: khi sửa thì bỏ qua chính phiếu trả đang sửa; thêm mới thì truyền 0
    public List<Model_ChiTietSach> laySachChuaTra(int maPhieuMuon, int maBoQua) throws SQLException {
        String sql = "SELECT ct.ma_sach, s.ten_sach,"
                   + " ct.so_luong - COALESCE((SELECT SUM(ctt.so_luong)"
                   + "   FROM chi_tiet_phieu_tra ctt"
                   + "   JOIN phieu_tra pt ON ctt.ma_phieu_tra = pt.ma_phieu_tra"
                   + "   WHERE pt.ma_phieu_muon = ct.ma_phieu_muon AND ctt.ma_sach = ct.ma_sach"
                   + "   AND pt.ma_phieu_tra <> ?), 0) AS con_lai, 'BINH_THUONG'"
                   + " FROM chi_tiet_phieu_muon ct JOIN sach s ON ct.ma_sach = s.ma_sach"
                   + " WHERE ct.ma_phieu_muon = ? HAVING con_lai > 0 ORDER BY ct.ma_sach";
        return docSach(sql, maBoQua, maPhieuMuon);
    }

    // Chạy câu SELECT trả về 4 cột: mã sách, tên sách, số lượng, tình trạng
    private List<Model_ChiTietSach> docSach(String sql, int... thamSo) throws SQLException {
        List<Model_ChiTietSach> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < thamSo.length; i++) ps.setInt(i + 1, thamSo[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new Model_ChiTietSach(rs.getInt(1), rs.getString(2),
                            rs.getInt(3), rs.getString(4)));
                }
            }
        }
        return ds;
    }

    // Lập phiếu trả: thêm phiếu, thêm từng sách, cộng kho, cập nhật trạng thái phiếu mượn
    public void them(Model_PhieuTra pt) throws SQLException {
        String sql = "INSERT INTO phieu_tra (ma_phieu_muon, ngay_tra) VALUES (?, ?)";
        try (Connection c = DBConnect.getConnection()) {
            c.setAutoCommit(false);
            try {
                int maMoi;
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, pt.getMaPhieuMuon());
                    ps.setDate(2, Date.valueOf(pt.getNgayTra()));
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        maMoi = rs.getInt(1);
                    }
                }
                themChiTiet(c, maMoi, pt.getDsSach());
                capNhatTrangThai(c, pt.getMaPhieuMuon());
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // Sửa: lấy lại sách đã cộng vào kho, xóa chi tiết cũ, rồi ghi chi tiết mới.
    // Trả về false khi sách đã được người khác mượn mất, kho không đủ để lấy lại
    public boolean sua(Model_PhieuTra pt) throws SQLException {
        try (Connection c = DBConnect.getConnection()) {
            c.setAutoCommit(false);
            try {
                truKho(c, pt.getMaPhieuTra());
                chayTheoMa(c, "DELETE FROM chi_tiet_phieu_tra WHERE ma_phieu_tra = ?",
                        pt.getMaPhieuTra());
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE phieu_tra SET ngay_tra = ? WHERE ma_phieu_tra = ?")) {
                    ps.setDate(1, Date.valueOf(pt.getNgayTra()));
                    ps.setInt(2, pt.getMaPhieuTra());
                    ps.executeUpdate();
                }
                themChiTiet(c, pt.getMaPhieuTra(), pt.getDsSach());
                capNhatTrangThai(c, pt.getMaPhieuMuon());
                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                if (laLoiAmKho(e)) return false;
                throw e;
            }
        }
    }

    // Xóa phiếu trả: sách quay lại trạng thái đang được mượn nên kho bị trừ đi
    public boolean xoa(Model_PhieuTra pt) throws SQLException {
        try (Connection c = DBConnect.getConnection()) {
            c.setAutoCommit(false);
            try {
                truKho(c, pt.getMaPhieuTra());
                chayTheoMa(c, "DELETE FROM phieu_tra WHERE ma_phieu_tra = ?", pt.getMaPhieuTra());
                capNhatTrangThai(c, pt.getMaPhieuMuon());
                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                if (laLoiAmKho(e)) return false;
                throw e;
            }
        }
    }

    // Bảng sach có CHECK (so_luong >= 0), trừ quá số trong kho thì database báo lỗi:
    // MariaDB (XAMPP) là mã 4025, MySQL là mã 3819
    private boolean laLoiAmKho(SQLException e) {
        return e.getErrorCode() == 4025 || e.getErrorCode() == 3819;
    }

    // Ghi từng sách vào phiếu trả và cộng kho. Sách MAT thì không cộng vì không còn sách
    private void themChiTiet(Connection c, int maPhieuTra, List<Model_ChiTietSach> ds)
            throws SQLException {
        String sqlCT = "INSERT INTO chi_tiet_phieu_tra (ma_phieu_tra, ma_sach, tinh_trang, so_luong)"
                     + " VALUES (?, ?, ?, ?)";
        String sqlKho = "UPDATE sach SET so_luong = so_luong + ? WHERE ma_sach = ?";
        try (PreparedStatement psCT = c.prepareStatement(sqlCT);
             PreparedStatement psKho = c.prepareStatement(sqlKho)) {
            for (Model_ChiTietSach ct : ds) {
                psCT.setInt(1, maPhieuTra);
                psCT.setInt(2, ct.getMaSach());
                psCT.setString(3, ct.getTinhTrang());
                psCT.setInt(4, ct.getSoLuong());
                psCT.executeUpdate();

                if (!"MAT".equals(ct.getTinhTrang())) {
                    psKho.setInt(1, ct.getSoLuong());
                    psKho.setInt(2, ct.getMaSach());
                    psKho.executeUpdate();
                }
            }
        }
    }

    // Trừ khỏi kho những sách mà phiếu trả này từng cộng vào.
    // Một sách có thể nằm ở 2 dòng (bình thường và hỏng) nên phải SUM trước
    private void truKho(Connection c, int maPhieuTra) throws SQLException {
        chayTheoMa(c, "UPDATE sach s JOIN (SELECT ma_sach, SUM(so_luong) AS tong"
                + " FROM chi_tiet_phieu_tra WHERE ma_phieu_tra = ? AND tinh_trang <> 'MAT'"
                + " GROUP BY ma_sach) t ON s.ma_sach = t.ma_sach"
                + " SET s.so_luong = s.so_luong - t.tong", maPhieuTra);
    }

    // Trả đủ số sách đã mượn thì phiếu mượn thành DA_TRA, còn thiếu thì vẫn là DANG_MUON
    private void capNhatTrangThai(Connection c, int maPhieuMuon) throws SQLException {
        String sql = "UPDATE phieu_muon SET trang_thai = IF("
                   + " (SELECT COALESCE(SUM(so_luong), 0) FROM chi_tiet_phieu_muon WHERE ma_phieu_muon = ?)"
                   + " <= (SELECT COALESCE(SUM(ct.so_luong), 0) FROM chi_tiet_phieu_tra ct"
                   + "     JOIN phieu_tra pt ON ct.ma_phieu_tra = pt.ma_phieu_tra"
                   + "     WHERE pt.ma_phieu_muon = ?),"
                   + " 'DA_TRA', 'DANG_MUON') WHERE ma_phieu_muon = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maPhieuMuon);
            ps.setInt(2, maPhieuMuon);
            ps.setInt(3, maPhieuMuon);
            ps.executeUpdate();
        }
    }

    private void chayTheoMa(Connection c, String sql, int ma) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, ma);
            ps.executeUpdate();
        }
    }

    // Các phiếu mượn chưa trả hết, để đưa vào ô chọn
    public List<Model_PhieuMuon> layPhieuDangMuon() throws SQLException {
        String sql = "SELECT pm.*, dg.ho_ten FROM phieu_muon pm"
                   + " JOIN doc_gia dg ON pm.ma_doc_gia = dg.ma_doc_gia"
                   + " WHERE pm.trang_thai = 'DANG_MUON' ORDER BY pm.ma_phieu_muon";
        List<Model_PhieuMuon> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) ds.add(docPhieuMuon(rs));
        }
        return ds;
    }

    // Lấy một phiếu mượn theo mã, không có thì trả về null
    public Model_PhieuMuon layPhieuMuon(int maPhieuMuon) throws SQLException {
        String sql = "SELECT pm.*, dg.ho_ten FROM phieu_muon pm"
                   + " JOIN doc_gia dg ON pm.ma_doc_gia = dg.ma_doc_gia WHERE pm.ma_phieu_muon = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maPhieuMuon);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? docPhieuMuon(rs) : null;
            }
        }
    }

    private Model_PhieuMuon docPhieuMuon(ResultSet rs) throws SQLException {
        Model_PhieuMuon pm = new Model_PhieuMuon(
                rs.getInt("ma_phieu_muon"),
                rs.getInt("ma_doc_gia"),
                rs.getDate("ngay_muon").toLocalDate(),
                rs.getDate("han_tra").toLocalDate(),
                rs.getString("trang_thai"),
                null);
        pm.setTenDocGia(rs.getString("ho_ten"));
        return pm;
    }
}
