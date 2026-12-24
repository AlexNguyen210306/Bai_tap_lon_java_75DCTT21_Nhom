package app.demo;

import app.dao.MuonTraDAO;
import app.dao.SachDAO;
import app.model.Sach;
import app.util.PasswordUtil;
import app.util.Validation;
import java.util.List;

/**
 * Chuong trinh kiem thu doc lap cac ham tien ich va truy van co ban.
 */
public class DemoNghiepVu {
    public static void main(String[] args) {
        // 1. Test tinh tien phat
        System.out.println("=== TEST TÍNH PHẠT ===");
        System.out.println("Trễ 3 ngày, Tốt: " + MuonTraDAO.tinhPhat(3, "Tốt") + "đ (mong đợi 15000)");
        System.out.println("Trễ 10 ngày, Tốt: " + MuonTraDAO.tinhPhat(10, "Tốt") + "đ (mong đợi 65000)");
        System.out.println("Trễ 0 ngày, Hư hỏng: " + MuonTraDAO.tinhPhat(0, "Hư hỏng") + "đ (mong đợi 50000)");
        System.out.println("Trễ 2 ngày, Mất sách: " + MuonTraDAO.tinhPhat(2, "Mất sách") + "đ (mong đợi 110000)");

        // 2. Test bam mat khau SHA-256 + salt
        System.out.println("\n=== TEST MẬT KHẨU ===");
        String salt = PasswordUtil.taoSalt();
        String hash = PasswordUtil.bam(salt, "123456");
        System.out.println("Đúng MK: " + PasswordUtil.kiemTra(salt, hash, "123456"));
        System.out.println("Sai MK:  " + PasswordUtil.kiemTra(salt, hash, "abcdef"));

        // 3. Test tim kiem khong dau
        System.out.println("\n=== TEST BỎ DẤU TIẾNG VIỆT ===");
        System.out.println("Nguyễn Văn An -> " + Validation.khongDau("Nguyễn Văn An"));

        // 4. Test truy van sach tu MySQL (neu XAMPP dang chay)
        System.out.println("\n=== TEST DANH SÁCH SÁCH ===");
        try {
            List<Sach> ds = new SachDAO().sachNoiBat(5);
            for (Sach s : ds) {
                System.out.println(" - " + s.getTenSach() + " | Khả dụng: " + s.getKhaDung());
            }
        } catch (Exception e) {
            System.out.println("Chưa kết nối được MySQL: " + e.getMessage());
        }
    }
}
