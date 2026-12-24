package app.model;

public class TheLoai {
    private int maTL;
    private String tenTL;
    private String moTa;

    public TheLoai() {}

    public TheLoai(int maTL, String tenTL, String moTa) {
        this.maTL = maTL;
        this.tenTL = tenTL;
        this.moTa = moTa;
    }

    public int getMaTL() { return maTL; }
    public void setMaTL(int maTL) { this.maTL = maTL; }
    public String getTenTL() { return tenTL; }
    public void setTenTL(String tenTL) { this.tenTL = tenTL; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    @Override
    public String toString() { return tenTL == null ? "" : tenTL; }
}
