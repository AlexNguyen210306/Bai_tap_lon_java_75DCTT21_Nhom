package muon_tra;

import chung.TienIch;
import java.awt.event.HierarchyEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class UI_ViPhamPanel extends javax.swing.JPanel {

    private static final String CHUA_CHON = "-- Chưa chọn --";

    private final Dao_ViPham dao = new Dao_ViPham();
    private DefaultTableModel model;
    // Dòng thứ r của bảng ứng với ds.get(r)
    private List<Model_ViPham> ds = new ArrayList<>();

    public UI_ViPhamPanel() {
        initComponents();
        model = taoBang(tblViPham, "Mã vi phạm", "Mã phiếu mượn", "Độc giả", "Nội quy",
                "Ghi chú", "Tiền phạt", "Nộp phạt");
        tblViPham.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) chonDong();
        });

        // Mỗi lần màn hình hiện ra (mở tab) thì tải dữ liệu mới,
        // vì người dùng có thể vừa thêm sách hay độc giả ở tab khác
        addHierarchyListener(e -> {
            boolean vuaAnHien = (e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0;
            if (vuaAnHien && isShowing()) lamMoi();
        });
    }

    // Tạo bảng chỉ để xem, không sửa trực tiếp trên ô
    private DefaultTableModel taoBang(JTable tbl, String... cot) {
        DefaultTableModel m = new DefaultTableModel(cot, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tbl.setModel(m);
        tbl.setRowHeight(22);
        return m;
    }

    // Mục "3 - Tin học" thì trả về 3; chưa chọn thì trả về 0
    private int layMa(JComboBox<String> cbo) {
        if (cbo.getSelectedIndex() <= 0) return 0;
        return Integer.parseInt(((String) cbo.getSelectedItem()).split(" - ")[0]);
    }

    // Chọn sẵn mục có mã cần tìm. Không thấy thì để "Chưa chọn"
    private void chonMa(JComboBox<String> cbo, int ma) {
        cbo.setSelectedIndex(0);
        for (int i = 1; i < cbo.getItemCount(); i++) {
            if (cbo.getItemAt(i).startsWith(ma + " - ")) cbo.setSelectedIndex(i);
        }
    }

    private void doVaoOChon(JComboBox<String> cbo, List<String> dsMuc) {
        cbo.removeAllItems();
        cbo.addItem(CHUA_CHON);
        for (String muc : dsMuc) cbo.addItem(muc);
    }

    private void napBang() {
        try {
            ds = dao.timKiem(txtTim.getText().trim());
            model.setRowCount(0);
            long chuaNop = 0;
            for (Model_ViPham vp : ds) {
                model.addRow(new Object[] {
                    vp.getMaViPham(),
                    vp.getMaPhieuMuon(),
                    vp.getTenDocGia(),
                    vp.getTenNoiQuy(),
                    vp.getGhiChu() == null ? "" : vp.getGhiChu(),
                    vp.getTienPhat(),
                    vp.isDaNop() ? "Đã nộp" : "Chưa nộp"
                });
                if (!vp.isDaNop()) chuaNop += vp.getTienPhat();
            }
            lblTong.setText("Tổng số: " + ds.size() + " vi phạm, chưa nộp " + chuaNop + " đồng");
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    private void chonDong() {
        int r = tblViPham.getSelectedRow();
        if (r < 0) return;
        Model_ViPham vp = ds.get(r);
        txtMa.setText(String.valueOf(vp.getMaViPham()));
        chonMa(cboPhieuMuon, vp.getMaPhieuMuon());
        chonMa(cboNoiQuy, vp.getMaNoiQuy());
        txtGhiChu.setText(vp.getGhiChu() == null ? "" : vp.getGhiChu());
        txtTienPhat.setText(String.valueOf(vp.getTienPhat()));
        chkDaNop.setSelected(vp.isDaNop());
    }

    private void lamMoi() {
        txtMa.setText("");
        txtGhiChu.setText("");
        txtTienPhat.setText("0");
        chkDaNop.setSelected(false);
        txtTim.setText("");
        try {
            doVaoOChon(cboPhieuMuon, dao.layPhieuMuon());
            doVaoOChon(cboNoiQuy, dao.layNoiQuy());
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
            return;
        }
        napBang();
    }

    // Kiểm tra form; sai thì báo lỗi và trả về null
    private Model_ViPham docForm() {
        int maPhieuMuon = layMa(cboPhieuMuon);
        int maNoiQuy = layMa(cboNoiQuy);
        if (maPhieuMuon == 0 || maNoiQuy == 0) {
            TienIch.thongBao(this, "Phải chọn phiếu mượn và nội quy bị vi phạm!");
            return null;
        }
        String ghiChu = txtGhiChu.getText().trim();
        if (ghiChu.length() > 255) {
            TienIch.thongBao(this, "Ghi chú tối đa 255 ký tự!");
            return null;
        }
        // Chỉ nhận 1 đến 9 chữ số, nên không nhận số âm
        String tien = txtTienPhat.getText().trim();
        if (!tien.matches("\\d{1,9}")) {
            TienIch.thongBao(this, "Tiền phạt phải là số nguyên từ 0 đến 999999999!");
            txtTienPhat.requestFocus();
            return null;
        }
        int ma = txtMa.getText().isEmpty() ? 0 : Integer.parseInt(txtMa.getText());
        return new Model_ViPham(ma, maPhieuMuon, maNoiQuy, ghiChu.isEmpty() ? null : ghiChu,
                Long.parseLong(tien), chkDaNop.isSelected());
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTren = new javax.swing.JPanel();
        pnlForm = new javax.swing.JPanel();
        lblMa = new javax.swing.JLabel();
        txtMa = new javax.swing.JTextField();
        lblPhieuMuon = new javax.swing.JLabel();
        cboPhieuMuon = new javax.swing.JComboBox<>();
        lblNoiQuy = new javax.swing.JLabel();
        cboNoiQuy = new javax.swing.JComboBox<>();
        lblGhiChu = new javax.swing.JLabel();
        txtGhiChu = new javax.swing.JTextField();
        lblTienPhat = new javax.swing.JLabel();
        pnlTien = new javax.swing.JPanel();
        txtTienPhat = new javax.swing.JTextField();
        btnTinhTien = new javax.swing.JButton();
        lblDaNop = new javax.swing.JLabel();
        chkDaNop = new javax.swing.JCheckBox();
        pnlNut = new javax.swing.JPanel();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTim = new javax.swing.JLabel();
        txtTim = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblViPham = new javax.swing.JTable();
        lblTong = new javax.swing.JLabel();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setLayout(new java.awt.BorderLayout(6, 6));

        pnlTren.setLayout(new java.awt.BorderLayout());

        pnlForm.setBorder(javax.swing.BorderFactory.createTitledBorder("Thông tin vi phạm"));
        pnlForm.setLayout(new java.awt.GridLayout(6, 2, 8, 6));

        lblMa.setText("Mã vi phạm (tự tăng):");
        pnlForm.add(lblMa);

        txtMa.setEditable(false);
        pnlForm.add(txtMa);

        lblPhieuMuon.setText("Phiếu mượn:");
        pnlForm.add(lblPhieuMuon);
        pnlForm.add(cboPhieuMuon);

        lblNoiQuy.setText("Nội quy bị vi phạm:");
        pnlForm.add(lblNoiQuy);
        pnlForm.add(cboNoiQuy);

        lblGhiChu.setText("Ghi chú:");
        pnlForm.add(lblGhiChu);
        pnlForm.add(txtGhiChu);

        lblTienPhat.setText("Tiền phạt (đồng):");
        pnlForm.add(lblTienPhat);

        pnlTien.setLayout(new java.awt.BorderLayout(6, 0));

        pnlTien.add(txtTienPhat, java.awt.BorderLayout.CENTER);

        btnTinhTien.setText("Tính tiền trả muộn");
        btnTinhTien.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTinhTienActionPerformed(evt);
            }
        });
        pnlTien.add(btnTinhTien, java.awt.BorderLayout.EAST);

        pnlForm.add(pnlTien);

        lblDaNop.setText("Nộp phạt:");
        pnlForm.add(lblDaNop);

        chkDaNop.setText("Đã nộp");
        pnlForm.add(chkDaNop);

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

        tblViPham.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane1.setViewportView(tblViPham);

        add(jScrollPane1, java.awt.BorderLayout.CENTER);

        lblTong.setText("Tổng số: 0 vi phạm");
        add(lblTong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnTinhTienActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTinhTienActionPerformed
        int maPhieuMuon = layMa(cboPhieuMuon);
        if (maPhieuMuon == 0) {
            TienIch.thongBao(this, "Chưa chọn phiếu mượn!");
            return;
        }
        try {
            long tien = dao.tinhTienTraMuon(maPhieuMuon);
            if (tien == 0) {
                TienIch.thongBao(this, "Phiếu này không bị trả muộn!");
                return;
            }
            chonMa(cboNoiQuy, Dao_ViPham.TRA_MUON);
            txtTienPhat.setText(String.valueOf(tien));
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }//GEN-LAST:event_btnTinhTienActionPerformed

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        if (!txtMa.getText().isEmpty()) {
            TienIch.thongBao(this, "Form đang mở vi phạm cũ. Bấm Làm mới rồi nhập vi phạm mới!");
            return;
        }
        Model_ViPham vp = docForm();
        if (vp == null) return;
        try {
            dao.them(vp);
            lamMoi();
            TienIch.thongBao(this, "Đã thêm vi phạm!");
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        if (txtMa.getText().isEmpty()) {
            TienIch.thongBao(this, "Chọn vi phạm cần sửa trong bảng!");
            return;
        }
        Model_ViPham vp = docForm();
        if (vp == null) return;
        try {
            dao.sua(vp);
            lamMoi();
            TienIch.thongBao(this, "Đã sửa vi phạm mã " + vp.getMaViPham());
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        if (txtMa.getText().isEmpty()) {
            TienIch.thongBao(this, "Chọn vi phạm cần xóa trong bảng!");
            return;
        }
        int ma = Integer.parseInt(txtMa.getText());
        if (!TienIch.hoi(this, "Xóa vi phạm mã " + ma + "?")) return;
        try {
            dao.xoa(ma);
            lamMoi();
            TienIch.thongBao(this, "Đã xóa vi phạm mã " + ma);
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
            JFrame f = new JFrame("Vi phạm");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setContentPane(new UI_ViPhamPanel());
            f.setSize(900, 560);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTim;
    private javax.swing.JButton btnTinhTien;
    private javax.swing.JButton btnXoa;
    private javax.swing.JComboBox<String> cboNoiQuy;
    private javax.swing.JComboBox<String> cboPhieuMuon;
    private javax.swing.JCheckBox chkDaNop;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblDaNop;
    private javax.swing.JLabel lblGhiChu;
    private javax.swing.JLabel lblMa;
    private javax.swing.JLabel lblNoiQuy;
    private javax.swing.JLabel lblPhieuMuon;
    private javax.swing.JLabel lblTienPhat;
    private javax.swing.JLabel lblTim;
    private javax.swing.JLabel lblTong;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlNut;
    private javax.swing.JPanel pnlTien;
    private javax.swing.JPanel pnlTren;
    private javax.swing.JTable tblViPham;
    private javax.swing.JTextField txtGhiChu;
    private javax.swing.JTextField txtMa;
    private javax.swing.JTextField txtTienPhat;
    private javax.swing.JTextField txtTim;
    // End of variables declaration//GEN-END:variables
}
