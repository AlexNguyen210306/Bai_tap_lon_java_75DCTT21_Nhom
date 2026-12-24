package app.ui;

import app.dao.TaiKhoanDAO;
import app.util.RememberLogin;
import app.util.Session;
import java.awt.Color;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class LoginFrame extends javax.swing.JFrame {
    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();

    public LoginFrame() {
        initComponents();
        getContentPane().setBackground(Theme.CANVAS);
        pnlRoot.setBackground(Theme.SURFACE);
        lblBrand.setForeground(Theme.PRIMARY);
        lblSub.setForeground(Theme.MUTED);
        lblHint.setForeground(Theme.MUTED);
        getRootPane().setDefaultButton(btnLogin);

        if (RememberLogin.dangBat()) {
            txtUser.setText(RememberLogin.getTenDangNhap());
            chkRemember.setSelected(true);
            SwingUtilities.invokeLater(pwdPass::requestFocusInWindow);
        }

        char defaultEcho = pwdPass.getEchoChar();
        chkShow.addActionListener(e -> pwdPass.setEchoChar(chkShow.isSelected() ? (char) 0 : defaultEcho));
        chkRemember.addActionListener(e -> {
            if (!chkRemember.isSelected()) RememberLogin.xoa();
        });
        btnLogin.addActionListener(e -> xuLyDangNhap());
        btnRegister.addActionListener(e -> moDangKy());
    }

    private void xuLyDangNhap() {
        String user = txtUser.getText().trim();
        String pass = new String(pwdPass.getPassword());
        String loi = taiKhoanDAO.dangNhap(user, pass);
        if (loi != null) {
            lblTB.setForeground(Theme.DANGER);
            lblTB.setText(loi);
            pwdPass.selectAll();
            pwdPass.requestFocusInWindow();
            return;
        }
        if (chkRemember.isSelected()) RememberLogin.luu(user);
        else RememberLogin.xoa();

        dispose();
        if (Session.laDocGia()) {
            new ReaderFrame().setVisible(true);
        } else {
            new MainFrame().setVisible(true);
        }
    }

    private void moDangKy() {
        RegisterDialog dlg = new RegisterDialog(this);
        dlg.setVisible(true);
        if (dlg.getCreatedUsername() != null) {
            txtUser.setText(dlg.getCreatedUsername());
            pwdPass.setText("");
            lblTB.setForeground(new Color(28, 120, 60));
            lblTB.setText("Đã tạo tài khoản. Nhập mật khẩu để đăng nhập.");
            pwdPass.requestFocusInWindow();
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlRoot = new javax.swing.JPanel();
        pnlHeader = new javax.swing.JPanel();
        lblBrand = new javax.swing.JLabel();
        lblSub = new javax.swing.JLabel();
        pnlForm = new javax.swing.JPanel();
        lblUser = new javax.swing.JLabel();
        txtUser = new javax.swing.JTextField();
        lblPass = new javax.swing.JLabel();
        pwdPass = new javax.swing.JPasswordField();
        chkShow = new javax.swing.JCheckBox();
        chkRemember = new javax.swing.JCheckBox();
        pnlBottom = new javax.swing.JPanel();
        lblTB = new javax.swing.JLabel();
        btnLogin = new javax.swing.JButton();
        btnRegister = new javax.swing.JButton();
        lblHint = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("LibHub — Đăng nhập hệ thống thư viện");
        setResizable(false);

        pnlRoot.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 28, 24, 28));
        pnlRoot.setLayout(new java.awt.BorderLayout(0, 14));

        pnlHeader.setLayout(new java.awt.GridLayout(2, 1));

        lblBrand.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblBrand.setText("LibHub");
        pnlHeader.add(lblBrand);

        lblSub.setText("Hệ thống quản lý thư viện");
        pnlHeader.add(lblSub);

        pnlRoot.add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlForm.setLayout(new java.awt.GridLayout(3, 2, 8, 10));

        lblUser.setText("Tên đăng nhập:");
        pnlForm.add(lblUser);

        txtUser.setColumns(16);
        pnlForm.add(txtUser);

        lblPass.setText("Mật khẩu:");
        pnlForm.add(lblPass);

        pwdPass.setColumns(16);
        pnlForm.add(pwdPass);

        chkShow.setText("Hiện mật khẩu");
        pnlForm.add(chkShow);

        chkRemember.setText("Nhớ tên đăng nhập");
        pnlForm.add(chkRemember);

        pnlRoot.add(pnlForm, java.awt.BorderLayout.CENTER);

        pnlBottom.setLayout(new java.awt.GridLayout(4, 1, 0, 8));

        lblTB.setForeground(new java.awt.Color(171, 53, 53));
        lblTB.setText(" ");
        pnlBottom.add(lblTB);

        btnLogin.setText("Đăng nhập");
        pnlBottom.add(btnLogin);

        btnRegister.setText("Đăng ký tài khoản độc giả");
        pnlBottom.add(btnRegister);

        lblHint.setText("Tài khoản mẫu: admin / thuthu / docgia1 — MK: 123456");
        pnlBottom.add(lblHint);

        pnlRoot.add(pnlBottom, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlRoot, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLogin;
    private javax.swing.JButton btnRegister;
    private javax.swing.JCheckBox chkRemember;
    private javax.swing.JCheckBox chkShow;
    private javax.swing.JLabel lblBrand;
    private javax.swing.JLabel lblHint;
    private javax.swing.JLabel lblPass;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTB;
    private javax.swing.JLabel lblUser;
    private javax.swing.JPanel pnlBottom;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlRoot;
    private javax.swing.JPasswordField pwdPass;
    private javax.swing.JTextField txtUser;
    // End of variables declaration//GEN-END:variables
}
