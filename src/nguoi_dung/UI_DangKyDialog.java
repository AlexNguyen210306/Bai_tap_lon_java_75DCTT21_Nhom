package nguoi_dung;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import javax.swing.JOptionPane;

public class UI_DangKyDialog extends javax.swing.JDialog {

    private static final DateTimeFormatter DMY =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Dao_DangNhap dao = new Dao_DangNhap();
    private String tenDangNhapMoi = null;

    public UI_DangKyDialog(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        setLocationRelativeTo(parent);
    }

    public String getTenDangNhapMoi() {
        return tenDangNhapMoi;
    }

    private void loi(String s) {
        JOptionPane.showMessageDialog(this, s, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlForm = new javax.swing.JPanel();
        lblTenDN = new javax.swing.JLabel();
        txtTenDN = new javax.swing.JTextField();
        lblMatKhau = new javax.swing.JLabel();
        txtMatKhau = new javax.swing.JPasswordField();
        lblNhapLai = new javax.swing.JLabel();
        txtNhapLai = new javax.swing.JPasswordField();
        lblHoTen = new javax.swing.JLabel();
        txtHoTen = new javax.swing.JTextField();
        lblSdt = new javax.swing.JLabel();
        txtSdt = new javax.swing.JTextField();
        lblNgaySinh = new javax.swing.JLabel();
        txtNgaySinh = new javax.swing.JTextField();
        lblGioiTinh = new javax.swing.JLabel();
        cboGioiTinh = new javax.swing.JComboBox<>();
        lblDiaChi = new javax.swing.JLabel();
        txtDiaChi = new javax.swing.JTextField();
        lblEmail = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        pnlNut = new javax.swing.JPanel();
        btnDangKy = new javax.swing.JButton();
        btnHuy = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Đăng ký tài khoản độc giả");

        pnlForm.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 6, 12));
        pnlForm.setLayout(new java.awt.GridLayout(9, 2, 8, 6));

        lblTenDN.setText("Tên đăng nhập (*):");
        pnlForm.add(lblTenDN);
        pnlForm.add(txtTenDN);

        lblMatKhau.setText("Mật khẩu (*):");
        pnlForm.add(lblMatKhau);
        pnlForm.add(txtMatKhau);

        lblNhapLai.setText("Nhập lại mật khẩu (*):");
        pnlForm.add(lblNhapLai);
        pnlForm.add(txtNhapLai);

        lblHoTen.setText("Họ tên (*):");
        pnlForm.add(lblHoTen);
        pnlForm.add(txtHoTen);

        lblSdt.setText("Số điện thoại:");
        pnlForm.add(lblSdt);
        pnlForm.add(txtSdt);

        lblNgaySinh.setText("Ngày sinh (dd/MM/yyyy):");
        pnlForm.add(lblNgaySinh);
        pnlForm.add(txtNgaySinh);

        lblGioiTinh.setText("Giới tính:");
        pnlForm.add(lblGioiTinh);

        cboGioiTinh.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Nam", "Nữ" }));
        pnlForm.add(cboGioiTinh);

        lblDiaChi.setText("Địa chỉ:");
        pnlForm.add(lblDiaChi);
        pnlForm.add(txtDiaChi);

        lblEmail.setText("Email:");
        pnlForm.add(lblEmail);
        pnlForm.add(txtEmail);

        getContentPane().add(pnlForm, java.awt.BorderLayout.CENTER);

        pnlNut.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 8));

        btnDangKy.setText("Đăng ký");
        btnDangKy.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDangKyActionPerformed(evt);
            }
        });
        pnlNut.add(btnDangKy);

        btnHuy.setText("Hủy");
        btnHuy.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHuyActionPerformed(evt);
            }
        });
        pnlNut.add(btnHuy);

        getContentPane().add(pnlNut, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnDangKyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDangKyActionPerformed
        String tenDN = txtTenDN.getText().trim();
        char[] pass = txtMatKhau.getPassword();
        char[] rePass = txtNhapLai.getPassword();
        String hoTen = txtHoTen.getText().trim();
        try {
            if (tenDN.isEmpty()) {
                loi("Chưa nhập tên đăng nhập!");
                txtTenDN.requestFocus();
                return;
            }
            if (pass.length == 0) {
                loi("Chưa nhập mật khẩu!");
                txtMatKhau.requestFocus();
                return;
            }
            if (!Arrays.equals(pass, rePass)) {
                loi("Mật khẩu nhập lại không khớp!");
                txtNhapLai.requestFocus();
                return;
            }
            if (hoTen.isEmpty()) {
                loi("Chưa nhập họ tên!");
                txtHoTen.requestFocus();
                return;
            }
            String sdt = txtSdt.getText().trim();
            if (!sdt.isEmpty() && !sdt.matches("\\d{9,15}")) {
                loi("Số điện thoại chỉ gồm 9-15 chữ số!");
                txtSdt.requestFocus();
                return;
            }
            LocalDate ngaySinh = null;
            String nsStr = txtNgaySinh.getText().trim();
            if (!nsStr.isEmpty()) {
                try {
                    ngaySinh = LocalDate.parse(nsStr, DMY);
                } catch (DateTimeParseException e) {
                    loi("Ngày sinh dạng dd/MM/yyyy!");
                    txtNgaySinh.requestFocus();
                    return;
                }
            }
            String email = txtEmail.getText().trim();
            if (!email.isEmpty() && !email.contains("@")) {
                loi("Email không hợp lệ!");
                txtEmail.requestFocus();
                return;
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

            if (dao.dangKy(tenDN, pass, dg)) {
                tenDangNhapMoi = tenDN;
                JOptionPane.showMessageDialog(this,
                        "Đăng ký thành công! Bạn có thể đăng nhập ngay.",
                        "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                loi("Tên đăng nhập hoặc email đã tồn tại!");
            } else {
                loi("Lỗi CSDL: " + e.getMessage());
            }
        } finally {
            Arrays.fill(pass, '0');
            Arrays.fill(rePass, '0');
        }
    }//GEN-LAST:event_btnDangKyActionPerformed

    private void btnHuyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHuyActionPerformed
        dispose();
    }//GEN-LAST:event_btnHuyActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDangKy;
    private javax.swing.JButton btnHuy;
    private javax.swing.JComboBox<String> cboGioiTinh;
    private javax.swing.JLabel lblDiaChi;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblGioiTinh;
    private javax.swing.JLabel lblHoTen;
    private javax.swing.JLabel lblMatKhau;
    private javax.swing.JLabel lblNgaySinh;
    private javax.swing.JLabel lblNhapLai;
    private javax.swing.JLabel lblSdt;
    private javax.swing.JLabel lblTenDN;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlNut;
    private javax.swing.JTextField txtDiaChi;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtHoTen;
    private javax.swing.JPasswordField txtMatKhau;
    private javax.swing.JTextField txtNgaySinh;
    private javax.swing.JPasswordField txtNhapLai;
    private javax.swing.JTextField txtSdt;
    private javax.swing.JTextField txtTenDN;
    // End of variables declaration//GEN-END:variables
}
