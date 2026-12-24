package app.model;

import java.time.LocalDate;

public class PhieuMuon {
    private int maPM;
    private int maDG;
    private String docGia;
    private int maSach;
    private String tenSach;
    private int soLuong;
    private int daTra;
    private int conLai;
    private LocalDate ngayMuon;
    private LocalDate hanTra;
    private String trangThai;
    private int soNgayTre;

    public PhieuMuon() {}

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
    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }
    public int getDaTra() { return daTra; }
    public void setDaTra(int daTra) { this.daTra = daTra; }
    public int getConLai() { return conLai; }
    public void setConLai(int conLai) { this.conLai = conLai; }
    public LocalDate getNgayMuon() { return ngayMuon; }
    public void setNgayMuon(LocalDate ngayMuon) { this.ngayMuon = ngayMuon; }
    public LocalDate getHanTra() { return hanTra; }
    public void setHanTra(LocalDate hanTra) { this.hanTra = hanTra; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public int getSoNgayTre() { return soNgayTre; }
    public void setSoNgayTre(int soNgayTre) { this.soNgayTre = soNgayTre; }

    @Override
    public String toString() {
        return "PM #" + maPM + " · " + docGia + " · " + tenSach + " (còn " + conLai + "/" + soLuong + ")";
    }
}
