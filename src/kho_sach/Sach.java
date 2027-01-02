package kho_sach;

// Một đối tượng Sach ứng với một dòng trong bảng sach
public class Sach {

    private int maSach;
    private String tenSach;
    private int soLuong;
    private int maTheLoai;
    private int maTacGia;
    private int maNhaXuatBan;
    // Kệ và nhà cung cấp được phép để trống nên dùng Integer để chứa được null
    private Integer maKe;
    private Integer maNhaCungCap;

    // Các tên lấy từ bảng khác bằng JOIN, chỉ để hiện lên bảng
    private String tenTheLoai;
    private String tenTacGia;
    private String tenNhaXuatBan;
    private String tenKe;
    private String tenNhaCungCap;

    public Sach(int maSach, String tenSach, int soLuong, int maTheLoai, int maTacGia,
                int maNhaXuatBan, Integer maKe, Integer maNhaCungCap) {
        this.maSach = maSach;
        this.tenSach = tenSach;
        this.soLuong = soLuong;
        this.maTheLoai = maTheLoai;
        this.maTacGia = maTacGia;
        this.maNhaXuatBan = maNhaXuatBan;
        this.maKe = maKe;
        this.maNhaCungCap = maNhaCungCap;
    }

    public int getMaSach() { return maSach; }
    public String getTenSach() { return tenSach; }
    public int getSoLuong() { return soLuong; }
    public int getMaTheLoai() { return maTheLoai; }
    public int getMaTacGia() { return maTacGia; }
    public int getMaNhaXuatBan() { return maNhaXuatBan; }
    public Integer getMaKe() { return maKe; }
    public Integer getMaNhaCungCap() { return maNhaCungCap; }

    public String getTenTheLoai() { return tenTheLoai; }
    public String getTenTacGia() { return tenTacGia; }
    public String getTenNhaXuatBan() { return tenNhaXuatBan; }
    public String getTenKe() { return tenKe; }
    public String getTenNhaCungCap() { return tenNhaCungCap; }

    public void setTenTheLoai(String tenTheLoai) { this.tenTheLoai = tenTheLoai; }
    public void setTenTacGia(String tenTacGia) { this.tenTacGia = tenTacGia; }
    public void setTenNhaXuatBan(String tenNhaXuatBan) { this.tenNhaXuatBan = tenNhaXuatBan; }
    public void setTenKe(String tenKe) { this.tenKe = tenKe; }
    public void setTenNhaCungCap(String tenNhaCungCap) { this.tenNhaCungCap = tenNhaCungCap; }
}
