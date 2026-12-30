package nguoi_dung;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class UI_MainThuNghiemFrame extends javax.swing.JFrame {

    public UI_MainThuNghiemFrame(Model_TaiKhoan tk) {
        initComponents();
        lblNguoiDung.setText("Xin chào: " + tk.getTenDangNhap()
                + "  |  Quyền: " + tk.getQuyen());

        if ("ADMIN".equals(tk.getQuyen())) {
            tabChinh.addTab("Quản lý độc giả", new UI_DocgiaPanel());
            tabChinh.addTab("Quản lý tài khoản", new UI_TaiKhoanPanel());
            tabChinh.addTab("Quản lý nội quy", new UI_NoiQuyPanel());
        } else {
            JPanel pnlDocGia = new JPanel(new BorderLayout());
            JLabel lbl = new JLabel("Đăng nhập thành công với tài khoản ĐỘC GIẢ (Mã ĐG: "
                    + tk.getMaDocGia() + ")", SwingConstants.CENTER);
            pnlDocGia.add(lbl, BorderLayout.CENTER);
            tabChinh.addTab("Trang chủ độc giả", pnlDocGia);
        }

        setSize(860, 560);
        setLocationRelativeTo(null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblNguoiDung = new javax.swing.JLabel();
        btnDangXuat = new javax.swing.JButton();
        tabChinh = new javax.swing.JTabbedPane();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Quản lý thư viện (Thử nghiệm)");

        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12));
        pnlHeader.setLayout(new java.awt.BorderLayout());

        lblNguoiDung.setText("Xin chào:");
        pnlHeader.add(lblNguoiDung, java.awt.BorderLayout.CENTER);

        btnDangXuat.setText("Đăng xuất");
        btnDangXuat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDangXuatActionPerformed(evt);
            }
        });
        pnlHeader.add(btnDangXuat, java.awt.BorderLayout.EAST);

        getContentPane().add(pnlHeader, java.awt.BorderLayout.NORTH);
        getContentPane().add(tabChinh, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnDangXuatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDangXuatActionPerformed
        int ok = JOptionPane.showConfirmDialog(this, "Bạn muốn đăng xuất?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            dispose();
            new UI_DangNhapFrame().setVisible(true);
        }
    }//GEN-LAST:event_btnDangXuatActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDangXuat;
    private javax.swing.JLabel lblNguoiDung;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JTabbedPane tabChinh;
    // End of variables declaration//GEN-END:variables
}
