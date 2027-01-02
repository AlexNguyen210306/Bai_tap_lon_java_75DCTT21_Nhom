package yeu_cau_cua_doc_gia;

public class DatSach {
    private int maDatSach;
    private int maDocGia;
    private int maSach;
    private int soLuong;
    private String ngayDat;
    private String trangThai;

    public DatSach(int maDatSach, int maDocGia, int maSach, int soLuong, String ngayDat, String trangThai) {
        this.maDatSach = maDatSach;
        this.maDocGia = maDocGia;
        this.maSach = maSach;
        this.soLuong = soLuong;
        this.ngayDat = ngayDat;
        this.trangThai = trangThai;
    }

    public int getMaDatSach() {
        return maDatSach;
    }

    public void setMaDatSach(int maDatSach) {
        this.maDatSach = maDatSach;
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

    public String getNgayDat() {
        return ngayDat;
    }

    public void setNgayDat(String ngayDat) {
        this.ngayDat = ngayDat;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
}

