package app.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DocGia {
    private int maDG;
    private String hoTen;
    private LocalDate ngaySinh;
    private String gioiTinh;
    private String diaChi;
    private String soDienThoai;
    private String email;
    private String trangThai;
    private String taiKhoan;
    private int dangMuon;
    private BigDecimal noPhat = BigDecimal.ZERO;

    public DocGia() {}

    public DocGia(int maDG, String hoTen, LocalDate ngaySinh, String gioiTinh,
                  String diaChi, String soDienThoai, String email, String trangThai) {
        this.maDG = maDG;
        this.hoTen = hoTen;
        this.ngaySinh = ngaySinh;
        this.gioiTinh = gioiTinh;
        this.diaChi = diaChi;
        this.soDienThoai = soDienThoai;
        this.email = email;
        this.trangThai = trangThai;
    }

    public int getMaDG() { return maDG; }
    public void setMaDG(int maDG) { this.maDG = maDG; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public LocalDate getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(LocalDate ngaySinh) { this.ngaySinh = ngaySinh; }
    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }
    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }
    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public String getTaiKhoan() { return taiKhoan; }
    public void setTaiKhoan(String taiKhoan) { this.taiKhoan = taiKhoan; }
    public int getDangMuon() { return dangMuon; }
    public void setDangMuon(int dangMuon) { this.dangMuon = dangMuon; }
    public BigDecimal getNoPhat() { return noPhat; }
    public void setNoPhat(BigDecimal noPhat) { this.noPhat = noPhat; }

    @Override
    public String toString() { return hoTen == null ? "" : hoTen; }
}
