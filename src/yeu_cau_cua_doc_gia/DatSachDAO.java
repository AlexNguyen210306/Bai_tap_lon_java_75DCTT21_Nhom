package yeu_cau_cua_doc_gia;

import chung.DBConnect;
import java.sql.*;
import java.util.ArrayList;

public class DatSachDAO {

    public void them(DatSach item) throws SQLException {
        String sql = "INSERT INTO dat_sach (ma_doc_gia, ma_sach, so_luong, ngay_dat, trang_thai) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, item.getMaDocGia());
            ps.setInt(2, item.getMaSach());
            ps.setInt(3, item.getSoLuong());
            ps.setDate(4, java.sql.Date.valueOf(item.getNgayDat()));
            ps.setString(5, item.getTrangThai());
            ps.executeUpdate();
        }
    }

    public void sua(DatSach item) throws SQLException {
        String sql = "UPDATE dat_sach SET ma_doc_gia = ?, ma_sach = ?, so_luong = ?, ngay_dat = ?, trang_thai = ? WHERE ma_dat_sach = ?";
        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, item.getMaDocGia());
            ps.setInt(2, item.getMaSach());
            ps.setInt(3, item.getSoLuong());
            ps.setDate(4, java.sql.Date.valueOf(item.getNgayDat()));
            ps.setString(5, item.getTrangThai());
            ps.setInt(6, item.getMaDatSach());
            ps.executeUpdate();
        }
    }

    public void xoa(int ma) throws SQLException {
        String sql = "DELETE FROM dat_sach WHERE ma_dat_sach = ?";
        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, ma);
            ps.executeUpdate();
        }
    }

    public ArrayList<DatSach> danhSach(int maDocGia) throws SQLException {
        ArrayList<DatSach> ds = new ArrayList<>();
        String sql = "SELECT * FROM dat_sach" + (maDocGia == 0 ? "" : " WHERE ma_doc_gia = ?");
        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (maDocGia != 0) ps.setInt(1, maDocGia);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new DatSach(
                        rs.getInt("ma_dat_sach"),
                        rs.getInt("ma_doc_gia"),
                        rs.getInt("ma_sach"),
                        rs.getInt("so_luong"),
                        rs.getString("ngay_dat"),
                        rs.getString("trang_thai")
                    ));
                }
            }
        }
        return ds;
    }
}

