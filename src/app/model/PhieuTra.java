package app.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PhieuTra {
    private int maPT;
    private int maPM;
    private int maDG;
    private String docGia;
    private int maSach;
    private String tenSach;
    private LocalDate ngayMuon;
    private LocalDate hanTra;
    private LocalDate ngayTra;
    private int soLuongTra;
    private String tinhTrang;
    private BigDecimal tienPhat = BigDecimal.ZERO;
    private String trangThai;
    private int soLuongMuon;

    public PhieuTra() {}

    public int getMaPT() { return maPT; }
    public void setMaPT(int maPT) { this.maPT = maPT; }
    public int getMaPM() { return maPM; }
    public void setMaPM(int maPM) { this.maPM = maPM; }
    public int getMaDG() { return maDG; }
    public void setMaDG(int maDG) { this.maDG = maDG; }
    public String getDocGia() { return docGia; }
    public void setDocGia(String docGia) { this.docGia = docGia; }
    public int getMaSach() { return maSach; }
    public void setMaSach(int maSach) { this.maSach = maSach; }
    public String getTenSach() { return tenSach; }
    public void setTenSach(String tenSach) { this.tenSach = tenSach; }
    public LocalDate getNgayMuon() { return ngayMuon; }
    public void setNgayMuon(LocalDate ngayMuon) { this.ngayMuon = ngayMuon; }
    public LocalDate getHanTra() { return hanTra; }
    public void setHanTra(LocalDate hanTra) { this.hanTra = hanTra; }
    public LocalDate getNgayTra() { return ngayTra; }
    public void setNgayTra(LocalDate ngayTra) { this.ngayTra = ngayTra; }
    public int getSoLuongTra() { return soLuongTra; }
    public void setSoLuongTra(int soLuongTra) { this.soLuongTra = soLuongTra; }
    public String getTinhTrang() { return tinhTrang; }
    public void setTinhTrang(String tinhTrang) { this.tinhTrang = tinhTrang; }
    public BigDecimal getTienPhat() { return tienPhat; }
    public void setTienPhat(BigDecimal tienPhat) { this.tienPhat = tienPhat; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public int getSoLuongMuon() { return soLuongMuon; }
    public void setSoLuongMuon(int soLuongMuon) { this.soLuongMuon = soLuongMuon; }
}
