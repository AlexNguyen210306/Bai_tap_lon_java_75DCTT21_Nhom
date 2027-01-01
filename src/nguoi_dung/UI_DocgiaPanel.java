package nguoi_dung;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class UI_DocgiaPanel extends javax.swing.JPanel {

    private static final DateTimeFormatter DMY =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Dao_Docgia dao = new Dao_Docgia();
    private DefaultTableModel model;

    public UI_DocgiaPanel() {
        initComponents();
        khoiTaoBang();
        napBang();
    }

    private void khoiTaoBang() {
        model = new DefaultTableModel(new String[] {
            "Mã ĐG", "Họ tên", "SĐT", "Ngày sinh", "Giới tính",
            "Địa chỉ", "Email", "Trạng thái"
        }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblDocGia.setModel(model);
        tblDocGia.setRowHeight(22);
        tblDocGia.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) chonDong();
        });
    }

    // Đọc CSDL (qua DAO) rồi đổ vào JTable
    private void napBang() {
        try {
            List<Model_Docgia> ds = dao.timKiem(txtTim.getText().trim());
            model.setRowCount(0);
            for (Model_Docgia dg : ds) {
                model.addRow(new Object[] {
                    dg.getMaDocGia(),
                    dg.getHoTen(),
                    dg.getSoDienThoai() == null ? "" : dg.getSoDienThoai(),
                    dg.getNgaySinh() == null ? "" : dg.getNgaySinh().format(DMY),
                    dg.getGioiTinh() == null ? "" : dg.getGioiTinh(),
                    dg.getDiaChi() == null ? "" : dg.getDiaChi(),
                    dg.getEmail() == null ? "" : dg.getEmail(),
                    dg.getTrangThai()
                });
            }
            lblTong.setText("Tổng số: " + ds.size() + " độc giả");
        } catch (SQLException e) {
            loi("Không đọc được dữ liệu:\n" + e.getMessage());
        }
    }

    private void chonDong() {
        int r = tblDocGia.getSelectedRow();
        if (r < 0) return;
        txtMa.setText(model.getValueAt(r, 0).toString());
        txtHoTen.setText(model.getValueAt(r, 1).toString());
        txtSdt.setText(model.getValueAt(r, 2).toString());
        txtNgaySinh.setText(model.getValueAt(r, 3).toString());
        String gt = model.getValueAt(r, 4).toString();
        if (!gt.isEmpty()) cboGioiTinh.setSelectedItem(gt);
        txtDiaChi.setText(model.getValueAt(r, 5).toString());
        txtEmail.setText(model.getValueAt(r, 6).toString());
        cboTrangThai.setSelectedItem(model.getValueAt(r, 7).toString());
    }

    // Kiểm tra dữ liệu trên form; sai thì báo lỗi và trả về null
    private Model_Docgia docForm(boolean canMa) {
        int ma = 0;
        if (canMa) {
            String maStr = txtMa.getText().trim();
            if (maStr.isEmpty()) {
                loi("Chọn độc giả cần sửa trong bảng!");
                return null;
            }
            ma = Integer.parseInt(maStr);
        }
        String hoTen = txtHoTen.getText().trim();
        if (hoTen.isEmpty()) {
            loi("Chưa nhập họ tên!");
            txtHoTen.requestFocus();
            return null;
        }
        String sdt = txtSdt.getText().trim();
        if (!sdt.isEmpty() && !sdt.matches("\\d{9,15}")) {
            loi("Số điện thoại chỉ gồm 9-15 chữ số!");
            txtSdt.requestFocus();
            return null;
        }
        LocalDate ngaySinh = null;
        String nsStr = txtNgaySinh.getText().trim();
        if (!nsStr.isEmpty()) {
            try {
                ngaySinh = LocalDate.parse(nsStr, DMY);
            } catch (DateTimeParseException e) {
                loi("Ngày sinh dạng dd/MM/yyyy!");
                txtNgaySinh.requestFocus();
                return null;
            }
        }
        String gioiTinh = (String) cboGioiTinh.getSelectedItem();
        String diaChi = txtDiaChi.getText().trim();
        String email = txtEmail.getText().trim();
        if (!email.isEmpty() && !email.contains("@")) {
            loi("Email không hợp lệ!");
            txtEmail.requestFocus();
            return null;
        }
        String trangThai = (String) cboTrangThai.getSelectedItem();
        return new Model_Docgia(
                ma,
                hoTen,
                sdt.isEmpty() ? null : sdt,
                ngaySinh,
                gioiTinh,
                diaChi.isEmpty() ? null : diaChi,
                email.isEmpty() ? null : email,
                trangThai);
    }

    private void lamMoi() {
        tblDocGia.clearSelection();
        txtMa.setText("");
        txtHoTen.setText("");
        txtSdt.setText("");
        txtNgaySinh.setText("");
        cboGioiTinh.setSelectedIndex(0);
        txtDiaChi.setText("");
        txtEmail.setText("");
        cboTrangThai.setSelectedIndex(0);
        txtHoTen.requestFocus();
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
        lblTrangThai = new javax.swing.JLabel();
        cboTrangThai = new javax.swing.JComboBox<>();
        pnlNut = new javax.swing.JPanel();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTim = new javax.swing.JLabel();
        txtTim = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDocGia = new javax.swing.JTable();
        lblTong = new javax.swing.JLabel();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setLayout(new java.awt.BorderLayout(6, 6));

        pnlTren.setLayout(new java.awt.BorderLayout());

        pnlForm.setBorder(javax.swing.BorderFactory.createTitledBorder("Thông tin độc giả"));
        pnlForm.setLayout(new java.awt.GridLayout(4, 4, 8, 6));

        lblMa.setText("Mã độc giả (tự tăng):");
        pnlForm.add(lblMa);

        txtMa.setEditable(false);
        pnlForm.add(txtMa);

        lblHoTen.setText("Họ tên:");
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

        tblDocGia.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane1.setViewportView(tblDocGia);

        add(jScrollPane1, java.awt.BorderLayout.CENTER);

        lblTong.setText("Tổng số: 0 độc giả");
        add(lblTong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        try {
            Model_Docgia dg = docForm(false);
            if (dg != null && dao.them(dg)) {
                thongBao("Đã thêm độc giả " + dg.getHoTen());
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                loi("Email đã được sử dụng!");
            } else {
                loi("Lỗi CSDL: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        try {
            Model_Docgia dg = docForm(true);
            if (dg != null && dao.sua(dg)) {
                thongBao("Đã cập nhật độc giả mã " + dg.getMaDocGia());
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                loi("Email đã được sử dụng!");
            } else {
                loi("Lỗi CSDL: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        String maStr = txtMa.getText().trim();
        if (maStr.isEmpty()) {
            loi("Chọn độc giả cần xóa!");
            return;
        }
        int ma = Integer.parseInt(maStr);
        int ok = JOptionPane.showConfirmDialog(this, "Xóa độc giả mã " + ma + "?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            if (dao.xoa(ma)) {
                thongBao("Đã xóa độc giả mã " + ma);
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                loi("Không thể xóa độc giả đang có tài khoản hoặc phiếu mượn liên quan!");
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
            JFrame f = new JFrame("Quản lý độc giả");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setContentPane(new UI_DocgiaPanel());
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
    private javax.swing.JComboBox<String> cboGioiTinh;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblDiaChi;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblGioiTinh;
    private javax.swing.JLabel lblHoTen;
    private javax.swing.JLabel lblMa;
    private javax.swing.JLabel lblNgaySinh;
    private javax.swing.JLabel lblSdt;
    private javax.swing.JLabel lblTim;
    private javax.swing.JLabel lblTong;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlNut;
    private javax.swing.JPanel pnlTren;
    private javax.swing.JTable tblDocGia;
    private javax.swing.JTextField txtDiaChi;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtHoTen;
    private javax.swing.JTextField txtMa;
    private javax.swing.JTextField txtNgaySinh;
    private javax.swing.JTextField txtSdt;
    private javax.swing.JTextField txtTim;
    // End of variables declaration//GEN-END:variables
}
