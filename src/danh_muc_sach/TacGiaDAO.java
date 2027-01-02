package danh_muc_sach;

import chung.DBConnect;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TacGiaDAO {
    public List<TacGia> layTatCa() throws SQLException {
        return timKiem("");
    }

    public List<TacGia> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT ma_tac_gia, ten_tac_gia, quoc_tich FROM tac_gia "
                + "WHERE ? = '' OR CAST(ma_tac_gia AS CHAR) = ? "
                + "OR LOCATE(?, ten_tac_gia) > 0 "
                + "OR LOCATE(?, quoc_tich) > 0 "
                + "ORDER BY ma_tac_gia";
        List<TacGia> ketQua = new ArrayList<>();
        try (Connection cn = DBConnect.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, tuKhoa.strip());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ketQua.add(new TacGia(rs.getInt(1), rs.getString(2), rs.getString(3)));
                }
            }
        }
        return ketQua;
    }

    private void ganThongTin(PreparedStatement ps, TacGia tacGia) throws SQLException {
        ps.setString(1, tacGia.getTenTacGia());
        ps.setString(2, tacGia.getQuocTich());
    }

    public boolean them(TacGia tacGia) throws SQLException {
        String sql = "INSERT INTO tac_gia (ten_tac_gia, quoc_tich) VALUES (?, ?)";
        try (Connection cn = DBConnect.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ganThongTin(ps, tacGia);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean sua(TacGia tacGia) throws SQLException {
        String sql = "UPDATE tac_gia SET ten_tac_gia = ?, quoc_tich = ? WHERE ma_tac_gia = ?";
        try (Connection cn = DBConnect.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ganThongTin(ps, tacGia);
            ps.setInt(3, tacGia.getMaTacGia());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean xoa(int maTacGia) throws SQLException {
        String sql = "DELETE FROM tac_gia WHERE ma_tac_gia = ?";
        try (Connection cn = DBConnect.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, maTacGia);
            return ps.executeUpdate() == 1;
        }
    }
}
