package app.model;

import java.time.LocalDateTime;

public class NhatKy {
    private int maNK;
    private LocalDateTime thoiGian;
    private String tenDangNhap;
    private String vaiTro;
    private String hanhDong;
    private String bangTacDong;
    private Integer maDoiTuong;
    private String chiTiet;

    public NhatKy() {}

    public int getMaNK() { return maNK; }
    public void setMaNK(int maNK) { this.maNK = maNK; }
    public LocalDateTime getThoiGian() { return thoiGian; }
    public void setThoiGian(LocalDateTime thoiGian) { this.thoiGian = thoiGian; }
    public String getTenDangNhap() { return tenDangNhap; }
    public void setTenDangNhap(String tenDangNhap) { this.tenDangNhap = tenDangNhap; }
    public String getVaiTro() { return vaiTro; }
    public void setVaiTro(String vaiTro) { this.vaiTro = vaiTro; }
    public String getHanhDong() { return hanhDong; }
    public void setHanhDong(String hanhDong) { this.hanhDong = hanhDong; }
    public String getBangTacDong() { return bangTacDong; }
    public void setBangTacDong(String bangTacDong) { this.bangTacDong = bangTacDong; }
    public Integer getMaDoiTuong() { return maDoiTuong; }
    public void setMaDoiTuong(Integer maDoiTuong) { this.maDoiTuong = maDoiTuong; }
    public String getChiTiet() { return chiTiet; }
    public void setChiTiet(String chiTiet) { this.chiTiet = chiTiet; }
}
