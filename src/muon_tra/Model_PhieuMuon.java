package muon_tra;

import java.time.LocalDate;
import java.util.List;

public class Model_PhieuMuon {
    private int maPhieuMuon;
    private int maDocGia;
    private LocalDate ngayMuon;
    private LocalDate hanTra;
    private String trangThai; // DANG_MUON hoặc DA_TRA
    private List<Model_ChiTietSach> dsSach;

    // Hai tên này lấy từ bảng khác, chỉ để hiện lên bảng
    private String tenDocGia;
    private String tenCacSach;

    public Model_PhieuMuon(int maPhieuMuon, int maDocGia, LocalDate ngayMuon,
                           LocalDate hanTra, String trangThai, List<Model_ChiTietSach> dsSach) {
        this.maPhieuMuon = maPhieuMuon;
        this.maDocGia = maDocGia;
        this.ngayMuon = ngayMuon;
        this.hanTra = hanTra;
        this.trangThai = trangThai;
        this.dsSach = dsSach;
    }

    public int getMaPhieuMuon() { return maPhieuMuon; }
    public int getMaDocGia() { return maDocGia; }
    public LocalDate getNgayMuon() { return ngayMuon; }
    public LocalDate getHanTra() { return hanTra; }
    public String getTrangThai() { return trangThai; }
    public List<Model_ChiTietSach> getDsSach() { return dsSach; }
    public String getTenDocGia() { return tenDocGia; }
    public String getTenCacSach() { return tenCacSach; }

    public void setTenDocGia(String tenDocGia) { this.tenDocGia = tenDocGia; }
    public void setTenCacSach(String tenCacSach) { this.tenCacSach = tenCacSach; }
}
