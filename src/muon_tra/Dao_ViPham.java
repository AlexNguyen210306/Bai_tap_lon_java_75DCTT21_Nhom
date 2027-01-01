package muon_tra;

import chung.DBConnect;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

// Câu lệnh SQL của bảng vi_pham
public class Dao_ViPham {

    // Mã nội quy có sẵn trong database
    public static final int TRA_MUON = 3;
    public static final int LAM_HONG = 4;
    public static final int LAM_MAT = 5;

    // Tìm theo mã vi phạm, mã phiếu mượn, tên độc giả hoặc tên nội quy
    public List<Model_ViPham> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT vp.*, dg.ho_ten, nq.ten_noi_quy FROM vi_pham vp"
                   + " JOIN phieu_muon pm ON vp.ma_phieu_muon = pm.ma_phieu_muon"
                   + " JOIN doc_gia dg ON pm.ma_doc_gia = dg.ma_doc_gia"
                   + " JOIN noi_quy nq ON vp.ma_noi_quy = nq.ma_noi_quy"
                   + " WHERE vp.ma_vi_pham LIKE ? OR vp.ma_phieu_muon LIKE ?"
                   + " OR dg.ho_ten LIKE ? OR nq.ten_noi_quy LIKE ?"
                   + " ORDER BY vp.ma_vi_pham DESC";
        List<Model_ViPham> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String k = "%" + tuKhoa + "%";
            for (int i = 1; i <= 4; i++) ps.setString(i, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Model_ViPham vp = new Model_ViPham(
                            rs.getInt("ma_vi_pham"),
                            rs.getInt("ma_phieu_muon"),
                            rs.getInt("ma_noi_quy"),
                            rs.getString("ghi_chu"),
                            rs.getLong("tien_phat"),
                            rs.getBoolean("da_nop"));
                    vp.setTenDocGia(rs.getString("ho_ten"));
                    vp.setTenNoiQuy(rs.getString("ten_noi_quy"));
                    ds.add(vp);
                }
            }
        }
        return ds;
    }

    public boolean them(Model_ViPham vp) throws SQLException {
        String sql = "INSERT INTO vi_pham (ma_phieu_muon, ma_noi_quy, ghi_chu, tien_phat, da_nop)"
                   + " VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ganThamSo(ps, vp);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sua(Model_ViPham vp) throws SQLException {
        String sql = "UPDATE vi_pham SET ma_phieu_muon = ?, ma_noi_quy = ?, ghi_chu = ?,"
                   + " tien_phat = ?, da_nop = ? WHERE ma_vi_pham = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ganThamSo(ps, vp);
            ps.setInt(6, vp.getMaViPham());
            return ps.executeUpdate() > 0;
        }
    }

    // Điền 5 dấu ? đầu tiên, dùng chung cho them và sua
    private void ganThamSo(PreparedStatement ps, Model_ViPham vp) throws SQLException {
        ps.setInt(1, vp.getMaPhieuMuon());
        ps.setInt(2, vp.getMaNoiQuy());
        ps.setString(3, vp.getGhiChu());
        ps.setLong(4, vp.getTienPhat());
        ps.setBoolean(5, vp.isDaNop());
    }

    public boolean xoa(int maViPham) throws SQLException {
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM vi_pham WHERE ma_vi_pham = ?")) {
            ps.setInt(1, maViPham);
            return ps.executeUpdate() > 0;
        }
    }

    // Tiền phạt trả muộn = số ngày muộn x giá trị của nội quy mã 3. Không muộn thì bằng 0
    public long tinhTienTraMuon(LocalDate hanTra, LocalDate ngayTra) throws SQLException {
        long soNgay = ChronoUnit.DAYS.between(hanTra, ngayTra);
        if (soNgay <= 0) return 0;
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT gia_tri FROM noi_quy WHERE ma_noi_quy = " + TRA_MUON);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? soNgay * rs.getInt(1) : 0;
        }
    }

    // Như trên nhưng tự lấy ngày từ database: phiếu đã trả hết thì tính đến
    // ngày trả cuối cùng, còn sách chưa trả thì tính đến hôm nay
    public long tinhTienTraMuon(int maPhieuMuon) throws SQLException {
        String sql = "SELECT pm.han_tra, pm.trang_thai, MAX(pt.ngay_tra) AS ngay_cuoi"
                   + " FROM phieu_muon pm LEFT JOIN phieu_tra pt ON pm.ma_phieu_muon = pt.ma_phieu_muon"
                   + " WHERE pm.ma_phieu_muon = ? GROUP BY pm.ma_phieu_muon";
        LocalDate hanTra;
        LocalDate ngayTra = LocalDate.now();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maPhieuMuon);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return 0;
                hanTra = rs.getDate("han_tra").toLocalDate();
                if ("DA_TRA".equals(rs.getString("trang_thai")) && rs.getDate("ngay_cuoi") != null) {
                    ngayTra = rs.getDate("ngay_cuoi").toLocalDate();
                }
            }
        }
        return tinhTienTraMuon(hanTra, ngayTra);
    }

    // Hai hàm dưới lấy danh sách cho ô chọn
    public List<String> layPhieuMuon() throws SQLException {
        return layMuc("SELECT pm.ma_phieu_muon, dg.ho_ten FROM phieu_muon pm"
                + " JOIN doc_gia dg ON pm.ma_doc_gia = dg.ma_doc_gia ORDER BY pm.ma_phieu_muon DESC");
    }

    public List<String> layNoiQuy() throws SQLException {
        return layMuc("SELECT ma_noi_quy, ten_noi_quy FROM noi_quy ORDER BY ma_noi_quy");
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
