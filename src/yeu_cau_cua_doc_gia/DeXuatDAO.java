package yeu_cau_cua_doc_gia;

import chung.DBConnect;
import java.sql.*;
import java.util.ArrayList;

public class DeXuatDAO {

    public void them(DeXuat item) throws SQLException {
        String sql = "INSERT INTO de_xuat (ma_doc_gia, ten_sach, ly_do, trang_thai) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, item.getMaDocGia());
            ps.setString(2, item.getTenSach());
            ps.setString(3, item.getLyDo());
            ps.setString(4, item.getTrangThai());
            ps.executeUpdate();
        }
    }

    public void sua(DeXuat item) throws SQLException {
        String sql = "UPDATE de_xuat SET ma_doc_gia = ?, ten_sach = ?, ly_do = ?, trang_thai = ? WHERE ma_de_xuat = ?";
        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, item.getMaDocGia());
            ps.setString(2, item.getTenSach());
            ps.setString(3, item.getLyDo());
            ps.setString(4, item.getTrangThai());
            ps.setInt(5, item.getMaDeXuat());
            ps.executeUpdate();
        }
    }

    public void xoa(int ma) throws SQLException {
        String sql = "DELETE FROM de_xuat WHERE ma_de_xuat = ?";
        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, ma);
            ps.executeUpdate();
        }
    }

    public ArrayList<DeXuat> danhSach(int maDocGia) throws SQLException {
        ArrayList<DeXuat> ds = new ArrayList<>();
        String sql = "SELECT * FROM de_xuat" + (maDocGia == 0 ? "" : " WHERE ma_doc_gia = ?");
        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (maDocGia != 0) ps.setInt(1, maDocGia);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new DeXuat(
                        rs.getInt("ma_de_xuat"),
                        rs.getInt("ma_doc_gia"),
                        rs.getString("ten_sach"),
                        rs.getString("ly_do"),
                        rs.getString("trang_thai")
                    ));
                }
            }
        }
        return ds;
    }
}

