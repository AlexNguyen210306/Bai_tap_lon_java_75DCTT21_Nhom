package app.model;

public class Sach {
    private int maSach;
    private String tenSach;
    private int maTL;
    private String tenTL;
    private int maTG;
    private String tenTG;
    private int maNXB;
    private String tenNXB;
    private Integer namXuatBan;
    private int tong;
    private int dangMuon;
    private int giuCho;
    private int khaDung;
    private String trangThai;

    public Sach() {}

    public Sach(int maSach, String tenSach, int maTL, String tenTL, int maTG, String tenTG,
                int maNXB, String tenNXB, Integer namXuatBan, int tong, int dangMuon,
                int giuCho, int khaDung, String trangThai) {
        this.maSach = maSach;
        this.tenSach = tenSach;
        this.maTL = maTL;
        this.tenTL = tenTL;
        this.maTG = maTG;
        this.tenTG = tenTG;
        this.maNXB = maNXB;
        this.tenNXB = tenNXB;
        this.namXuatBan = namXuatBan;
        this.tong = tong;
        this.dangMuon = dangMuon;
        this.giuCho = giuCho;
        this.khaDung = khaDung;
        this.trangThai = trangThai;
    }

    public int getMaSach() { return maSach; }
    public void setMaSach(int maSach) { this.maSach = maSach; }
    public String getTenSach() { return tenSach; }
    public void setTenSach(String tenSach) { this.tenSach = tenSach; }
    public int getMaTL() { return maTL; }
    public void setMaTL(int maTL) { this.maTL = maTL; }
    public String getTenTL() { return tenTL; }
    public void setTenTL(String tenTL) { this.tenTL = tenTL; }
    public int getMaTG() { return maTG; }
    public void setMaTG(int maTG) { this.maTG = maTG; }
    public String getTenTG() { return tenTG; }
    public void setTenTG(String tenTG) { this.tenTG = tenTG; }
    public int getMaNXB() { return maNXB; }
    public void setMaNXB(int maNXB) { this.maNXB = maNXB; }
    public String getTenNXB() { return tenNXB; }
    public void setTenNXB(String tenNXB) { this.tenNXB = tenNXB; }
    public Integer getNamXuatBan() { return namXuatBan; }
    public void setNamXuatBan(Integer namXuatBan) { this.namXuatBan = namXuatBan; }
    public int getTong() { return tong; }
    public void setTong(int tong) { this.tong = tong; }
    public int getDangMuon() { return dangMuon; }
    public void setDangMuon(int dangMuon) { this.dangMuon = dangMuon; }
    public int getGiuCho() { return giuCho; }
    public void setGiuCho(int giuCho) { this.giuCho = giuCho; }
    public int getKhaDung() { return khaDung; }
    public void setKhaDung(int khaDung) { this.khaDung = khaDung; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public boolean coTheMuon() {
        return khaDung > 0 && "Đang phục vụ".equals(trangThai);
    }

    public String getTinhTrangHienThi() {
        if (!"Đang phục vụ".equals(trangThai)) return trangThai;
        return khaDung > 0 ? "Còn " + khaDung + " bản" : "Hết sách";
    }

    @Override
    public String toString() { return tenSach == null ? "" : tenSach + " (còn " + khaDung + " bản)"; }
}
