package app.model;

public class GioSach {
    private int maGio;
    private int maDG;
    private String docGia;
    private int maSach;
    private String tenSach;
    private String tacGia;
    private int soLuong;
    private int khaDung;
    private String trangThai;
    private String lyDoTuChoi;

    public GioSach() {}

    public int getMaGio() { return maGio; }
    public void setMaGio(int maGio) { this.maGio = maGio; }
    public int getMaDG() { return maDG; }
    public void setMaDG(int maDG) { this.maDG = maDG; }
    public String getDocGia() { return docGia; }
    public void setDocGia(String docGia) { this.docGia = docGia; }
    public int getMaSach() { return maSach; }
    public void setMaSach(int maSach) { this.maSach = maSach; }
    public String getTenSach() { return tenSach; }
    public void setTenSach(String tenSach) { this.tenSach = tenSach; }
    public String getTacGia() { return tacGia; }
    public void setTacGia(String tacGia) { this.tacGia = tacGia; }
    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }
    public int getKhaDung() { return khaDung; }
    public void setKhaDung(int khaDung) { this.khaDung = khaDung; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public String getLyDoTuChoi() { return lyDoTuChoi; }
    public void setLyDoTuChoi(String lyDoTuChoi) { this.lyDoTuChoi = lyDoTuChoi; }
    public String getMaHienThi() { return "Giỏ #" + maGio; }
}
