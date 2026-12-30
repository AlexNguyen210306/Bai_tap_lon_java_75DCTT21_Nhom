package nguoi_dung;

import java.time.LocalDate;

public class Model_Docgia {
    private int maDocGia;
    private String hoTen;
    private String soDienThoai;
    private LocalDate ngaySinh;
    private String gioiTinh;
    private String diaChi;
    private String email;
    private String trangThai;

    public Model_Docgia(int maDocGia, String hoTen, String soDienThoai,
                        LocalDate ngaySinh, String gioiTinh, String diaChi,
                        String email, String trangThai) {
        this.maDocGia = maDocGia;
        this.hoTen = hoTen;
        this.soDienThoai = soDienThoai;
        this.ngaySinh = ngaySinh;
        this.gioiTinh = gioiTinh;
        this.diaChi = diaChi;
        this.email = email;
        this.trangThai = trangThai;
    }

    public int getMaDocGia() { return maDocGia; }
    public String getHoTen() { return hoTen; }
    public String getSoDienThoai() { return soDienThoai; }
    public LocalDate getNgaySinh() { return ngaySinh; }
    public String getGioiTinh() { return gioiTinh; }
    public String getDiaChi() { return diaChi; }
    public String getEmail() { return email; }
    public String getTrangThai() { return trangThai; }
}
