package nguoi_dung;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class UI_TaiKhoanPanel extends javax.swing.JPanel {

    private static final String KHONG_GAN = "-- Không gắn độc giả --";

    private final Dao_TaiKhoan dao = new Dao_TaiKhoan();
    private final Dao_Docgia docGiaDAO = new Dao_Docgia();
    private DefaultTableModel model;

    public UI_TaiKhoanPanel() {
        initComponents();
        khoiTaoBang();
        napDocGia(null);
        napBang();
        cboQuyen.addActionListener(e -> capNhatTrangThaiDocGia());
        capNhatTrangThaiDocGia();
    }

    // ADMIN không gắn độc giả; DOC_GIA bắt buộc gắn độc giả
    private void capNhatTrangThaiDocGia() {
        boolean laDocGia = "DOC_GIA".equals(cboQuyen.getSelectedItem());
        cboDocGia.setEnabled(laDocGia);
        btnThemDocGia.setEnabled(laDocGia);
        if (!laDocGia) {
            cboDocGia.setSelectedIndex(0);
        }
    }

    private void khoiTaoBang() {
        model = new DefaultTableModel(new String[] {
            "Mã TK", "Tên đăng nhập", "Quyền", "Mã độc giả", "Trạng thái"
        }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblTaiKhoan.setModel(model);
        tblTaiKhoan.setRowHeight(22);
        tblTaiKhoan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) chonDong();
        });
    }

    // Nạp danh sách độc giả vào ComboBox và chọn sẵn maChon nếu có
    private void napDocGia(Integer maChon) {
        cboDocGia.removeAllItems();
        cboDocGia.addItem(KHONG_GAN);
        try {
            for (Model_Docgia dg : docGiaDAO.layTatCa()) {
                cboDocGia.addItem(dg.getMaDocGia() + " - " + dg.getHoTen());
            }
            if (maChon != null) {
                chonDocGiaTheoMa(maChon);
            }
        } catch (SQLException e) {
            loi("Không đọc được danh sách độc giả:\n" + e.getMessage());
        }
    }

    private void chonDocGiaTheoMa(int maDG) {
        String prefix = maDG + " - ";
        for (int i = 0; i < cboDocGia.getItemCount(); i++) {
            if (cboDocGia.getItemAt(i).startsWith(prefix)) {
                cboDocGia.setSelectedIndex(i);
                return;
            }
        }
    }

    // Đọc CSDL (qua DAO) rồi đổ vào JTable
    private void napBang() {
        try {
            List<Model_TaiKhoan> ds = dao.timKiem(txtTim.getText().trim());
            model.setRowCount(0);
            for (Model_TaiKhoan tk : ds) {
                model.addRow(new Object[] {
                    tk.getMaTaiKhoan(),
                    tk.getTenDangNhap(),
                    tk.getQuyen(),
                    tk.getMaDocGia() == null ? "" : tk.getMaDocGia(),
                    tk.getTrangThai()
                });
            }
            lblTong.setText("Tổng số: " + ds.size() + " tài khoản");
        } catch (SQLException e) {
            loi("Không đọc được dữ liệu:\n" + e.getMessage());
        }
    }

    private void chonDong() {
        int r = tblTaiKhoan.getSelectedRow();
        if (r < 0) return;
        txtMa.setText(model.getValueAt(r, 0).toString());
        txtTenDN.setText(model.getValueAt(r, 1).toString());
        txtMatKhau.setText("");
        cboQuyen.setSelectedItem(model.getValueAt(r, 2).toString());
        Object maDG = model.getValueAt(r, 3);
        if (maDG == null || maDG.toString().isEmpty()) {
            cboDocGia.setSelectedIndex(0);
        } else {
            chonDocGiaTheoMa(Integer.parseInt(maDG.toString()));
        }
        String tt = model.getValueAt(r, 4).toString();
        cboTrangThai.setSelectedItem(tt);
        btnKhoa.setText("KHOA".equals(tt) ? "Mở khóa" : "Khóa");
    }

    private Integer layMaDocGiaDangChon() {
        String muc = (String) cboDocGia.getSelectedItem();
        if (muc == null || muc.equals(KHONG_GAN)) return null;
        return Integer.parseInt(muc.split(" - ")[0]);
    }

    // Kiểm tra dữ liệu trên form; sai thì báo lỗi và trả về null
    private Model_TaiKhoan docForm(boolean canMa) {
        int ma = 0;
        if (canMa) {
            String maStr = txtMa.getText().trim();
            if (maStr.isEmpty()) {
                loi("Chọn tài khoản cần sửa trong bảng!");
                return null;
            }
            ma = Integer.parseInt(maStr);
        }
        String tenDN = txtTenDN.getText().trim();
        if (tenDN.isEmpty()) {
            loi("Chưa nhập tên đăng nhập!");
            txtTenDN.requestFocus();
            return null;
        }
        String matKhau = new String(txtMatKhau.getPassword());
        if (!canMa && matKhau.isEmpty()) {
            loi("Chưa nhập mật khẩu!");
            txtMatKhau.requestFocus();
            return null;
        }
        String quyen = (String) cboQuyen.getSelectedItem();
        Integer maDG = layMaDocGiaDangChon();
        // DOC_GIA bắt buộc gắn độc giả; ADMIN không được gắn độc giả
        if ("DOC_GIA".equals(quyen) && maDG == null) {
            loi("Tài khoản quyền DOC_GIA bắt buộc phải có thông tin độc giả!\n"
              + "Hãy chọn độc giả hoặc bấm '+ Thêm ĐG' để tạo mới.");
            cboDocGia.requestFocus();
            return null;
        }
        if ("ADMIN".equals(quyen) && maDG != null) {
            loi("Tài khoản quyền ADMIN không được gắn với độc giả!");
            cboDocGia.setSelectedIndex(0);
            return null;
        }
        String trangThai = (String) cboTrangThai.getSelectedItem();
        return new Model_TaiKhoan(ma, tenDN, matKhau, quyen, maDG, trangThai);
    }

    // Cửa sổ nhỏ thêm nhanh độc giả rồi chọn sẵn vào ComboBox
    private void moCuaSoThemDocGia() {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Thêm nhanh độc giả", true);

        JTextField txtHoTen = new JTextField();
        JTextField txtSdt = new JTextField();
        JTextField txtNgaySinh = new JTextField();
        JComboBox<String> cboGioiTinh = new JComboBox<>(new String[] { "Nam", "Nữ" });
        JTextField txtDiaChi = new JTextField();
        JTextField txtEmail = new JTextField();

        JPanel form = new JPanel(new GridLayout(6, 2, 8, 6));
        form.setBorder(BorderFactory.createEmptyBorder(10, 12, 6, 12));
        form.add(new JLabel("Họ tên (*):")); form.add(txtHoTen);
        form.add(new JLabel("Số điện thoại:")); form.add(txtSdt);
        form.add(new JLabel("Ngày sinh (dd/MM/yyyy):")); form.add(txtNgaySinh);
        form.add(new JLabel("Giới tính:")); form.add(cboGioiTinh);
        form.add(new JLabel("Địa chỉ:")); form.add(txtDiaChi);
        form.add(new JLabel("Email:")); form.add(txtEmail);

        JButton btnLuu = new JButton("Lưu độc giả");
        JButton btnHuy = new JButton("Hủy");
        btnLuu.addActionListener(e -> {
            String hoTen = txtHoTen.getText().trim();
            if (hoTen.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Chưa nhập họ tên!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String sdt = txtSdt.getText().trim();
            if (!sdt.isEmpty() && !sdt.matches("\\d{9,15}")) {
                JOptionPane.showMessageDialog(dlg, "Số điện thoại chỉ gồm 9-15 chữ số!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String email = txtEmail.getText().trim();
            if (!email.isEmpty() && !email.contains("@")) {
                JOptionPane.showMessageDialog(dlg, "Email không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            LocalDate ngaySinh = null;
            String nsStr = txtNgaySinh.getText().trim();
            if (!nsStr.isEmpty()) {
                try {
                    ngaySinh = LocalDate.parse(nsStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                } catch (DateTimeParseException ex) {
                    JOptionPane.showMessageDialog(dlg, "Ngày sinh dạng dd/MM/yyyy!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            String diaChi = txtDiaChi.getText().trim();
            Model_Docgia dg = new Model_Docgia(
                    0,
                    hoTen,
                    sdt.isEmpty() ? null : sdt,
                    ngaySinh,
                    (String) cboGioiTinh.getSelectedItem(),
                    diaChi.isEmpty() ? null : diaChi,
                    email.isEmpty() ? null : email,
                    "HOAT_DONG");
            try {
                int maMoi = docGiaDAO.themLayMa(dg);
                if (maMoi > 0) {
                    napDocGia(maMoi);
                    dlg.dispose();
                }
            } catch (SQLException ex) {
                String msg = ex.getErrorCode() == 1062
                        ? "Email đã được sử dụng!" : "Lỗi CSDL: " + ex.getMessage();
                JOptionPane.showMessageDialog(dlg, msg, "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnHuy.addActionListener(e -> dlg.dispose());

        JPanel nut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        nut.add(btnLuu);
        nut.add(btnHuy);

        dlg.setLayout(new BorderLayout());
        dlg.add(form, BorderLayout.CENTER);
        dlg.add(nut, BorderLayout.SOUTH);
        dlg.setSize(400, 290);
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private void lamMoi() {
        tblTaiKhoan.clearSelection();
        txtMa.setText("");
        txtTenDN.setText("");
        txtMatKhau.setText("");
        cboQuyen.setSelectedIndex(0);
        cboTrangThai.setSelectedIndex(0);
        btnKhoa.setText("Khóa");
        napDocGia(null);
        cboDocGia.setSelectedIndex(0);
        capNhatTrangThaiDocGia();
        txtTenDN.requestFocus();
    }

    private void thongBao(String s) {
        napBang();
        lamMoi();
        JOptionPane.showMessageDialog(this, s, "Thông báo",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void loi(String s) {
        JOptionPane.showMessageDialog(this, s, "Lỗi",
                JOptionPane.ERROR_MESSAGE);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTren = new javax.swing.JPanel();
        pnlForm = new javax.swing.JPanel();
        lblMa = new javax.swing.JLabel();
        txtMa = new javax.swing.JTextField();
        lblTenDN = new javax.swing.JLabel();
        txtTenDN = new javax.swing.JTextField();
        lblMatKhau = new javax.swing.JLabel();
        txtMatKhau = new javax.swing.JPasswordField();
        lblQuyen = new javax.swing.JLabel();
        cboQuyen = new javax.swing.JComboBox<>();
        lblDocGia = new javax.swing.JLabel();
        pnlDocGia = new javax.swing.JPanel();
        cboDocGia = new javax.swing.JComboBox<>();
        btnThemDocGia = new javax.swing.JButton();
        lblTrangThai = new javax.swing.JLabel();
        cboTrangThai = new javax.swing.JComboBox<>();
        pnlNut = new javax.swing.JPanel();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnKhoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTim = new javax.swing.JLabel();
        txtTim = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblTaiKhoan = new javax.swing.JTable();
        lblTong = new javax.swing.JLabel();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setLayout(new java.awt.BorderLayout(6, 6));

        pnlTren.setLayout(new java.awt.BorderLayout());

        pnlForm.setBorder(javax.swing.BorderFactory.createTitledBorder("Thông tin tài khoản"));
        pnlForm.setLayout(new java.awt.GridLayout(6, 2, 8, 6));

        lblMa.setText("Mã tài khoản (tự tăng):");
        pnlForm.add(lblMa);

        txtMa.setEditable(false);
        pnlForm.add(txtMa);

        lblTenDN.setText("Tên đăng nhập:");
        pnlForm.add(lblTenDN);
        pnlForm.add(txtTenDN);

        lblMatKhau.setText("Mật khẩu (để trống nếu giữ cũ khi sửa):");
        pnlForm.add(lblMatKhau);
        pnlForm.add(txtMatKhau);

        lblQuyen.setText("Quyền:");
        pnlForm.add(lblQuyen);

        cboQuyen.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "DOC_GIA", "ADMIN" }));
        pnlForm.add(cboQuyen);

        lblDocGia.setText("Độc giả:");
        pnlForm.add(lblDocGia);

        pnlDocGia.setLayout(new java.awt.BorderLayout(4, 0));
        pnlDocGia.add(cboDocGia, java.awt.BorderLayout.CENTER);

        btnThemDocGia.setText("+ Thêm ĐG");
        btnThemDocGia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemDocGiaActionPerformed(evt);
            }
        });
        pnlDocGia.add(btnThemDocGia, java.awt.BorderLayout.EAST);

        pnlForm.add(pnlDocGia);

        lblTrangThai.setText("Trạng thái:");
        pnlForm.add(lblTrangThai);

        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "HOAT_DONG", "KHOA" }));
        pnlForm.add(cboTrangThai);

        pnlTren.add(pnlForm, java.awt.BorderLayout.CENTER);

        pnlNut.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 4));

        btnThem.setText("Thêm");
        btnThem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemActionPerformed(evt);
            }
        });
        pnlNut.add(btnThem);

        btnSua.setText("Sửa");
        btnSua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSuaActionPerformed(evt);
            }
        });
        pnlNut.add(btnSua);

        btnKhoa.setText("Khóa");
        btnKhoa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnKhoaActionPerformed(evt);
            }
        });
        pnlNut.add(btnKhoa);

        btnLamMoi.setText("Làm mới");
        btnLamMoi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLamMoiActionPerformed(evt);
            }
        });
        pnlNut.add(btnLamMoi);

        lblTim.setText("Tìm:");
        pnlNut.add(lblTim);

        txtTim.setColumns(14);
        pnlNut.add(txtTim);

        btnTim.setText("Tìm");
        btnTim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimActionPerformed(evt);
            }
        });
        pnlNut.add(btnTim);

        pnlTren.add(pnlNut, java.awt.BorderLayout.SOUTH);

        add(pnlTren, java.awt.BorderLayout.NORTH);

        tblTaiKhoan.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane1.setViewportView(tblTaiKhoan);

        add(jScrollPane1, java.awt.BorderLayout.CENTER);

        lblTong.setText("Tổng số: 0 tài khoản");
        add(lblTong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        try {
            Model_TaiKhoan tk = docForm(false);
            if (tk != null && dao.them(tk)) {
                thongBao("Đã thêm tài khoản " + tk.getTenDangNhap());
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                loi("Tên đăng nhập hoặc độc giả này đã có tài khoản!");
            } else {
                loi("Lỗi CSDL: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        try {
            Model_TaiKhoan tk = docForm(true);
            if (tk != null && dao.sua(tk)) {
                thongBao("Đã cập nhật tài khoản mã " + tk.getMaTaiKhoan());
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                loi("Tên đăng nhập hoặc độc giả này đã có tài khoản!");
            } else {
                loi("Lỗi CSDL: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnKhoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKhoaActionPerformed
        String maStr = txtMa.getText().trim();
        if (maStr.isEmpty()) {
            loi("Chọn tài khoản cần khóa / mở khóa!");
            return;
        }
        int ma = Integer.parseInt(maStr);
        String ttHienTai = (String) cboTrangThai.getSelectedItem();
        String ttMoi = "KHOA".equals(ttHienTai) ? "HOAT_DONG" : "KHOA";
        String hanhDong = "KHOA".equals(ttMoi) ? "Khóa" : "Mở khóa";
        int ok = JOptionPane.showConfirmDialog(this,
                hanhDong + " tài khoản mã " + ma + "?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            if (dao.doiTrangThai(ma, ttMoi)) {
                thongBao("Đã " + hanhDong.toLowerCase() + " tài khoản mã " + ma);
            }
        } catch (SQLException e) {
            loi("Lỗi CSDL: " + e.getMessage());
        }
    }//GEN-LAST:event_btnKhoaActionPerformed

    private void btnLamMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLamMoiActionPerformed
        lamMoi();
    }//GEN-LAST:event_btnLamMoiActionPerformed

    private void btnTimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimActionPerformed
        napBang();
    }//GEN-LAST:event_btnTimActionPerformed

    private void btnThemDocGiaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemDocGiaActionPerformed
        moCuaSoThemDocGia();
    }//GEN-LAST:event_btnThemDocGiaActionPerformed

    // Chỉ để chạy thử riêng màn hình này: bấm Shift + F6
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Quản lý tài khoản");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setContentPane(new UI_TaiKhoanPanel());
            f.setSize(760, 490);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnKhoa;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnThemDocGia;
    private javax.swing.JButton btnTim;
    private javax.swing.JComboBox<String> cboDocGia;
    private javax.swing.JComboBox<String> cboQuyen;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblDocGia;
    private javax.swing.JLabel lblMa;
    private javax.swing.JLabel lblMatKhau;
    private javax.swing.JLabel lblQuyen;
    private javax.swing.JLabel lblTenDN;
    private javax.swing.JLabel lblTim;
    private javax.swing.JLabel lblTong;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JPanel pnlDocGia;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlNut;
    private javax.swing.JPanel pnlTren;
    private javax.swing.JTable tblTaiKhoan;
    private javax.swing.JTextField txtMa;
    private javax.swing.JPasswordField txtMatKhau;
    private javax.swing.JTextField txtTenDN;
    private javax.swing.JTextField txtTim;
    // End of variables declaration//GEN-END:variables
}
