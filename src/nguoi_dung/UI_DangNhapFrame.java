package nguoi_dung;

import chung.Phien;
import chung.UI_MainFrame;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.JOptionPane;

public class UI_DangNhapFrame extends javax.swing.JFrame {

    private final Dao_DangNhap dao = new Dao_DangNhap();

    public UI_DangNhapFrame() {
        initComponents();
        getRootPane().setDefaultButton(btnDangNhap); // Enter = Đăng nhập
        setLocationRelativeTo(null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlChinh = new javax.swing.JPanel();
        pnlForm = new javax.swing.JPanel();
        lblTenDN = new javax.swing.JLabel();
        txtTenDN = new javax.swing.JTextField();
        lblMatKhau = new javax.swing.JLabel();
        txtMatKhau = new javax.swing.JPasswordField();
        pnlDuoi = new javax.swing.JPanel();
        lblThongBao = new javax.swing.JLabel();
        pnlNut = new javax.swing.JPanel();
        btnDangNhap = new javax.swing.JButton();
        btnDangKy = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Đăng nhập hệ thống thư viện");

        pnlChinh.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        pnlChinh.setLayout(new java.awt.BorderLayout(0, 10));

        pnlForm.setLayout(new java.awt.GridLayout(2, 2, 8, 8));

        lblTenDN.setText("Tên đăng nhập:");
        pnlForm.add(lblTenDN);

        txtTenDN.setColumns(16);
        pnlForm.add(txtTenDN);

        lblMatKhau.setText("Mật khẩu:");
        pnlForm.add(lblMatKhau);

        txtMatKhau.setColumns(16);
        pnlForm.add(txtMatKhau);

        pnlChinh.add(pnlForm, java.awt.BorderLayout.CENTER);

        pnlDuoi.setLayout(new java.awt.BorderLayout(0, 6));

        lblThongBao.setForeground(new java.awt.Color(255, 0, 0));
        lblThongBao.setText(" ");
        pnlDuoi.add(lblThongBao, java.awt.BorderLayout.NORTH);

        pnlNut.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 8, 0));

        btnDangNhap.setText("Đăng nhập");
        btnDangNhap.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDangNhapActionPerformed(evt);
            }
        });
        pnlNut.add(btnDangNhap);

        btnDangKy.setText("Đăng ký");
        btnDangKy.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDangKyActionPerformed(evt);
            }
        });
        pnlNut.add(btnDangKy);

        pnlDuoi.add(pnlNut, java.awt.BorderLayout.SOUTH);

        pnlChinh.add(pnlDuoi, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlChinh, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnDangNhapActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDangNhapActionPerformed
        String tenDN = txtTenDN.getText().trim();
        char[] pass = txtMatKhau.getPassword();
        if (tenDN.isEmpty() || pass.length == 0) {
            lblThongBao.setText("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu!");
            Arrays.fill(pass, '0');
            return;
        }
        try {
            Model_TaiKhoan tk = dao.dangNhap(tenDN, pass);
            if (tk == null) {
                lblThongBao.setText("Sai tên đăng nhập hoặc mật khẩu!");
                txtMatKhau.setText("");
                txtMatKhau.requestFocus();
                return;
            }
            if ("KHOA".equals(tk.getTrangThai())) {
                lblThongBao.setText("Tài khoản đã bị khóa!");
                txtMatKhau.setText("");
                return;
            }
            dispose();
            Phien.batDau(tk.getTenDangNhap(), tk.getQuyen(), tk.getMaDocGia());
            new UI_MainFrame().setVisible(true);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Không kết nối được CSDL:\n" + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(pass, '0');
        }
    }//GEN-LAST:event_btnDangNhapActionPerformed

    private void btnDangKyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDangKyActionPerformed
        UI_DangKyDialog dlg = new UI_DangKyDialog(this, true);
        dlg.setVisible(true);
        if (dlg.getTenDangNhapMoi() != null) {
            txtTenDN.setText(dlg.getTenDangNhapMoi());
            txtMatKhau.setText("");
            lblThongBao.setText(" ");
            txtMatKhau.requestFocus();
        }
    }//GEN-LAST:event_btnDangKyActionPerformed

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new UI_DangNhapFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDangKy;
    private javax.swing.JButton btnDangNhap;
    private javax.swing.JLabel lblMatKhau;
    private javax.swing.JLabel lblTenDN;
    private javax.swing.JLabel lblThongBao;
    private javax.swing.JPanel pnlChinh;
    private javax.swing.JPanel pnlDuoi;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlNut;
    private javax.swing.JPasswordField txtMatKhau;
    private javax.swing.JTextField txtTenDN;
    // End of variables declaration//GEN-END:variables
}
