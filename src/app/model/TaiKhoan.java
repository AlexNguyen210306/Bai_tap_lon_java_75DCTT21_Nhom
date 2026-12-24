package app.model;

public class TaiKhoan {
    private int maTK;
    private String tenDangNhap;
    private String salt;
    private String matKhau;
    private String vaiTro;
    private boolean trangThai;
    private String lyDoKhoa;
    private Integer maDG;

    public TaiKhoan() {}

    public TaiKhoan(int maTK, String tenDangNhap, String vaiTro, boolean trangThai, String lyDoKhoa, Integer maDG) {
        this.maTK = maTK;
        this.tenDangNhap = tenDangNhap;
        this.vaiTro = vaiTro;
        this.trangThai = trangThai;
        this.lyDoKhoa = lyDoKhoa;
        this.maDG = maDG;
    }

    public int getMaTK() { return maTK; }
    public void setMaTK(int maTK) { this.maTK = maTK; }
    public String getTenDangNhap() { return tenDangNhap; }
    public void setTenDangNhap(String tenDangNhap) { this.tenDangNhap = tenDangNhap; }
    public String getSalt() { return salt; }
    public void setSalt(String salt) { this.salt = salt; }
    public String getMatKhau() { return matKhau; }
    public void setMatKhau(String matKhau) { this.matKhau = matKhau; }
    public String getVaiTro() { return vaiTro; }
    public void setVaiTro(String vaiTro) { this.vaiTro = vaiTro; }
    public boolean isTrangThai() { return trangThai; }
    public void setTrangThai(boolean trangThai) { this.trangThai = trangThai; }
    public String getTrangThaiText() { return trangThai ? "Đang hoạt động" : "Bị khóa"; }
    public String getLyDoKhoa() { return lyDoKhoa; }
    public void setLyDoKhoa(String lyDoKhoa) { this.lyDoKhoa = lyDoKhoa; }
    public Integer getMaDG() { return maDG; }
    public void setMaDG(Integer maDG) { this.maDG = maDG; }
}
