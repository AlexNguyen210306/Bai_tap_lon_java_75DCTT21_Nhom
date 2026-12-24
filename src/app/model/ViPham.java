package app.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ViPham {
    private int maVP;
    private int maDG;
    private String docGia;
    private Integer maSach;
    private String tenSach;
    private String loiViPham;
    private BigDecimal soTienPhat = BigDecimal.ZERO;
    private String hinhThucXuLy;
    private String trangThai;
    private Integer maPM;
    private Integer maPT;
    private String ghiChu;
    private LocalDateTime ngayXuLy;

    public ViPham() {}

    public int getMaVP() { return maVP; }
    public void setMaVP(int maVP) { this.maVP = maVP; }
    public int getMaDG() { return maDG; }
    public void setMaDG(int maDG) { this.maDG = maDG; }
    public String getDocGia() { return docGia; }
    public void setDocGia(String docGia) { this.docGia = docGia; }
    public Integer getMaSach() { return maSach; }
    public void setMaSach(Integer maSach) { this.maSach = maSach; }
    public String getTenSach() { return tenSach; }
    public void setTenSach(String tenSach) { this.tenSach = tenSach; }
    public String getLoiViPham() { return loiViPham; }
    public void setLoiViPham(String loiViPham) { this.loiViPham = loiViPham; }
    public BigDecimal getSoTienPhat() { return soTienPhat; }
    public void setSoTienPhat(BigDecimal soTienPhat) { this.soTienPhat = soTienPhat; }
    public String getHinhThucXuLy() { return hinhThucXuLy; }
    public void setHinhThucXuLy(String hinhThucXuLy) { this.hinhThucXuLy = hinhThucXuLy; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public Integer getMaPM() { return maPM; }
    public void setMaPM(Integer maPM) { this.maPM = maPM; }
    public Integer getMaPT() { return maPT; }
    public void setMaPT(Integer maPT) { this.maPT = maPT; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
    public LocalDateTime getNgayXuLy() { return ngayXuLy; }
    public void setNgayXuLy(LocalDateTime ngayXuLy) { this.ngayXuLy = ngayXuLy; }
}
