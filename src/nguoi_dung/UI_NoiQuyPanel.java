package nguoi_dung;

import java.sql.SQLException;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class UI_NoiQuyPanel extends javax.swing.JPanel {

    private final Dao_NoiQuy dao = new Dao_NoiQuy();
    private DefaultTableModel model;

    public UI_NoiQuyPanel() {
        initComponents();
        khoiTaoBang();
        napBang();
    }

    private void khoiTaoBang() {
        model = new DefaultTableModel(
                new String[] { "Mã NQ", "Tên nội quy", "Nội dung", "Giá trị" }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblNoiQuy.setModel(model);
        tblNoiQuy.setRowHeight(22);
        tblNoiQuy.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) chonDong();
        });
    }

    // Đọc CSDL (qua DAO) rồi đổ vào JTable
    private void napBang() {
        try {
            List<Model_NoiQuy> ds = dao.timKiem(txtTim.getText().trim());
            model.setRowCount(0);
            for (Model_NoiQuy nq : ds) {
                model.addRow(new Object[] {
                    nq.getMaNoiQuy(),
                    nq.getTenNoiQuy(),
                    nq.getNoiDung(),
                    nq.getGiaTri() == null ? "" : nq.getGiaTri()
                });
            }
            lblTong.setText("Tổng số: " + ds.size() + " nội quy");
        } catch (SQLException e) {
            loi("Không đọc được dữ liệu:\n" + e.getMessage());
        }
    }

    private void chonDong() {
        int r = tblNoiQuy.getSelectedRow();
        if (r < 0) return;
        txtMa.setText(model.getValueAt(r, 0).toString());
        txtTenNoiQuy.setText(model.getValueAt(r, 1).toString());
        txtNoiDung.setText(model.getValueAt(r, 2).toString());
        txtGiaTri.setText(model.getValueAt(r, 3).toString());
    }

    // Kiểm tra dữ liệu trên form; sai thì báo lỗi và trả về null
    private Model_NoiQuy docForm(boolean canMa) {
        int ma = 0;
        if (canMa) {
            String maStr = txtMa.getText().trim();
            if (maStr.isEmpty()) {
                loi("Chọn nội quy cần sửa trong bảng!");
                return null;
            }
            ma = Integer.parseInt(maStr);
        }
        String ten = txtTenNoiQuy.getText().trim();
        if (ten.isEmpty()) {
            loi("Chưa nhập tên nội quy!");
            txtTenNoiQuy.requestFocus();
            return null;
        }
        String noiDung = txtNoiDung.getText().trim();
        if (noiDung.isEmpty()) {
            loi("Chưa nhập nội dung nội quy!");
            txtNoiDung.requestFocus();
            return null;
        }
        Integer giaTri = null;
        String gtStr = txtGiaTri.getText().trim();
        if (!gtStr.isEmpty()) {
            try {
                int v = Integer.parseInt(gtStr);
                if (v < 0) throw new NumberFormatException();
                giaTri = v;
            } catch (NumberFormatException e) {
                loi("Giá trị phải là số nguyên >= 0 (hoặc để trống)!");
                txtGiaTri.requestFocus();
                return null;
            }
        }
        return new Model_NoiQuy(ma, ten, noiDung, giaTri);
    }

    private void lamMoi() {
        tblNoiQuy.clearSelection();
        txtMa.setText("");
        txtTenNoiQuy.setText("");
        txtNoiDung.setText("");
        txtGiaTri.setText("");
        txtTenNoiQuy.requestFocus();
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
        lblTenNoiQuy = new javax.swing.JLabel();
        txtTenNoiQuy = new javax.swing.JTextField();
        lblNoiDung = new javax.swing.JLabel();
        txtNoiDung = new javax.swing.JTextField();
        lblGiaTri = new javax.swing.JLabel();
        txtGiaTri = new javax.swing.JTextField();
        pnlNut = new javax.swing.JPanel();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTim = new javax.swing.JLabel();
        txtTim = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblNoiQuy = new javax.swing.JTable();
        lblTong = new javax.swing.JLabel();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setLayout(new java.awt.BorderLayout(6, 6));

        pnlTren.setLayout(new java.awt.BorderLayout());

        pnlForm.setBorder(javax.swing.BorderFactory.createTitledBorder("Thông tin nội quy"));
        pnlForm.setLayout(new java.awt.GridLayout(4, 2, 8, 6));

        lblMa.setText("Mã nội quy (tự tăng):");
        pnlForm.add(lblMa);

        txtMa.setEditable(false);
        pnlForm.add(txtMa);

        lblTenNoiQuy.setText("Tên nội quy:");
        pnlForm.add(lblTenNoiQuy);
        pnlForm.add(txtTenNoiQuy);

        lblNoiDung.setText("Nội dung:");
        pnlForm.add(lblNoiDung);
        pnlForm.add(txtNoiDung);

        lblGiaTri.setText("Giá trị (để trống nếu chỉ có chữ):");
        pnlForm.add(lblGiaTri);
        pnlForm.add(txtGiaTri);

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

        btnXoa.setText("Xóa");
        btnXoa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoaActionPerformed(evt);
            }
        });
        pnlNut.add(btnXoa);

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

        tblNoiQuy.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane1.setViewportView(tblNoiQuy);

        add(jScrollPane1, java.awt.BorderLayout.CENTER);

        lblTong.setText("Tổng số: 0 nội quy");
        add(lblTong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        try {
            Model_NoiQuy nq = docForm(false);
            if (nq != null && dao.them(nq)) {
                thongBao("Đã thêm nội quy: " + nq.getTenNoiQuy());
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                loi("Tên nội quy đã tồn tại!");
            } else {
                loi("Lỗi CSDL: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        try {
            Model_NoiQuy nq = docForm(true);
            if (nq != null && dao.sua(nq)) {
                thongBao("Đã cập nhật nội quy mã " + nq.getMaNoiQuy());
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                loi("Tên nội quy đã tồn tại!");
            } else {
                loi("Lỗi CSDL: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        String maStr = txtMa.getText().trim();
        if (maStr.isEmpty()) {
            loi("Chọn nội quy cần xóa!");
            return;
        }
        int ma = Integer.parseInt(maStr);
        // Nội quy mã 1 đến 5 được code dùng sẵn nên chỉ sửa, không xóa
        if (ma >= 1 && ma <= 5) {
            loi("Nội quy mặc định (mã 1 đến 5) được hệ thống sử dụng nên chỉ được sửa, không được xóa!");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Xóa nội quy mã " + ma + "?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            if (dao.xoa(ma)) {
                thongBao("Đã xóa nội quy mã " + ma);
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                loi("Không thể xóa nội quy đang được sử dụng trong danh sách vi phạm!");
            } else {
                loi("Lỗi CSDL: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnXoaActionPerformed

    private void btnLamMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLamMoiActionPerformed
        lamMoi();
    }//GEN-LAST:event_btnLamMoiActionPerformed

    private void btnTimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimActionPerformed
        napBang();
    }//GEN-LAST:event_btnTimActionPerformed

    // Chỉ để chạy thử riêng màn hình này: bấm Shift + F6
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Quản lý nội quy");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setContentPane(new UI_NoiQuyPanel());
            f.setSize(720, 440);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTim;
    private javax.swing.JButton btnXoa;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblGiaTri;
    private javax.swing.JLabel lblMa;
    private javax.swing.JLabel lblNoiDung;
    private javax.swing.JLabel lblTenNoiQuy;
    private javax.swing.JLabel lblTim;
    private javax.swing.JLabel lblTong;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlNut;
    private javax.swing.JPanel pnlTren;
    private javax.swing.JTable tblNoiQuy;
    private javax.swing.JTextField txtGiaTri;
    private javax.swing.JTextField txtMa;
    private javax.swing.JTextField txtNoiDung;
    private javax.swing.JTextField txtTenNoiQuy;
    private javax.swing.JTextField txtTim;
    // End of variables declaration//GEN-END:variables
}
