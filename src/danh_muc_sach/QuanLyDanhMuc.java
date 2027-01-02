package danh_muc_sach;

import chung.TienIch;
import javax.swing.JTextField;

final class QuanLyDanhMuc {
    private QuanLyDanhMuc() {
    }

    static boolean hopLe(JTextField oNhap, String tenTruong, int gioiHan, boolean batBuoc) {
        String giaTri = oNhap.getText().strip();
        if (batBuoc && giaTri.isEmpty()) {
            TienIch.thongBao(oNhap, "Vui lòng nhập " + tenTruong.toLowerCase() + ".");
        } else if (giaTri.codePointCount(0, giaTri.length()) > gioiHan) {
            TienIch.thongBao(oNhap, tenTruong + " tối đa " + gioiHan + " ký tự.");
        } else {
            return true;
        }
        oNhap.requestFocusInWindow();
        return false;
    }

    // Lưu SQL NULL khi người dùng bỏ trống trường tùy chọn.
    static String docTuyChon(JTextField oNhap) {
        String giaTri = oNhap.getText().strip();
        return giaTri.isEmpty() ? null : giaTri;
    }
}
