package app.dao;

import app.db.DBConnect;
import app.model.DocGia;
import app.model.TaiKhoan;
import app.util.PasswordUtil;
import app.util.Session;
import app.util.Validation;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Xac thuc, dang ky doc gia va quan ly tai khoan.
 */
public class TaiKhoanDAO {

    /** Tra ve null khi dang nhap thanh cong (thong tin da luu vao Session), nguoc lai tra thong bao loi. */
    public String dangNhap(String tenDangNhap, String matKhau) {
        String user = tenDangNhap == null ? "" : tenDangNhap.trim();
        if (user.isEmpty() || matKhau == null || matKhau.isEmpty()) {
            return "Nhập tên đăng nhập và mật khẩu.";
        }
        String sql = "SELECT tk.ma_tk, tk.ten_dang_nhap, tk.salt, tk.mat_khau, tk.vai_tro, "
                + "tk.trang_thai, IFNULL(tk.ly_do_khoa, '') AS ly_do_khoa, tk.ma_dg, "
                + "dg.ho_ten, dg.ngay_sinh, IFNULL(dg.gioi_tinh,'') AS gioi_tinh, "
                + "IFNULL(dg.dia_chi,'') AS dia_chi, IFNULL(dg.so_dien_thoai,'') AS sdt, "
                + "IFNULL(dg.email,'') AS email, dg.trang_thai AS tt_dg "
                + "FROM taikhoan tk LEFT JOIN docgia dg ON dg.ma_dg = tk.ma_dg "
                + "WHERE tk.ten_dang_nhap = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, user);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return "Sai tên đăng nhập hoặc mật khẩu.";
                if (!rs.getBoolean("trang_thai")) {
                    String lyDo = rs.getString("ly_do_khoa");
                    return "Tài khoản đang bị khóa" + (lyDo.isEmpty() ? "." : ": " + lyDo);
                }
                if (!PasswordUtil.kiemTra(rs.getString("salt"), rs.getString("mat_khau"), matKhau)) {
                    return "Sai tên đăng nhập hoặc mật khẩu.";
                }
                int maTK = rs.getInt("ma_tk");
                String vaiTro = rs.getString("vai_tro");
                int maDGVal = rs.getInt("ma_dg");
                Integer maDG = rs.wasNull() ? null : maDGVal;
                String hoTen = rs.getString("ten_dang_nhap");
                DocGia hoSo = null;
                if ("Độc giả".equals(vaiTro)) {
                    if (maDG == null) return "Tài khoản độc giả chưa liên kết hồ sơ độc giả. Liên hệ thủ thư.";
                    String ttDG = rs.getString("tt_dg");
                    if (ttDG != null && !"Đang hoạt động".equals(ttDG)) {
                        return "Hồ sơ độc giả đang ở trạng thái \"" + ttDG + "\". Liên hệ thủ thư.";
                    }
                    Date ns = rs.getDate("ngay_sinh");
                    hoSo = new DocGia(maDG, rs.getString("ho_ten"), ns == null ? null : ns.toLocalDate(),
                            rs.getString("gioi_tinh"), rs.getString("dia_chi"),
                            rs.getString("sdt"), rs.getString("email"),
                            ttDG == null ? "Đang hoạt động" : ttDG);
                    hoTen = hoSo.getHoTen();
                }
                Session.dangNhap(maTK, rs.getString("ten_dang_nhap"), hoTen, vaiTro, maDG, hoSo);
                NhatKyDAO.ghi("Đăng nhập", "TaiKhoan", maTK, user + " đăng nhập (" + vaiTro + ")");
                return null;
            }
        } catch (SQLException e) {
            return "Không kết nối được CSDL (kiểm tra XAMPP MySQL): " + e.getMessage();
        }
    }

    /** Dang ky tai khoan doc gia moi trong 1 transaction (tao dong thoi docgia + taikhoan). */
    public String dangKy(String hoTen, String sdt, String email, String tenDN, String mk, String nhapLai) {
        if (!Validation.hoTen(hoTen)) return "Họ tên bắt buộc, tối đa 100 ký tự.";
        if (!Validation.soDienThoai(sdt)) return "Số điện thoại phải gồm 9 - 11 chữ số.";
        if (!Validation.email(email)) return "Email không đúng định dạng.";
        if (!Validation.tenDangNhap(tenDN)) return "Tên đăng nhập 3 - 50 ký tự, chỉ gồm chữ, số và _ . -";
        if (!Validation.matKhau(mk)) return "Mật khẩu phải có ít nhất 6 ký tự.";
        if (!mk.equals(nhapLai)) return "Mật khẩu nhập lại chưa khớp.";

        try (Connection c = DBConnect.getConnection()) {
            c.setAutoCommit(false);
            try {
                if (tonTai(c, "SELECT 1 FROM taikhoan WHERE ten_dang_nhap=?", tenDN.trim())) {
                    c.rollback(); return "Tên đăng nhập đã được sử dụng.";
                }
                if (tonTai(c, "SELECT 1 FROM docgia WHERE so_dien_thoai=?", sdt.trim())) {
                    c.rollback(); return "Số điện thoại đã được sử dụng.";
                }
                if (tonTai(c, "SELECT 1 FROM docgia WHERE email=?", email.trim())) {
                    c.rollback(); return "Email đã được sử dụng.";
                }
                int maDG;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO docgia (ho_ten, so_dien_thoai, email, trang_thai) VALUES (?, ?, ?, 'Đang hoạt động')",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, hoTen.trim());
                    ps.setString(2, sdt.trim());
                    ps.setString(3, email.trim());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        maDG = keys.getInt(1);
                    }
                }
                String salt = PasswordUtil.taoSalt();
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO taikhoan (ten_dang_nhap, salt, mat_khau, vai_tro, trang_thai, ma_dg) VALUES (?, ?, ?, 'Độc giả', 1, ?)")) {
                    ps.setString(1, tenDN.trim());
                    ps.setString(2, salt);
                    ps.setString(3, PasswordUtil.bam(salt, mk));
                    ps.setInt(4, maDG);
                    ps.executeUpdate();
                }
                NhatKyDAO.ghi(c, "Đăng ký", "TaiKhoan", maDG, "Tạo tài khoản độc giả " + tenDN.trim());
                c.commit();
                return null;
            } catch (SQLException ex) {
                c.rollback();
                if (ex.getErrorCode() == 1062) return "Tên đăng nhập, số điện thoại hoặc email đã tồn tại.";
                return "Không tạo được tài khoản: " + ex.getMessage();
            }
        } catch (SQLException e) {
            return "Lỗi CSDL: " + e.getMessage();
        }
    }

    public List<TaiKhoan> danhSach(String tuKhoa) throws SQLException {
        String k = tuKhoa == null ? "" : tuKhoa.trim();
        String sql = "SELECT ma_tk, ten_dang_nhap, vai_tro, trang_thai, IFNULL(ly_do_khoa, '') AS ly_do_khoa, ma_dg "
                + "FROM taikhoan "
                + (k.isEmpty() ? "" : "WHERE ten_dang_nhap LIKE ? OR vai_tro LIKE ? ")
                + "ORDER BY vai_tro, ten_dang_nhap";
        List<TaiKhoan> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (!k.isEmpty()) {
                ps.setString(1, "%" + k + "%");
                ps.setString(2, "%" + k + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int maDGVal = rs.getInt("ma_dg");
                    Integer maDG = rs.wasNull() ? null : maDGVal;
                    ds.add(new TaiKhoan(rs.getInt("ma_tk"), rs.getString("ten_dang_nhap"),
                            rs.getString("vai_tro"), rs.getBoolean("trang_thai"),
                            rs.getString("ly_do_khoa"), maDG));
                }
            }
        }
        return ds;
    }

    public String them(String tenDN, String mk, String vaiTro, Integer maDG, boolean hoatDong, String lyDo) {
        if (!Validation.tenDangNhap(tenDN)) return "Tên đăng nhập 3 - 50 ký tự, chỉ gồm chữ, số và _ . -";
        if (!Validation.matKhau(mk)) return "Mật khẩu phải có ít nhất 6 ký tự.";
        if ("Độc giả".equals(vaiTro) && maDG == null) return "Hãy chọn hồ sơ độc giả có sẵn để cấp tài khoản.";
        if (!hoatDong && (lyDo == null || lyDo.isBlank())) return "Tạo tài khoản bị khóa phải ghi lý do.";
        Integer dg = "Độc giả".equals(vaiTro) ? maDG : null;
        String salt = PasswordUtil.taoSalt();
        String sql = "INSERT INTO taikhoan (ten_dang_nhap, salt, mat_khau, vai_tro, trang_thai, ly_do_khoa, ma_dg) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tenDN.trim());
            ps.setString(2, salt);
            ps.setString(3, PasswordUtil.bam(salt, mk));
            ps.setString(4, vaiTro);
            ps.setBoolean(5, hoatDong);
            if (hoatDong || lyDo == null || lyDo.isBlank()) ps.setNull(6, Types.VARCHAR);
            else ps.setString(6, lyDo.trim());
            if (dg == null) ps.setNull(7, Types.INTEGER); else ps.setInt(7, dg);
            ps.executeUpdate();
            NhatKyDAO.ghi("Tạo tài khoản", "TaiKhoan", null, "Tạo tài khoản " + tenDN.trim() + " (" + vaiTro + ")");
            return null;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) return "Tên đăng nhập đã tồn tại hoặc hồ sơ độc giả đã có tài khoản.";
            return e.getMessage();
        }
    }

    public String sua(int maTK, String vaiTro, Integer maDG, boolean hoatDong, String lyDo) {
        if ("Độc giả".equals(vaiTro) && maDG == null) return "Tài khoản độc giả phải gắn với hồ sơ độc giả.";
        if (maTK == Session.getMaTK() && (!hoatDong || !vaiTro.equals(Session.getVaiTro()))) {
            return "Không thể tự khóa hoặc tự đổi vai trò của tài khoản đang đăng nhập.";
        }
        if (!hoatDong && (lyDo == null || lyDo.isBlank())) return "Khóa tài khoản phải ghi lý do.";
        Integer dg = "Độc giả".equals(vaiTro) ? maDG : null;
        String sql = "UPDATE taikhoan SET vai_tro=?, ma_dg=?, trang_thai=?, ly_do_khoa=? WHERE ma_tk=?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, vaiTro);
            if (dg == null) ps.setNull(2, Types.INTEGER); else ps.setInt(2, dg);
            ps.setBoolean(3, hoatDong);
            if (hoatDong || lyDo == null || lyDo.isBlank()) ps.setNull(4, Types.VARCHAR);
            else ps.setString(4, lyDo.trim());
            ps.setInt(5, maTK);
            if (ps.executeUpdate() == 0) return "Không tìm thấy tài khoản.";
            NhatKyDAO.ghi("Sửa tài khoản", "TaiKhoan", maTK, "Cập nhật tài khoản #" + maTK);
            return null;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) return "Hồ sơ độc giả này đã gắn tài khoản khác.";
            return e.getMessage();
        }
    }

    public String datLaiMatKhau(int maTK, String matKhauMoi) {
        if (!Validation.matKhau(matKhauMoi)) return "Mật khẩu phải có ít nhất 6 ký tự.";
        String salt = PasswordUtil.taoSalt();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE taikhoan SET salt=?, mat_khau=? WHERE ma_tk=?")) {
            ps.setString(1, salt);
            ps.setString(2, PasswordUtil.bam(salt, matKhauMoi));
            ps.setInt(3, maTK);
            if (ps.executeUpdate() == 0) return "Không tìm thấy tài khoản.";
            NhatKyDAO.ghi("Đặt lại mật khẩu", "TaiKhoan", maTK, "Đặt lại mật khẩu tài khoản #" + maTK);
            return null;
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public String khoa(int maTK, String lyDo) {
        if (maTK == Session.getMaTK()) return "Không thể khóa tài khoản đang đăng nhập.";
        if (lyDo == null || lyDo.isBlank()) return "Khóa tài khoản phải ghi lý do.";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE taikhoan SET trang_thai=0, ly_do_khoa=? WHERE ma_tk=?")) {
            ps.setString(1, lyDo.trim());
            ps.setInt(2, maTK);
            if (ps.executeUpdate() == 0) return "Không tìm thấy tài khoản.";
            NhatKyDAO.ghi("Khóa tài khoản", "TaiKhoan", maTK, "Khóa tài khoản #" + maTK + ": " + lyDo.trim());
            return null;
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public String moKhoa(int maTK) {
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE taikhoan SET trang_thai=1, ly_do_khoa=NULL WHERE ma_tk=?")) {
            ps.setInt(1, maTK);
            if (ps.executeUpdate() == 0) return "Không tìm thấy tài khoản.";
            NhatKyDAO.ghi("Mở khóa tài khoản", "TaiKhoan", maTK, "Mở khóa tài khoản #" + maTK);
            return null;
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public String xoa(int maTK) {
        if (maTK == Session.getMaTK()) return "Không thể xóa tài khoản đang đăng nhập.";
        String check = "SELECT (SELECT COUNT(*) FROM phieumuon WHERE ma_tk=?) "
                + "+ (SELECT COUNT(*) FROM phieutra WHERE ma_tk=?) "
                + "+ (SELECT COUNT(*) FROM datsach WHERE ma_tk=?) "
                + "+ (SELECT COUNT(*) FROM vipham WHERE ma_tk_xu_ly=?) "
                + "+ (SELECT COUNT(*) FROM dexuat WHERE ma_tk=?) "
                + "+ (SELECT COUNT(*) FROM nhatky WHERE ma_tk=?)";
        try (Connection c = DBConnect.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(check)) {
                for (int i = 1; i <= 6; i++) ps.setInt(i, maTK);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return "Tài khoản đã có nhật ký hoặc giao dịch, hãy khóa thay vì xóa.";
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM taikhoan WHERE ma_tk=?")) {
                ps.setInt(1, maTK);
                if (ps.executeUpdate() == 0) return "Không tìm thấy tài khoản.";
            }
            NhatKyDAO.ghi("Xóa tài khoản", "TaiKhoan", maTK, "Xóa tài khoản #" + maTK);
            return null;
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    private boolean tonTai(Connection c, String sql, String val) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, val);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
