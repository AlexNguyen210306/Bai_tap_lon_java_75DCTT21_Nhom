package muon_tra;

public class Model_ViPham {
    private int maViPham;
    private int maPhieuMuon;
    private int maNoiQuy;
    private String ghiChu;
    private long tienPhat;
    private boolean daNop;

    // Lấy từ bảng khác, chỉ để hiện lên bảng
    private String tenDocGia;
    private String tenNoiQuy;

    public Model_ViPham(int maViPham, int maPhieuMuon, int maNoiQuy,
                        String ghiChu, long tienPhat, boolean daNop) {
        this.maViPham = maViPham;
        this.maPhieuMuon = maPhieuMuon;
        this.maNoiQuy = maNoiQuy;
        this.ghiChu = ghiChu;
        this.tienPhat = tienPhat;
        this.daNop = daNop;
    }

    public int getMaViPham() { return maViPham; }
    public int getMaPhieuMuon() { return maPhieuMuon; }
    public int getMaNoiQuy() { return maNoiQuy; }
    public String getGhiChu() { return ghiChu; }
    public long getTienPhat() { return tienPhat; }
    public boolean isDaNop() { return daNop; }
    public String getTenDocGia() { return tenDocGia; }
    public String getTenNoiQuy() { return tenNoiQuy; }

    public void setTenDocGia(String tenDocGia) { this.tenDocGia = tenDocGia; }
    public void setTenNoiQuy(String tenNoiQuy) { this.tenNoiQuy = tenNoiQuy; }
}
