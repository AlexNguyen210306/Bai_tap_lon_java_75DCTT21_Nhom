package muon_tra;

import chung.DBConnect;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Câu lệnh SQL của bảng phieu_muon và chi_tiet_phieu_muon
// Quy ước: sach.so_luong là số cuốn còn trong kho. Mượn thì trừ đi, trả thì cộng lại
public class Dao_PhieuMuon {

    // Tìm theo mã phiếu, tên độc giả hoặc tên sách. Từ khóa rỗng thì lấy tất cả
    // GROUP_CONCAT: nối tên các sách trong cùng một phiếu thành một chuỗi
    public List<Model_PhieuMuon> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT pm.*, dg.ho_ten,"
                   + " GROUP_CONCAT(CONCAT(s.ten_sach, ' (', ct.so_luong, ')') SEPARATOR ', ') AS cac_sach"
                   + " FROM phieu_muon pm"
                   + " JOIN doc_gia dg ON pm.ma_doc_gia = dg.ma_doc_gia"
                   + " LEFT JOIN chi_tiet_phieu_muon ct ON pm.ma_phieu_muon = ct.ma_phieu_muon"
                   + " LEFT JOIN sach s ON ct.ma_sach = s.ma_sach"
                   + " GROUP BY pm.ma_phieu_muon"
                   + " HAVING pm.ma_phieu_muon LIKE ? OR dg.ho_ten LIKE ? OR cac_sach LIKE ?"
                   + " ORDER BY pm.ma_phieu_muon DESC";
        List<Model_PhieuMuon> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String k = "%" + tuKhoa + "%";
            ps.setString(1, k);
            ps.setString(2, k);
            ps.setString(3, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Model_PhieuMuon pm = new Model_PhieuMuon(
                            rs.getInt("ma_phieu_muon"),
                            rs.getInt("ma_doc_gia"),
                            rs.getDate("ngay_muon").toLocalDate(),
                            rs.getDate("han_tra").toLocalDate(),
                            rs.getString("trang_thai"),
                            null);
                    pm.setTenDocGia(rs.getString("ho_ten"));
                    pm.setTenCacSach(rs.getString("cac_sach"));
                    ds.add(pm);
                }
            }
        }
        return ds;
    }

    // Các sách nằm trong một phiếu mượn
    public List<Model_ChiTietSach> layChiTiet(int maPhieuMuon) throws SQLException {
        String sql = "SELECT ct.ma_sach, s.ten_sach, ct.so_luong"
                   + " FROM chi_tiet_phieu_muon ct JOIN sach s ON ct.ma_sach = s.ma_sach"
                   + " WHERE ct.ma_phieu_muon = ? ORDER BY ct.ma_sach";
        List<Model_ChiTietSach> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maPhieuMuon);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new Model_ChiTietSach(rs.getInt(1), rs.getString(2), rs.getInt(3), null));
                }
            }
        }
        return ds;
    }

    // Lập phiếu mượn gồm 3 việc: thêm phiếu, thêm từng sách, trừ kho.
    // Transaction: cả 3 việc cùng thành công (commit) hoặc cùng bị hủy (rollback).
    // Trả về false khi kho không đủ sách
    public boolean them(Model_PhieuMuon pm) throws SQLException {
        String sql = "INSERT INTO phieu_muon (ma_doc_gia, ngay_muon, han_tra, trang_thai)"
                   + " VALUES (?, ?, ?, 'DANG_MUON')";
        try (Connection c = DBConnect.getConnection()) {
            c.setAutoCommit(false); // bắt đầu transaction
            try {
                int maMoi;
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, pm.getMaDocGia());
                    ps.setDate(2, Date.valueOf(pm.getNgayMuon()));
                    ps.setDate(3, Date.valueOf(pm.getHanTra()));
                    ps.executeUpdate();
                    // Lấy mã phiếu mà MySQL vừa tự tăng
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        maMoi = rs.getInt(1);
                    }
                }
                if (!themChiTiet(c, maMoi, pm.getDsSach())) {
                    c.rollback();
                    return false;
                }
                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // Sửa: trả sách cũ về kho, xóa chi tiết cũ, rồi ghi lại chi tiết mới
    public boolean sua(Model_PhieuMuon pm) throws SQLException {
        String sql = "UPDATE phieu_muon SET ma_doc_gia = ?, ngay_muon = ?, han_tra = ?"
                   + " WHERE ma_phieu_muon = ?";
        try (Connection c = DBConnect.getConnection()) {
            c.setAutoCommit(false);
            try {
                traSachVeKho(c, pm.getMaPhieuMuon());
                chayTheoMa(c, "DELETE FROM chi_tiet_phieu_muon WHERE ma_phieu_muon = ?",
                        pm.getMaPhieuMuon());
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setInt(1, pm.getMaDocGia());
                    ps.setDate(2, Date.valueOf(pm.getNgayMuon()));
                    ps.setDate(3, Date.valueOf(pm.getHanTra()));
                    ps.setInt(4, pm.getMaPhieuMuon());
                    ps.executeUpdate();
                }
                if (!themChiTiet(c, pm.getMaPhieuMuon(), pm.getDsSach())) {
                    c.rollback();
                    return false;
                }
                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // Xóa: trả sách về kho rồi xóa phiếu. Chi tiết tự xóa theo nhờ ON DELETE CASCADE.
    // Phiếu đang có vi phạm thì MySQL báo lỗi 1451, không xóa được
    public void xoa(int maPhieuMuon) throws SQLException {
        try (Connection c = DBConnect.getConnection()) {
            c.setAutoCommit(false);
            try {
                traSachVeKho(c, maPhieuMuon);
                chayTheoMa(c, "DELETE FROM phieu_muon WHERE ma_phieu_muon = ?", maPhieuMuon);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // Ghi từng sách vào phiếu và trừ kho. Trả về false khi có sách không đủ
    private boolean themChiTiet(Connection c, int maPhieuMuon, List<Model_ChiTietSach> ds)
            throws SQLException {
        // Điều kiện so_luong >= ? giúp kho không bao giờ bị âm
        String sqlKho = "UPDATE sach SET so_luong = so_luong - ? WHERE ma_sach = ? AND so_luong >= ?";
        String sqlCT = "INSERT INTO chi_tiet_phieu_muon (ma_phieu_muon, ma_sach, so_luong)"
                     + " VALUES (?, ?, ?)";
        try (PreparedStatement psKho = c.prepareStatement(sqlKho);
             PreparedStatement psCT = c.prepareStatement(sqlCT)) {
            for (Model_ChiTietSach ct : ds) {
                psKho.setInt(1, ct.getSoLuong());
                psKho.setInt(2, ct.getMaSach());
                psKho.setInt(3, ct.getSoLuong());
                if (psKho.executeUpdate() == 0) return false; // không dòng nào đổi: kho thiếu sách

                psCT.setInt(1, maPhieuMuon);
                psCT.setInt(2, ct.getMaSach());
                psCT.setInt(3, ct.getSoLuong());
                psCT.executeUpdate();
            }
        }
        return true;
    }

    // Cộng lại vào kho toàn bộ sách của phiếu
    private void traSachVeKho(Connection c, int maPhieuMuon) throws SQLException {
        chayTheoMa(c, "UPDATE sach s JOIN chi_tiet_phieu_muon ct ON s.ma_sach = ct.ma_sach"
                + " SET s.so_luong = s.so_luong + ct.so_luong WHERE ct.ma_phieu_muon = ?", maPhieuMuon);
    }

    // Chạy một câu lệnh chỉ có một dấu ? là mã
    private void chayTheoMa(Connection c, String sql, int ma) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, ma);
            ps.executeUpdate();
        }
    }

    // Phiếu đã trả một phần hoặc toàn bộ thì không được sửa, xóa nữa
    public boolean daCoPhieuTra(int maPhieuMuon) throws SQLException {
        return docSo("SELECT COUNT(*) FROM phieu_tra WHERE ma_phieu_muon = ?", maPhieuMuon) > 0;
    }

    // Số cuốn độc giả đang giữ = đã mượn - đã trả, không tính phiếu maBoQua.
    // Thêm mới thì truyền maBoQua = 0; khi sửa thì bỏ qua chính phiếu đang sửa
    public int soSachDangGiu(int maDocGia, int maBoQua) throws SQLException {
        int daMuon = docSo("SELECT COALESCE(SUM(ct.so_luong), 0) FROM chi_tiet_phieu_muon ct"
                + " JOIN phieu_muon pm ON ct.ma_phieu_muon = pm.ma_phieu_muon"
                + " WHERE pm.ma_doc_gia = ? AND pm.ma_phieu_muon <> ?", maDocGia, maBoQua);
        int daTra = docSo("SELECT COALESCE(SUM(ct.so_luong), 0) FROM chi_tiet_phieu_tra ct"
                + " JOIN phieu_tra pt ON ct.ma_phieu_tra = pt.ma_phieu_tra"
                + " JOIN phieu_muon pm ON pt.ma_phieu_muon = pm.ma_phieu_muon"
                + " WHERE pm.ma_doc_gia = ? AND pm.ma_phieu_muon <> ?", maDocGia, maBoQua);
        return daMuon - daTra;
    }

    // Đọc con số của một nội quy: mã 1 là số sách tối đa, mã 2 là số ngày tối đa
    public int layGiaTriNoiQuy(int maNoiQuy) throws SQLException {
        return docSo("SELECT COALESCE(SUM(gia_tri), 0) FROM noi_quy WHERE ma_noi_quy = ?", maNoiQuy);
    }

    // Chạy câu SELECT chỉ trả về một con số. thamSo lần lượt điền vào các dấu ?
    private int docSo(String sql, int... thamSo) throws SQLException {
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < thamSo.length; i++) ps.setInt(i + 1, thamSo[i]);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // Hai hàm dưới lấy danh sách cho ô chọn, mỗi mục có dạng "1 - Nguyễn Văn A"
    public List<String> layDocGia() throws SQLException {
        return layMuc("SELECT ma_doc_gia, ho_ten FROM doc_gia"
                + " WHERE trang_thai = 'HOAT_DONG' ORDER BY ma_doc_gia");
    }

    public List<String> laySach() throws SQLException {
        return layMuc("SELECT ma_sach, CONCAT(ten_sach, ' (còn ', so_luong, ')')"
                + " FROM sach ORDER BY ma_sach");
    }

    private List<String> layMuc(String sql) throws SQLException {
        List<String> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) ds.add(rs.getInt(1) + " - " + rs.getString(2));
        }
        return ds;
    }
}
