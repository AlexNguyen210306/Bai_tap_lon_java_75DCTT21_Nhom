package nguoi_dung;

public class Model_TaiKhoan {
    private int maTaiKhoan;
    private String tenDangNhap;
    private String matKhau;
    private String quyen;
    private Integer maDocGia;
    private String trangThai;

    public Model_TaiKhoan(int maTaiKhoan, String tenDangNhap, String matKhau,
                          String quyen, Integer maDocGia, String trangThai) {
        this.maTaiKhoan = maTaiKhoan;
        this.tenDangNhap = tenDangNhap;
        this.matKhau = matKhau;
        this.quyen = quyen;
        this.maDocGia = maDocGia;
        this.trangThai = trangThai;
    }

    public int getMaTaiKhoan() { return maTaiKhoan; }
    public String getTenDangNhap() { return tenDangNhap; }
    public String getMatKhau() { return matKhau; }
    public String getQuyen() { return quyen; }
    public Integer getMaDocGia() { return maDocGia; }
    public String getTrangThai() { return trangThai; }
}
