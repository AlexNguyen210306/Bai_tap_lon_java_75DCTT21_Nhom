package chung;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnect {

    private static final String URL =
        "jdbc:mysql://localhost:3306/quanlythuvien_moi";
    private static final String USER = "root";
    private static final String PASS = ""; // XAMPP mặc định để trống

    // Cả nhóm gọi hàm này để mở kết nối, dùng xong phải đóng
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // Chỉ để chạy thử: bấm Shift + F6
    public static void main(String[] args) {
        try (Connection con = getConnection()) {
            System.out.println("Kết nối thành công!");
        } catch (SQLException e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }
}
