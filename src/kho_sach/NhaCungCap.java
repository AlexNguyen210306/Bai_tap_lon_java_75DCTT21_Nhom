package kho_sach;

// Một đối tượng NhaCungCap ứng với một dòng trong bảng nha_cung_cap
public class NhaCungCap {

    private int maNhaCungCap;
    private String tenNhaCungCap;
    private String diaChi;
    private String soDienThoai;

    public NhaCungCap(int maNhaCungCap, String tenNhaCungCap, String diaChi, String soDienThoai) {
        this.maNhaCungCap = maNhaCungCap;
        this.tenNhaCungCap = tenNhaCungCap;
        this.diaChi = diaChi;
        this.soDienThoai = soDienThoai;
    }

    public int getMaNhaCungCap() { return maNhaCungCap; }
    public String getTenNhaCungCap() { return tenNhaCungCap; }
    public String getDiaChi() { return diaChi; }
    public String getSoDienThoai() { return soDienThoai; }
}
