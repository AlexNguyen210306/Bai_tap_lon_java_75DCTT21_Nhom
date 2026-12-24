package app.ui;

import app.dao.TaiKhoanDAO;
import java.awt.Frame;

public class RegisterDialog extends javax.swing.JDialog {
    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
    private String createdUsername;

    public RegisterDialog(Frame owner) {
        super(owner, true);
        initComponents();
        setLocationRelativeTo(owner);
        lblTitle.setForeground(Theme.PRIMARY);
        getRootPane().setDefaultButton(btnOK);

        char echo = txtPass.getEchoChar();
        chkShow.addActionListener(e -> {
            char c = chkShow.isSelected() ? (char) 0 : echo;
            txtPass.setEchoChar(c);
            txtPass2.setEchoChar(c);
        });
        btnHuy.addActionListener(e -> dispose());
        btnOK.addActionListener(e -> xuLyDangKy());
    }

    private void xuLyDangKy() {
        String loi = taiKhoanDAO.dangKy(
                txtHoTen.getText(), txtSDT.getText(), txtEmail.getText(),
                txtUser.getText(), new String(txtPass.getPassword()), new String(txtPass2.getPassword()));
        if (loi != null) {
            lblMsg.setText(loi);
            return;
        }
        createdUsername = txtUser.getText().trim();
        dispose();
    }

    public String getCreatedUsername() { return createdUsername; }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlRoot = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        pnlForm = new javax.swing.JPanel();
        lblHoTen = new javax.swing.JLabel();
        txtHoTen = new javax.swing.JTextField();
        lblSDT = new javax.swing.JLabel();
        txtSDT = new javax.swing.JTextField();
        lblEmail = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        lblUser = new javax.swing.JLabel();
        txtUser = new javax.swing.JTextField();
        lblPass = new javax.swing.JLabel();
        txtPass = new javax.swing.JPasswordField();
        lblPass2 = new javax.swing.JLabel();
        txtPass2 = new javax.swing.JPasswordField();
        chkShow = new javax.swing.JCheckBox();
        lblSpacer = new javax.swing.JLabel();
        pnlSouth = new javax.swing.JPanel();
        lblMsg = new javax.swing.JLabel();
        pnlBtns = new javax.swing.JPanel();
        btnHuy = new javax.swing.JButton();
        btnOK = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Đăng ký tài khoản độc giả");
        setModal(true);
        setResizable(false);

        pnlRoot.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 20, 24));
        pnlRoot.setLayout(new java.awt.BorderLayout(0, 12));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTitle.setText("Tạo tài khoản độc giả");
        pnlRoot.add(lblTitle, java.awt.BorderLayout.NORTH);

        pnlForm.setLayout(new java.awt.GridLayout(7, 2, 8, 8));

        lblHoTen.setText("Họ tên (*):");
        pnlForm.add(lblHoTen);

        txtHoTen.setColumns(18);
        pnlForm.add(txtHoTen);

        lblSDT.setText("Số điện thoại (*):");
        pnlForm.add(lblSDT);
        pnlForm.add(txtSDT);

        lblEmail.setText("Email (*):");
        pnlForm.add(lblEmail);
        pnlForm.add(txtEmail);

        lblUser.setText("Tên đăng nhập (*):");
        pnlForm.add(lblUser);
        pnlForm.add(txtUser);

        lblPass.setText("Mật khẩu (*):");
        pnlForm.add(lblPass);
        pnlForm.add(txtPass);

        lblPass2.setText("Nhập lại mật khẩu (*):");
        pnlForm.add(lblPass2);
        pnlForm.add(txtPass2);

        chkShow.setText("Hiện mật khẩu");
        pnlForm.add(chkShow);
        pnlForm.add(lblSpacer);

        pnlRoot.add(pnlForm, java.awt.BorderLayout.CENTER);

        pnlSouth.setLayout(new java.awt.BorderLayout(0, 8));

        lblMsg.setForeground(new java.awt.Color(171, 53, 53));
        lblMsg.setText(" ");
        pnlSouth.add(lblMsg, java.awt.BorderLayout.NORTH);

        pnlBtns.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnHuy.setText("Hủy");
        pnlBtns.add(btnHuy);

        btnOK.setText("Đăng ký");
        pnlBtns.add(btnOK);

        pnlSouth.add(pnlBtns, java.awt.BorderLayout.SOUTH);

        pnlRoot.add(pnlSouth, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlRoot, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHuy;
    private javax.swing.JButton btnOK;
    private javax.swing.JCheckBox chkShow;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblHoTen;
    private javax.swing.JLabel lblMsg;
    private javax.swing.JLabel lblPass;
    private javax.swing.JLabel lblPass2;
    private javax.swing.JLabel lblSDT;
    private javax.swing.JLabel lblSpacer;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblUser;
    private javax.swing.JPanel pnlBtns;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlRoot;
    private javax.swing.JPanel pnlSouth;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtHoTen;
    private javax.swing.JPasswordField txtPass;
    private javax.swing.JPasswordField txtPass2;
    private javax.swing.JTextField txtSDT;
    private javax.swing.JTextField txtUser;
    // End of variables declaration//GEN-END:variables
}
