package yeu_cau_cua_doc_gia;

import chung.DBConnect;
import java.sql.*;
import java.util.ArrayList;

public class GioSachDAO {

    public void them(GioSach gio) throws SQLException {
        String sql = "INSERT INTO gio_sach (ma_doc_gia, ma_sach, so_luong) VALUES (?, ?, ?)";

        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, gio.getMaDocGia());
            ps.setInt(2, gio.getMaSach());
            ps.setInt(3, gio.getSoLuong());
            ps.executeUpdate();
        }
    }

    public void sua(GioSach gio) throws SQLException {
        String sql = "UPDATE gio_sach SET so_luong = ? WHERE ma_doc_gia = ? AND ma_sach = ?";

        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, gio.getSoLuong());
            ps.setInt(2, gio.getMaDocGia());
            ps.setInt(3, gio.getMaSach());
            ps.executeUpdate();
        }
    }

    public void xoa(int maDocGia, int maSach) throws SQLException {
        String sql = "DELETE FROM gio_sach WHERE ma_doc_gia = ? AND ma_sach = ?";

        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, maDocGia);
            ps.setInt(2, maSach);
            ps.executeUpdate();
        }
    }

    public ArrayList<GioSach> danhSach(int maDocGia) throws SQLException {
        ArrayList<GioSach> ds = new ArrayList<>();
        String sql = "SELECT * FROM gio_sach" + (maDocGia == 0 ? "" : " WHERE ma_doc_gia = ?");

        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (maDocGia != 0) ps.setInt(1, maDocGia);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    GioSach gio = new GioSach(
                        rs.getInt("ma_doc_gia"),
                        rs.getInt("ma_sach"),
                        rs.getInt("so_luong")
                    );
                    ds.add(gio);
                }
            }
        }
        return ds;
    }
}