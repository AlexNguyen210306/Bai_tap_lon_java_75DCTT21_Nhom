package app.dao;

import app.db.DBConnect;
import app.model.NhaXuatBan;
import app.model.TacGia;
import app.model.TheLoai;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CRUD cho 3 danh muc nen: The loai, Tac gia, Nha xuat ban.
 */
public class DanhMucDAO {

    // ----------------------- THE LOAI -----------------------

    public List<TheLoai> layTheLoai(String tuKhoa) throws SQLException {
        String k = tuKhoa == null ? "" : tuKhoa.trim();
        String sql = "SELECT ma_tl, ten_tl, IFNULL(mo_ta, '') AS mo_ta FROM theloai "
                + (k.isEmpty() ? "" : "WHERE ten_tl LIKE ? OR mo_ta LIKE ? ")
                + "ORDER BY ten_tl";
        List<TheLoai> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (!k.isEmpty()) {
                ps.setString(1, "%" + k + "%");
                ps.setString(2, "%" + k + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new TheLoai(rs.getInt("ma_tl"), rs.getString("ten_tl"), rs.getString("mo_ta")));
                }
            }
        }
        return ds;
    }

    public int luuTheLoai(Integer ma, String ten, String moTa) throws SQLException {
        String m = (moTa == null || moTa.isBlank()) ? null : moTa.trim();
        if (ma != null) {
            try (Connection c = DBConnect.getConnection();
                 PreparedStatement ps = c.prepareStatement("UPDATE theloai SET ten_tl=?, mo_ta=? WHERE ma_tl=?")) {
                ps.setString(1, ten.trim());
                if (m == null) ps.setNull(2, Types.VARCHAR); else ps.setString(2, m);
                ps.setInt(3, ma);
                ps.executeUpdate();
            }
            NhatKyDAO.ghi("Sửa thể loại", "TheLoai", ma, "Cập nhật thể loại \"" + ten.trim() + "\"");
            return ma;
        }
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO theloai (ten_tl, mo_ta) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ten.trim());
            if (m == null) ps.setNull(2, Types.VARCHAR); else ps.setString(2, m);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                int id = keys.next() ? keys.getInt(1) : 0;
                NhatKyDAO.ghi("Thêm thể loại", "TheLoai", id, "Thêm thể loại \"" + ten.trim() + "\"");
                return id;
            }
        }
    }

    public void xoaTheLoai(int ma) throws SQLException {
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM theloai WHERE ma_tl=?")) {
            ps.setInt(1, ma);
            ps.executeUpdate();
        }
        NhatKyDAO.ghi("Xóa thể loại", "TheLoai", ma, "Xóa thể loại #" + ma);
    }

    // ----------------------- TAC GIA -----------------------

    public List<TacGia> layTacGia(String tuKhoa) throws SQLException {
        String k = tuKhoa == null ? "" : tuKhoa.trim();
        String sql = "SELECT ma_tg, ten_tg, IFNULL(quoc_tich, '') AS quoc_tich, IFNULL(tieu_su, '') AS tieu_su FROM tacgia "
                + (k.isEmpty() ? "" : "WHERE ten_tg LIKE ? OR quoc_tich LIKE ? OR tieu_su LIKE ? ")
                + "ORDER BY ten_tg";
        List<TacGia> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (!k.isEmpty()) {
                ps.setString(1, "%" + k + "%");
                ps.setString(2, "%" + k + "%");
                ps.setString(3, "%" + k + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new TacGia(rs.getInt("ma_tg"), rs.getString("ten_tg"),
                            rs.getString("quoc_tich"), rs.getString("tieu_su")));
                }
            }
        }
        return ds;
    }

    public int luuTacGia(Integer ma, String ten, String quocTich, String tieuSu) throws SQLException {
        String qt = (quocTich == null || quocTich.isBlank()) ? null : quocTich.trim();
        String ts = (tieuSu == null || tieuSu.isBlank()) ? null : tieuSu.trim();
        if (ma != null) {
            try (Connection c = DBConnect.getConnection();
                 PreparedStatement ps = c.prepareStatement("UPDATE tacgia SET ten_tg=?, quoc_tich=?, tieu_su=? WHERE ma_tg=?")) {
                ps.setString(1, ten.trim());
                if (qt == null) ps.setNull(2, Types.VARCHAR); else ps.setString(2, qt);
                if (ts == null) ps.setNull(3, Types.VARCHAR); else ps.setString(3, ts);
                ps.setInt(4, ma);
                ps.executeUpdate();
            }
            NhatKyDAO.ghi("Sửa tác giả", "TacGia", ma, "Cập nhật tác giả \"" + ten.trim() + "\"");
            return ma;
        }
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO tacgia (ten_tg, quoc_tich, tieu_su) VALUES (?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ten.trim());
            if (qt == null) ps.setNull(2, Types.VARCHAR); else ps.setString(2, qt);
            if (ts == null) ps.setNull(3, Types.VARCHAR); else ps.setString(3, ts);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                int id = keys.next() ? keys.getInt(1) : 0;
                NhatKyDAO.ghi("Thêm tác giả", "TacGia", id, "Thêm tác giả \"" + ten.trim() + "\"");
                return id;
            }
        }
    }

    public void xoaTacGia(int ma) throws SQLException {
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM tacgia WHERE ma_tg=?")) {
            ps.setInt(1, ma);
            ps.executeUpdate();
        }
        NhatKyDAO.ghi("Xóa tác giả", "TacGia", ma, "Xóa tác giả #" + ma);
    }

    // ----------------------- NHA XUAT BAN -----------------------

    public List<NhaXuatBan> layNXB(String tuKhoa) throws SQLException {
        String k = tuKhoa == null ? "" : tuKhoa.trim();
        String sql = "SELECT ma_nxb, ten_nxb, IFNULL(dia_chi, '') AS dia_chi, "
                + "IFNULL(so_dien_thoai, '') AS sdt, IFNULL(email, '') AS email FROM nhaxuatban "
                + (k.isEmpty() ? "" : "WHERE ten_nxb LIKE ? OR dia_chi LIKE ? OR email LIKE ? ")
                + "ORDER BY ten_nxb";
        List<NhaXuatBan> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (!k.isEmpty()) {
                ps.setString(1, "%" + k + "%");
                ps.setString(2, "%" + k + "%");
                ps.setString(3, "%" + k + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new NhaXuatBan(rs.getInt("ma_nxb"), rs.getString("ten_nxb"),
                            rs.getString("dia_chi"), rs.getString("sdt"), rs.getString("email")));
                }
            }
        }
        return ds;
    }

    public int luuNXB(Integer ma, String ten, String diaChi, String sdt, String email) throws SQLException {
        String dc = (diaChi == null || diaChi.isBlank()) ? null : diaChi.trim();
        String s = (sdt == null || sdt.isBlank()) ? null : sdt.trim();
        String em = (email == null || email.isBlank()) ? null : email.trim();
        if (ma != null) {
            try (Connection c = DBConnect.getConnection();
                 PreparedStatement ps = c.prepareStatement(
                         "UPDATE nhaxuatban SET ten_nxb=?, dia_chi=?, so_dien_thoai=?, email=? WHERE ma_nxb=?")) {
                ps.setString(1, ten.trim());
                if (dc == null) ps.setNull(2, Types.VARCHAR); else ps.setString(2, dc);
                if (s == null) ps.setNull(3, Types.VARCHAR); else ps.setString(3, s);
                if (em == null) ps.setNull(4, Types.VARCHAR); else ps.setString(4, em);
                ps.setInt(5, ma);
                ps.executeUpdate();
            }
            NhatKyDAO.ghi("Sửa nhà xuất bản", "NhaXuatBan", ma, "Cập nhật NXB \"" + ten.trim() + "\"");
            return ma;
        }
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO nhaxuatban (ten_nxb, dia_chi, so_dien_thoai, email) VALUES (?, ?, ?, ?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ten.trim());
            if (dc == null) ps.setNull(2, Types.VARCHAR); else ps.setString(2, dc);
            if (s == null) ps.setNull(3, Types.VARCHAR); else ps.setString(3, s);
            if (em == null) ps.setNull(4, Types.VARCHAR); else ps.setString(4, em);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                int id = keys.next() ? keys.getInt(1) : 0;
                NhatKyDAO.ghi("Thêm nhà xuất bản", "NhaXuatBan", id, "Thêm NXB \"" + ten.trim() + "\"");
                return id;
            }
        }
    }

    public void xoaNXB(int ma) throws SQLException {
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM nhaxuatban WHERE ma_nxb=?")) {
            ps.setInt(1, ma);
            ps.executeUpdate();
        }
        NhatKyDAO.ghi("Xóa nhà xuất bản", "NhaXuatBan", ma, "Xóa NXB #" + ma);
    }
}
