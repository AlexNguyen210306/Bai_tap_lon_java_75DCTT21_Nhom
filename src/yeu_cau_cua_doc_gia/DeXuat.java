package yeu_cau_cua_doc_gia;

public class DeXuat {
    private int maDeXuat;
    private int maDocGia;
    private String tenSach;
    private String lyDo;
    private String trangThai;

    public DeXuat(int maDeXuat, int maDocGia, String tenSach, String lyDo, String trangThai) {
        this.maDeXuat = maDeXuat;
        this.maDocGia = maDocGia;
        this.tenSach = tenSach;
        this.lyDo = lyDo;
        this.trangThai = trangThai;
    }

    public int getMaDeXuat() {
        return maDeXuat;
    }

    public void setMaDeXuat(int maDeXuat) {
        this.maDeXuat = maDeXuat;
    }

    public int getMaDocGia() {
        return maDocGia;
    }

    public void setMaDocGia(int maDocGia) {
        this.maDocGia = maDocGia;
    }

    public String getTenSach() {
        return tenSach;
    }

    public void setTenSach(String tenSach) {
        this.tenSach = tenSach;
    }

    public String getLyDo() {
        return lyDo;
    }

    public void setLyDo(String lyDo) {
        this.lyDo = lyDo;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
}

