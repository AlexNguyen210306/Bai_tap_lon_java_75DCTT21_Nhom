package kho_sach;

import chung.DBConnect;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Chứa toàn bộ câu lệnh SQL của bảng sach
public class SachDAO {

    // Tìm theo mã, tên sách, thể loại hoặc tác giả. Từ khóa rỗng thì lấy tất cả
    // JOIN: lấy tên từ bảng khác. LEFT JOIN: sách chưa có kệ, nhà cung cấp vẫn hiện
    public List<Sach> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT s.*, tl.ten_the_loai, tg.ten_tac_gia, nxb.ten_nha_xuat_ban,"
                   + " k.ten_ke, ncc.ten_nha_cung_cap"
                   + " FROM sach s"
                   + " JOIN the_loai tl ON s.ma_the_loai = tl.ma_the_loai"
                   + " JOIN tac_gia tg ON s.ma_tac_gia = tg.ma_tac_gia"
                   + " JOIN nha_xuat_ban nxb ON s.ma_nha_xuat_ban = nxb.ma_nha_xuat_ban"
                   + " LEFT JOIN ke_sach k ON s.ma_ke = k.ma_ke"
                   + " LEFT JOIN nha_cung_cap ncc ON s.ma_nha_cung_cap = ncc.ma_nha_cung_cap"
                   + " WHERE s.ma_sach LIKE ? OR s.ten_sach LIKE ?"
                   + " OR tl.ten_the_loai LIKE ? OR tg.ten_tac_gia LIKE ?"
                   + " ORDER BY s.ma_sach";
        List<Sach> ds = new ArrayList<>();
        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String k = "%" + tuKhoa + "%";
            ps.setString(1, k);
            ps.setString(2, k);
            ps.setString(3, k);
            ps.setString(4, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ds.add(docDong(rs));
            }
        }
        return ds;
    }

    // Chuyển một dòng kết quả thành một đối tượng Sach
    private Sach docDong(ResultSet rs) throws SQLException {
        Sach s = new Sach(
                rs.getInt("ma_sach"),
                rs.getString("ten_sach"),
                rs.getInt("so_luong"),
                rs.getInt("ma_the_loai"),
                rs.getInt("ma_tac_gia"),
                rs.getInt("ma_nha_xuat_ban"),
                rs.getObject("ma_ke", Integer.class),
                rs.getObject("ma_nha_cung_cap", Integer.class));
        s.setTenTheLoai(rs.getString("ten_the_loai"));
        s.setTenTacGia(rs.getString("ten_tac_gia"));
        s.setTenNhaXuatBan(rs.getString("ten_nha_xuat_ban"));
        s.setTenKe(rs.getString("ten_ke"));
        s.setTenNhaCungCap(rs.getString("ten_nha_cung_cap"));
        return s;
    }

    // Không truyền ma_sach vì MySQL tự tăng
    public boolean them(Sach s) throws SQLException {
        String sql = "INSERT INTO sach (ten_sach, so_luong, ma_the_loai, ma_tac_gia,"
                   + " ma_nha_xuat_ban, ma_ke, ma_nha_cung_cap) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ganThamSo(ps, s);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sua(Sach s) throws SQLException {
        String sql = "UPDATE sach SET ten_sach = ?, so_luong = ?, ma_the_loai = ?, ma_tac_gia = ?,"
                   + " ma_nha_xuat_ban = ?, ma_ke = ?, ma_nha_cung_cap = ? WHERE ma_sach = ?";
        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ganThamSo(ps, s);
            ps.setInt(8, s.getMaSach());
            return ps.executeUpdate() > 0;
        }
    }

    // Điền 7 dấu ? đầu tiên, dùng chung cho them và sua
    private void ganThamSo(PreparedStatement ps, Sach s) throws SQLException {
        ps.setString(1, s.getTenSach());
        ps.setInt(2, s.getSoLuong());
        ps.setInt(3, s.getMaTheLoai());
        ps.setInt(4, s.getMaTacGia());
        ps.setInt(5, s.getMaNhaXuatBan());
        ps.setObject(6, s.getMaKe());          // setObject nhận được cả null
        ps.setObject(7, s.getMaNhaCungCap());
    }

    // Sách đang có trong phiếu mượn, giỏ sách... thì MySQL báo lỗi 1451, không xóa được
    public boolean xoa(int maSach) throws SQLException {
        String sql = "DELETE FROM sach WHERE ma_sach = ?";
        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, maSach);
            return ps.executeUpdate() > 0;
        }
    }

    // Trùng khi đã có sách cùng tên, cùng tác giả, cùng nhà xuất bản
    // Khi sửa thì bỏ qua chính cuốn đang sửa; khi thêm thì truyền 0 để không bỏ qua cuốn nào
    public boolean biTrung(Sach s, int maBoQua) throws SQLException {
        String sql = "SELECT ma_sach FROM sach WHERE ten_sach = ? AND ma_tac_gia = ?"
                   + " AND ma_nha_xuat_ban = ? AND ma_sach <> ?";
        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getTenSach());
            ps.setInt(2, s.getMaTacGia());
            ps.setInt(3, s.getMaNhaXuatBan());
            ps.setInt(4, maBoQua);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Năm hàm dưới lấy danh sách cho các ô chọn, mỗi mục có dạng "1 - Văn học"
    public List<String> layTheLoai() throws SQLException {
        return layMuc("SELECT ma_the_loai, ten_the_loai FROM the_loai ORDER BY ma_the_loai");
    }

    public List<String> layTacGia() throws SQLException {
        return layMuc("SELECT ma_tac_gia, ten_tac_gia FROM tac_gia ORDER BY ma_tac_gia");
    }

    public List<String> layNhaXuatBan() throws SQLException {
        return layMuc("SELECT ma_nha_xuat_ban, ten_nha_xuat_ban FROM nha_xuat_ban ORDER BY ma_nha_xuat_ban");
    }

    public List<String> layKeSach() throws SQLException {
        return layMuc("SELECT ma_ke, ten_ke FROM ke_sach ORDER BY ma_ke");
    }

    public List<String> layNhaCungCap() throws SQLException {
        return layMuc("SELECT ma_nha_cung_cap, ten_nha_cung_cap FROM nha_cung_cap ORDER BY ma_nha_cung_cap");
    }

    // Cột 1 là mã, cột 2 là tên
    private List<String> layMuc(String sql) throws SQLException {
        List<String> ds = new ArrayList<>();
        try (Connection con = DBConnect.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) ds.add(rs.getInt(1) + " - " + rs.getString(2));
        }
        return ds;
    }
}
