package app.model;

import java.time.LocalDateTime;

public class DeXuat {
    private int maDX;
    private String tenSachDX;
    private String nguoiDeXuat;
    private String trangThai;
    private String lyDoTuChoi;
    private String tacGiaSach;
    private String lyDoDX;
    private Integer maDG;
    private String sachKetQua;
    private LocalDateTime ngayGui;

    public DeXuat() {}

    public int getMaDX() { return maDX; }
    public void setMaDX(int maDX) { this.maDX = maDX; }
    public String getTenSachDX() { return tenSachDX; }
    public void setTenSachDX(String tenSachDX) { this.tenSachDX = tenSachDX; }
    public String getNguoiDeXuat() { return nguoiDeXuat; }
    public void setNguoiDeXuat(String nguoiDeXuat) { this.nguoiDeXuat = nguoiDeXuat; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public String getLyDoTuChoi() { return lyDoTuChoi; }
    public void setLyDoTuChoi(String lyDoTuChoi) { this.lyDoTuChoi = lyDoTuChoi; }
    public String getTacGiaSach() { return tacGiaSach; }
    public void setTacGiaSach(String tacGiaSach) { this.tacGiaSach = tacGiaSach; }
    public String getLyDoDX() { return lyDoDX; }
    public void setLyDoDX(String lyDoDX) { this.lyDoDX = lyDoDX; }
    public Integer getMaDG() { return maDG; }
    public void setMaDG(Integer maDG) { this.maDG = maDG; }
    public String getSachKetQua() { return sachKetQua; }
    public void setSachKetQua(String sachKetQua) { this.sachKetQua = sachKetQua; }
    public LocalDateTime getNgayGui() { return ngayGui; }
    public void setNgayGui(LocalDateTime ngayGui) { this.ngayGui = ngayGui; }
}
