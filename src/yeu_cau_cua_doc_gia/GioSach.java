package yeu_cau_cua_doc_gia;

public class GioSach {
    private int maDocGia;
    private int maSach;
    private int soLuong;

    public GioSach(int maDocGia, int maSach, int soLuong) {
        this.maDocGia = maDocGia;
        this.maSach = maSach;
        this.soLuong = soLuong;
    }

    public int getMaDocGia() {
        return maDocGia;
    }

    public void setMaDocGia(int maDocGia) {
        this.maDocGia = maDocGia;
    }

    public int getMaSach() {
        return maSach;
    }

    public void setMaSach(int maSach) {
        this.maSach = maSach;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }
}