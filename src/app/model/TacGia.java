package app.model;

public class TacGia {
    private int maTG;
    private String tenTG;
    private String quocTich;
    private String tieuSu;

    public TacGia() {}

    public TacGia(int maTG, String tenTG, String quocTich, String tieuSu) {
        this.maTG = maTG;
        this.tenTG = tenTG;
        this.quocTich = quocTich;
        this.tieuSu = tieuSu;
    }

    public int getMaTG() { return maTG; }
    public void setMaTG(int maTG) { this.maTG = maTG; }
    public String getTenTG() { return tenTG; }
    public void setTenTG(String tenTG) { this.tenTG = tenTG; }
    public String getQuocTich() { return quocTich; }
    public void setQuocTich(String quocTich) { this.quocTich = quocTich; }
    public String getTieuSu() { return tieuSu; }
    public void setTieuSu(String tieuSu) { this.tieuSu = tieuSu; }

    @Override
    public String toString() { return tenTG == null ? "" : tenTG; }
}
