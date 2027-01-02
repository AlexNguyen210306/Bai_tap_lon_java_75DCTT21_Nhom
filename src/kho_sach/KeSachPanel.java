package kho_sach;

import chung.TienIch;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class KeSachPanel extends javax.swing.JPanel {

    private final KeSachDAO dao = new KeSachDAO();
    private DefaultTableModel model;

    public KeSachPanel() {
        initComponents();
        khoiTaoBang();
        napBang();
    }

    // Đặt tên cột, không cho sửa trực tiếp trên bảng
    private void khoiTaoBang() {
        model = new DefaultTableModel(new String[] {
            "Mã kệ", "Tên kệ", "Vị trí", "Sức chứa"
        }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblKeSach.setModel(model);
        tblKeSach.setRowHeight(22);
        tblKeSach.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) chonDong();
        });
    }

    // Đọc database (qua DAO) rồi đổ vào bảng, đồng thời đưa form về trống
    private void napBang() {
        try {
            List<KeSach> ds = dao.timKiem(txtTim.getText().trim());
            model.setRowCount(0);
            xoaForm();
            for (KeSach ke : ds) {
                model.addRow(new Object[] {
                    ke.getMaKe(),
                    ke.getTenKe(),
                    ke.getViTri() == null ? "" : ke.getViTri(),
                    ke.getSucChua()
                });
            }
            lblTong.setText("Tổng số: " + ds.size() + " kệ sách");
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    // Bấm một dòng thì đưa dữ liệu của dòng đó lên form
    private void chonDong() {
        int r = tblKeSach.getSelectedRow();
        if (r < 0) return;
        txtMa.setText(model.getValueAt(r, 0).toString());
        txtTenKe.setText(model.getValueAt(r, 1).toString());
        txtViTri.setText(model.getValueAt(r, 2).toString());
        txtSucChua.setText(model.getValueAt(r, 3).toString());
    }

    // Kiểm tra dữ liệu trên form; sai thì báo lỗi và trả về null
    private KeSach docForm() {
        String tenKe = txtTenKe.getText().trim();
        if (tenKe.isEmpty() || tenKe.length() > 100) {
            TienIch.thongBao(this, "Tên kệ không được trống và tối đa 100 ký tự!");
            txtTenKe.requestFocus();
            return null;
        }
        String viTri = txtViTri.getText().trim();
        if (viTri.length() > 255) {
            TienIch.thongBao(this, "Vị trí tối đa 255 ký tự!");
            txtViTri.requestFocus();
            return null;
        }
        // Chỉ nhận 1 đến 6 chữ số nên không bị lỗi khi đổi sang int
        String sucChua = txtSucChua.getText().trim();
        if (!sucChua.matches("\\d{1,6}") || Integer.parseInt(sucChua) == 0) {
            TienIch.thongBao(this, "Sức chứa phải là số nguyên từ 1 đến 999999!");
            txtSucChua.requestFocus();
            return null;
        }
        // Thêm mới thì ô mã đang trống, tạm để mã là 0
        String ma = txtMa.getText();
        return new KeSach(
                ma.isEmpty() ? 0 : Integer.parseInt(ma),
                tenKe,
                viTri.isEmpty() ? null : viTri,
                Integer.parseInt(sucChua));
    }

    private void xoaForm() {
        txtMa.setText("");
        txtTenKe.setText("");
        txtViTri.setText("");
        txtSucChua.setText("");
    }

    // Bỏ từ khóa tìm kiếm, tải lại toàn bộ bảng
    private void lamMoi() {
        txtTim.setText("");
        napBang();
        txtTenKe.requestFocus();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTren = new javax.swing.JPanel();
        pnlForm = new javax.swing.JPanel();
        lblMa = new javax.swing.JLabel();
        txtMa = new javax.swing.JTextField();
        lblTenKe = new javax.swing.JLabel();
        txtTenKe = new javax.swing.JTextField();
        lblViTri = new javax.swing.JLabel();
        txtViTri = new javax.swing.JTextField();
        lblSucChua = new javax.swing.JLabel();
        txtSucChua = new javax.swing.JTextField();
        pnlNut = new javax.swing.JPanel();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTim = new javax.swing.JLabel();
        txtTim = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblKeSach = new javax.swing.JTable();
        lblTong = new javax.swing.JLabel();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setLayout(new java.awt.BorderLayout(6, 6));

        pnlTren.setLayout(new java.awt.BorderLayout());

        pnlForm.setBorder(javax.swing.BorderFactory.createTitledBorder("Thông tin kệ sách"));
        pnlForm.setLayout(new java.awt.GridLayout(2, 4, 8, 6));

        lblMa.setText("Mã kệ (tự tăng):");
        pnlForm.add(lblMa);

        txtMa.setEditable(false);
        pnlForm.add(txtMa);

        lblTenKe.setText("Tên kệ:");
        pnlForm.add(lblTenKe);
        pnlForm.add(txtTenKe);

        lblViTri.setText("Vị trí:");
        pnlForm.add(lblViTri);
        pnlForm.add(txtViTri);

        lblSucChua.setText("Sức chứa (cuốn):");
        pnlForm.add(lblSucChua);
        pnlForm.add(txtSucChua);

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

        tblKeSach.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane1.setViewportView(tblKeSach);

        add(jScrollPane1, java.awt.BorderLayout.CENTER);

        lblTong.setText("Tổng số: 0 kệ sách");
        add(lblTong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        KeSach ke = docForm();
        if (ke == null) return;
        try {
            dao.them(ke);
            lamMoi();
            TienIch.thongBao(this, "Đã thêm: " + ke.getTenKe());
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        if (txtMa.getText().isEmpty()) {
            TienIch.thongBao(this, "Chọn kệ cần sửa trong bảng!");
            return;
        }
        KeSach ke = docForm();
        if (ke == null) return;
        try {
            dao.sua(ke);
            lamMoi();
            TienIch.thongBao(this, "Đã sửa kệ mã " + ke.getMaKe());
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        if (txtMa.getText().isEmpty()) {
            TienIch.thongBao(this, "Chọn kệ cần xóa trong bảng!");
            return;
        }
        int maKe = Integer.parseInt(txtMa.getText());
        if (!TienIch.hoi(this, "Xóa kệ mã " + maKe + "?")) return;
        try {
            dao.xoa(maKe);
            lamMoi();
            TienIch.thongBao(this, "Đã xóa kệ mã " + maKe);
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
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
            JFrame f = new JFrame("Quản lý kệ sách");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setContentPane(new KeSachPanel());
            f.setSize(820, 480);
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
    private javax.swing.JLabel lblMa;
    private javax.swing.JLabel lblSucChua;
    private javax.swing.JLabel lblTenKe;
    private javax.swing.JLabel lblTim;
    private javax.swing.JLabel lblTong;
    private javax.swing.JLabel lblViTri;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlNut;
    private javax.swing.JPanel pnlTren;
    private javax.swing.JTable tblKeSach;
    private javax.swing.JTextField txtMa;
    private javax.swing.JTextField txtSucChua;
    private javax.swing.JTextField txtTenKe;
    private javax.swing.JTextField txtTim;
    private javax.swing.JTextField txtViTri;
    // End of variables declaration//GEN-END:variables
}
