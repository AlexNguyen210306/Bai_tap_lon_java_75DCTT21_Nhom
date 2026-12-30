package chung;

import java.awt.Component;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class TienIch {

    // Hiện hộp thông báo
    public static void thongBao(Component cha, String noiDung) {
        JOptionPane.showMessageDialog(cha, noiDung);
    }

    // Hỏi Yes/No, bấm Yes thì trả về true
    public static boolean hoi(Component cha, String cauHoi) {
        return JOptionPane.showConfirmDialog(cha, cauHoi, "Xác nhận",
            JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    // Báo lỗi database bằng tiếng Việt
    public static void baoLoi(Component cha, SQLException e) {
        thongBao(cha, dichLoi(e));
    }

    // Đổi mã lỗi của MySQL thành câu dễ hiểu
    static String dichLoi(SQLException e) {
        String trangThai = e.getSQLState();
        if (trangThai != null && trangThai.startsWith("08")) {
            return "Chưa kết nối được MySQL. Hãy bật MySQL trong XAMPP.";//08 là lỗi kết nối,đây đang xét lỗi xóa
        }
        switch (e.getErrorCode()) {
            case 1049: return "Chưa có database quanlythuvien_moi.";
            case 1062: return "Dữ liệu này đã có rồi, không được trùng.";
            case 1451: return "Không xóa được vì đang được dùng ở nơi khác.";
            default:   return "Lỗi database: " + e.getMessage();
        }
    }
}