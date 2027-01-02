package kho_sach;

import chung.TienIch;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class NhaCungCapPanel extends javax.swing.JPanel {

    private final NhaCungCapDAO dao = new NhaCungCapDAO();
    private DefaultTableModel model;

    public NhaCungCapPanel() {
        initComponents();
        khoiTaoBang();
        napBang();
    }

    // Đặt tên cột, không cho sửa trực tiếp trên bảng
    private void khoiTaoBang() {
        model = new DefaultTableModel(new String[] {
            "Mã NCC", "Tên nhà cung cấp", "Địa chỉ", "Số điện thoại"
        }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblNhaCungCap.setModel(model);
        tblNhaCungCap.setRowHeight(22);
        tblNhaCungCap.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) chonDong();
        });
    }

    // Đọc database (qua DAO) rồi đổ vào bảng, đồng thời đưa form về trống
    private void napBang() {
        try {
            List<NhaCungCap> ds = dao.timKiem(txtTim.getText().trim());
            model.setRowCount(0);
            xoaForm();
            for (NhaCungCap ncc : ds) {
                model.addRow(new Object[] {
                    ncc.getMaNhaCungCap(),
                    ncc.getTenNhaCungCap(),
                    ncc.getDiaChi() == null ? "" : ncc.getDiaChi(),
                    ncc.getSoDienThoai() == null ? "" : ncc.getSoDienThoai()
                });
            }
            lblTong.setText("Tổng số: " + ds.size() + " nhà cung cấp");
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    // Bấm một dòng thì đưa dữ liệu của dòng đó lên form
    private void chonDong() {
        int r = tblNhaCungCap.getSelectedRow();
        if (r < 0) return;
        txtMa.setText(model.getValueAt(r, 0).toString());
        txtTen.setText(model.getValueAt(r, 1).toString());
        txtDiaChi.setText(model.getValueAt(r, 2).toString());
        txtSoDienThoai.setText(model.getValueAt(r, 3).toString());
    }

    // Kiểm tra dữ liệu trên form; sai thì báo lỗi và trả về null
    private NhaCungCap docForm() {
        String ten = txtTen.getText().trim();
        if (ten.isEmpty() || ten.length() > 150) {
            TienIch.thongBao(this, "Tên nhà cung cấp không được trống và tối đa 150 ký tự!");
            txtTen.requestFocus();
            return null;
        }
        String diaChi = txtDiaChi.getText().trim();
        if (diaChi.length() > 255) {
            TienIch.thongBao(this, "Địa chỉ tối đa 255 ký tự!");
            txtDiaChi.requestFocus();
            return null;
        }
        // Số điện thoại được để trống, đã nhập thì phải đúng dạng
        String sdt = txtSoDienThoai.getText().trim();
        if (!sdt.isEmpty() && !sdt.matches("\\d{9,15}")) {
            TienIch.thongBao(this, "Số điện thoại chỉ gồm 9 đến 15 chữ số!");
            txtSoDienThoai.requestFocus();
            return null;
        }
        // Thêm mới thì ô mã đang trống, tạm để mã là 0
        String ma = txtMa.getText();
        return new NhaCungCap(
                ma.isEmpty() ? 0 : Integer.parseInt(ma),
                ten,
                diaChi.isEmpty() ? null : diaChi,
                sdt.isEmpty() ? null : sdt);
    }

    private void xoaForm() {
        txtMa.setText("");
        txtTen.setText("");
        txtDiaChi.setText("");
        txtSoDienThoai.setText("");
    }

    // Bỏ từ khóa tìm kiếm, tải lại toàn bộ bảng
    private void lamMoi() {
        txtTim.setText("");
        napBang();
        txtTen.requestFocus();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTren = new javax.swing.JPanel();
        pnlForm = new javax.swing.JPanel();
        lblMa = new javax.swing.JLabel();
        txtMa = new javax.swing.JTextField();
        lblTen = new javax.swing.JLabel();
        txtTen = new javax.swing.JTextField();
        lblDiaChi = new javax.swing.JLabel();
        txtDiaChi = new javax.swing.JTextField();
        lblSoDienThoai = new javax.swing.JLabel();
        txtSoDienThoai = new javax.swing.JTextField();
        pnlNut = new javax.swing.JPanel();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTim = new javax.swing.JLabel();
        txtTim = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblNhaCungCap = new javax.swing.JTable();
        lblTong = new javax.swing.JLabel();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setLayout(new java.awt.BorderLayout(6, 6));

        pnlTren.setLayout(new java.awt.BorderLayout());

        pnlForm.setBorder(javax.swing.BorderFactory.createTitledBorder("Thông tin nhà cung cấp"));
        pnlForm.setLayout(new java.awt.GridLayout(2, 4, 8, 6));

        lblMa.setText("Mã nhà cung cấp (tự tăng):");
        pnlForm.add(lblMa);

        txtMa.setEditable(false);
        pnlForm.add(txtMa);

        lblTen.setText("Tên nhà cung cấp:");
        pnlForm.add(lblTen);
        pnlForm.add(txtTen);

        lblDiaChi.setText("Địa chỉ:");
        pnlForm.add(lblDiaChi);
        pnlForm.add(txtDiaChi);

        lblSoDienThoai.setText("Số điện thoại:");
        pnlForm.add(lblSoDienThoai);
        pnlForm.add(txtSoDienThoai);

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

        tblNhaCungCap.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane1.setViewportView(tblNhaCungCap);

        add(jScrollPane1, java.awt.BorderLayout.CENTER);

        lblTong.setText("Tổng số: 0 nhà cung cấp");
        add(lblTong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        NhaCungCap ncc = docForm();
        if (ncc == null) return;
        try {
            dao.them(ncc);
            lamMoi();
            TienIch.thongBao(this, "Đã thêm: " + ncc.getTenNhaCungCap());
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        if (txtMa.getText().isEmpty()) {
            TienIch.thongBao(this, "Chọn nhà cung cấp cần sửa trong bảng!");
            return;
        }
        NhaCungCap ncc = docForm();
        if (ncc == null) return;
        try {
            dao.sua(ncc);
            lamMoi();
            TienIch.thongBao(this, "Đã sửa nhà cung cấp mã " + ncc.getMaNhaCungCap());
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        if (txtMa.getText().isEmpty()) {
            TienIch.thongBao(this, "Chọn nhà cung cấp cần xóa trong bảng!");
            return;
        }
        int maNhaCungCap = Integer.parseInt(txtMa.getText());
        if (!TienIch.hoi(this, "Xóa nhà cung cấp mã " + maNhaCungCap + "?")) return;
        try {
            dao.xoa(maNhaCungCap);
            lamMoi();
            TienIch.thongBao(this, "Đã xóa nhà cung cấp mã " + maNhaCungCap);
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
            JFrame f = new JFrame("Quản lý nhà cung cấp");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setContentPane(new NhaCungCapPanel());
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
    private javax.swing.JLabel lblDiaChi;
    private javax.swing.JLabel lblMa;
    private javax.swing.JLabel lblSoDienThoai;
    private javax.swing.JLabel lblTen;
    private javax.swing.JLabel lblTim;
    private javax.swing.JLabel lblTong;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlNut;
    private javax.swing.JPanel pnlTren;
    private javax.swing.JTable tblNhaCungCap;
    private javax.swing.JTextField txtDiaChi;
    private javax.swing.JTextField txtMa;
    private javax.swing.JTextField txtSoDienThoai;
    private javax.swing.JTextField txtTen;
    private javax.swing.JTextField txtTim;
    // End of variables declaration//GEN-END:variables
}
