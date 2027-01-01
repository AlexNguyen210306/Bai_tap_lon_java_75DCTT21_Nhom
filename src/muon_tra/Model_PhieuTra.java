package muon_tra;

import java.time.LocalDate;
import java.util.List;

public class Model_PhieuTra {
    private int maPhieuTra;
    private int maPhieuMuon;
    private LocalDate ngayTra;
    private List<Model_ChiTietSach> dsSach;

    // Lấy từ bảng khác, chỉ để hiện lên bảng
    private String tenDocGia;
    private LocalDate hanTra;
    private String tenCacSach;

    public Model_PhieuTra(int maPhieuTra, int maPhieuMuon, LocalDate ngayTra,
                          List<Model_ChiTietSach> dsSach) {
        this.maPhieuTra = maPhieuTra;
        this.maPhieuMuon = maPhieuMuon;
        this.ngayTra = ngayTra;
        this.dsSach = dsSach;
    }

    public int getMaPhieuTra() { return maPhieuTra; }
    public int getMaPhieuMuon() { return maPhieuMuon; }
    public LocalDate getNgayTra() { return ngayTra; }
    public List<Model_ChiTietSach> getDsSach() { return dsSach; }
    public String getTenDocGia() { return tenDocGia; }
    public LocalDate getHanTra() { return hanTra; }
    public String getTenCacSach() { return tenCacSach; }

    public void setTenDocGia(String tenDocGia) { this.tenDocGia = tenDocGia; }
    public void setHanTra(LocalDate hanTra) { this.hanTra = hanTra; }
    public void setTenCacSach(String tenCacSach) { this.tenCacSach = tenCacSach; }
}
