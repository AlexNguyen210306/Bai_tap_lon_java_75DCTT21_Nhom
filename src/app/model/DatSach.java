package app.model;

import java.time.LocalDate;

public class DatSach {
    private int maDat;
    private int maDG;
    private String docGia;
    private String sdt;
    private int maSach;
    private String tenSach;
    private LocalDate ngayDat;
    private LocalDate ngayHen;
    private int soLuong;
    private String trangThai;
    private String lyDoTuChoi;
    private int khaDung;
    private boolean quaHanHen;

    public DatSach() {}

    public int getMaDat() { return maDat; }
    public void setMaDat(int maDat) { this.maDat = maDat; }
    public int getMaDG() { return maDG; }
    public void setMaDG(int maDG) { this.maDG = maDG; }
    public String getDocGia() { return docGia; }
    public void setDocGia(String docGia) { this.docGia = docGia; }
    public String getSdt() { return sdt; }
    public void setSdt(String sdt) { this.sdt = sdt; }
    public int getMaSach() { return maSach; }
    public void setMaSach(int maSach) { this.maSach = maSach; }
    public String getTenSach() { return tenSach; }
    public void setTenSach(String tenSach) { this.tenSach = tenSach; }
    public LocalDate getNgayDat() { return ngayDat; }
    public void setNgayDat(LocalDate ngayDat) { this.ngayDat = ngayDat; }
    public LocalDate getNgayHen() { return ngayHen; }
    public void setNgayHen(LocalDate ngayHen) { this.ngayHen = ngayHen; }
    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public String getLyDoTuChoi() { return lyDoTuChoi; }
    public void setLyDoTuChoi(String lyDoTuChoi) { this.lyDoTuChoi = lyDoTuChoi; }
    public int getKhaDung() { return khaDung; }
    public void setKhaDung(int khaDung) { this.khaDung = khaDung; }
    public boolean isQuaHanHen() { return quaHanHen; }
    public void setQuaHanHen(boolean quaHanHen) { this.quaHanHen = quaHanHen; }
}
