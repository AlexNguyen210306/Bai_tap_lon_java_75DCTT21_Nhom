package muon_tra;

// Một dòng sách nằm trong phiếu mượn hoặc phiếu trả
public class Model_ChiTietSach {
    private int maSach;
    private String tenSach;
    private int soLuong;
    private String tinhTrang; // chỉ phiếu trả dùng: BINH_THUONG, HONG, MAT

    public Model_ChiTietSach(int maSach, String tenSach, int soLuong, String tinhTrang) {
        this.maSach = maSach;
        this.tenSach = tenSach;
        this.soLuong = soLuong;
        this.tinhTrang = tinhTrang;
    }

    public int getMaSach() { return maSach; }
    public String getTenSach() { return tenSach; }
    public int getSoLuong() { return soLuong; }
    public String getTinhTrang() { return tinhTrang; }
}
