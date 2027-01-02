package danh_muc_sach;

import chung.DBConnect;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TheLoaiDAO {
    public List<TheLoai> layTatCa() throws SQLException {
        return timKiem("");
    }

    public List<TheLoai> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT ma_the_loai, ten_the_loai, mo_ta FROM the_loai "
                + "WHERE ? = '' OR CAST(ma_the_loai AS CHAR) = ? "
                + "OR LOCATE(?, ten_the_loai) > 0 "
                + "OR LOCATE(?, mo_ta) > 0 "
                + "ORDER BY ma_the_loai";
        List<TheLoai> ketQua = new ArrayList<>();
        try (Connection cn = DBConnect.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, tuKhoa.strip());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ketQua.add(new TheLoai(rs.getInt(1), rs.getString(2), rs.getString(3)));
                }
            }
        }
        return ketQua;
    }

    private void ganThongTin(PreparedStatement ps, TheLoai theLoai) throws SQLException {
        ps.setString(1, theLoai.getTenTheLoai());
        ps.setString(2, theLoai.getMoTa());
    }

    public boolean them(TheLoai theLoai) throws SQLException {
        String sql = "INSERT INTO the_loai (ten_the_loai, mo_ta) VALUES (?, ?)";
        try (Connection cn = DBConnect.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ganThongTin(ps, theLoai);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean sua(TheLoai theLoai) throws SQLException {
        String sql = "UPDATE the_loai SET ten_the_loai = ?, mo_ta = ? WHERE ma_the_loai = ?";
        try (Connection cn = DBConnect.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ganThongTin(ps, theLoai);
            ps.setInt(3, theLoai.getMaTheLoai());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean xoa(int maTheLoai) throws SQLException {
        String sql = "DELETE FROM the_loai WHERE ma_the_loai = ?";
        try (Connection cn = DBConnect.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, maTheLoai);
            return ps.executeUpdate() == 1;
        }
    }
}
