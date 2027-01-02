package danh_muc_sach;

public class TacGia {
    private int maTacGia;
    private String tenTacGia;
    private String quocTich;

    public TacGia() {
    }

    public TacGia(int maTacGia, String tenTacGia, String quocTich) {
        this.maTacGia = maTacGia;
        this.tenTacGia = tenTacGia;
        this.quocTich = quocTich;
    }

    public int getMaTacGia() {
        return maTacGia;
    }

    public void setMaTacGia(int maTacGia) {
        this.maTacGia = maTacGia;
    }

    public String getTenTacGia() {
        return tenTacGia;
    }

    public void setTenTacGia(String tenTacGia) {
        this.tenTacGia = tenTacGia;
    }

    public String getQuocTich() {
        return quocTich;
    }

    public void setQuocTich(String quocTich) {
        this.quocTich = quocTich;
    }
}
