package app.demo;

import app.db.DBConnect;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Chuong trinh kiem thu doc lap: kiem tra ket noi MySQL XAMPP va so luong bang.
 */
public class TestKetNoi {
    public static void main(String[] args) {
        try (Connection conn = DBConnect.getConnection()) {
            DatabaseMetaData md = conn.getMetaData();
            System.out.println("Kết nối MySQL thành công!");
            System.out.println("CSDL: " + conn.getCatalog());
            System.out.println("Máy chủ: " + md.getDatabaseProductName() + " " + md.getDatabaseProductVersion());

            String[] tables = {"docgia", "taikhoan", "theloai", "tacgia", "nhaxuatban",
                    "khosach", "phieumuon", "phieutra", "vipham", "dexuat", "giosach", "datsach", "nhatky"};
            try (Statement st = conn.createStatement()) {
                for (String t : tables) {
                    try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + t)) {
                        if (rs.next()) System.out.printf("  %-14s : %d dòng%n", t, rs.getInt(1));
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Lỗi kết nối: " + e.getMessage());
            System.out.println("Hãy chắc chắn XAMPP MySQL đang chạy và đã import database/quanlythuvien.sql");
        }
    }
}
