package kho_sach;

// Một đối tượng KeSach ứng với một dòng trong bảng ke_sach
public class KeSach {

    private int maKe;
    private String tenKe;
    private String viTri;
    private int sucChua;

    public KeSach(int maKe, String tenKe, String viTri, int sucChua) {
        this.maKe = maKe;
        this.tenKe = tenKe;
        this.viTri = viTri;
        this.sucChua = sucChua;
    }

    public int getMaKe() { return maKe; }
    public String getTenKe() { return tenKe; }
    public String getViTri() { return viTri; }
    public int getSucChua() { return sucChua; }
}
