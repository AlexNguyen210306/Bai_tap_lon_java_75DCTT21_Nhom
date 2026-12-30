package nguoi_dung;

public class Model_NoiQuy {
    private int maNoiQuy;
    private String tenNoiQuy;
    private String noiDung;
    private Integer giaTri;

    public Model_NoiQuy(int maNoiQuy, String tenNoiQuy, String noiDung, Integer giaTri) {
        this.maNoiQuy = maNoiQuy;
        this.tenNoiQuy = tenNoiQuy;
        this.noiDung = noiDung;
        this.giaTri = giaTri;
    }

    public int getMaNoiQuy() { return maNoiQuy; }
    public String getTenNoiQuy() { return tenNoiQuy; }
    public String getNoiDung() { return noiDung; }
    public Integer getGiaTri() { return giaTri; }
}
