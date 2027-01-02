package danh_muc_sach;

import chung.DBConnect;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NhaXuatBanDAO {
    public List<NhaXuatBan> layTatCa() throws SQLException {
        return timKiem("");
    }

    public List<NhaXuatBan> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT ma_nha_xuat_ban, ten_nha_xuat_ban, dia_chi, so_dien_thoai FROM nha_xuat_ban "
                + "WHERE ? = '' OR CAST(ma_nha_xuat_ban AS CHAR) = ? "
                + "OR LOCATE(?, ten_nha_xuat_ban) > 0 "
                + "OR LOCATE(?, dia_chi) > 0 "
                + "OR LOCATE(?, so_dien_thoai) > 0 "
                + "ORDER BY ma_nha_xuat_ban";
        List<NhaXuatBan> ketQua = new ArrayList<>();
        try (Connection cn = DBConnect.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            for (int i = 1; i <= 5; i++) {
                ps.setString(i, tuKhoa.strip());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ketQua.add(new NhaXuatBan(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4)));
                }
            }
        }
        return ketQua;
    }

    private void ganThongTin(PreparedStatement ps, NhaXuatBan nhaXuatBan) throws SQLException {
        ps.setString(1, nhaXuatBan.getTenNhaXuatBan());
        ps.setString(2, nhaXuatBan.getDiaChi());
        ps.setString(3, nhaXuatBan.getSoDienThoai());
    }

    public boolean them(NhaXuatBan nhaXuatBan) throws SQLException {
        String sql = "INSERT INTO nha_xuat_ban (ten_nha_xuat_ban, dia_chi, so_dien_thoai) VALUES (?, ?, ?)";
        try (Connection cn = DBConnect.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ganThongTin(ps, nhaXuatBan);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean sua(NhaXuatBan nhaXuatBan) throws SQLException {
        String sql = "UPDATE nha_xuat_ban SET ten_nha_xuat_ban = ?, dia_chi = ?, so_dien_thoai = ? WHERE ma_nha_xuat_ban = ?";
        try (Connection cn = DBConnect.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ganThongTin(ps, nhaXuatBan);
            ps.setInt(4, nhaXuatBan.getMaNhaXuatBan());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean xoa(int maNhaXuatBan) throws SQLException {
        String sql = "DELETE FROM nha_xuat_ban WHERE ma_nha_xuat_ban = ?";
        try (Connection cn = DBConnect.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, maNhaXuatBan);
            return ps.executeUpdate() == 1;
        }
    }
}
