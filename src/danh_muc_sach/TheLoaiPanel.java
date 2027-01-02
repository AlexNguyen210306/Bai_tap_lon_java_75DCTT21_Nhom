package danh_muc_sach;

import chung.TienIch;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class TheLoaiPanel extends JPanel {
    private final TheLoaiDAO dao = new TheLoaiDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã", "Tên thể loại", "Mô tả"}, 0);

    public TheLoaiPanel() {
        initComponents();
        khoiTaoBang();
        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnXoa.addActionListener(e -> xoa());
        btnLamMoi.addActionListener(e -> lamMoi());
        btnTim.addActionListener(e -> napBang());
        txtTim.addActionListener(e -> napBang());
        napBang();
    }

    private void khoiTaoBang() {
        tblTheLoai.setModel(model);
        tblTheLoai.setDefaultEditor(Object.class, null);
        tblTheLoai.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblTheLoai.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                chonDong();
            }
        });
    }

    private void napBang() {
        String tuKhoa = txtTim.getText().strip();
        try {
            List<TheLoai> danhSach = tuKhoa.isEmpty() ? dao.layTatCa() : dao.timKiem(tuKhoa);
            tblTheLoai.clearSelection();
            model.setRowCount(0);
            for (TheLoai theLoai : danhSach) {
                model.addRow(new Object[]{
                    theLoai.getMaTheLoai(),
                    theLoai.getTenTheLoai(),
                    theLoai.getMoTa()
                });
            }
            lblTong.setText("Tổng số: " + danhSach.size() + " thể loại");
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    private void chonDong() {
        int dong = tblTheLoai.getSelectedRow();
        if (dong < 0) {
            xoaTrangForm();
            return;
        }
        // Dùng chỉ số của model để vẫn lấy đúng dữ liệu khi đổi vị trí cột.
        dong = tblTheLoai.convertRowIndexToModel(dong);
        txtMa.setText(model.getValueAt(dong, 0).toString());
        txtTenTheLoai.setText((String) model.getValueAt(dong, 1));
        txtMoTa.setText((String) model.getValueAt(dong, 2));
    }

    private void xoaTrangForm() {
        txtMa.setText("");
        txtTenTheLoai.setText("");
        txtMoTa.setText("");
    }

    private void lamMoi() {
        txtTim.setText("");
        tblTheLoai.clearSelection();
        xoaTrangForm();
        napBang();
        txtTenTheLoai.requestFocusInWindow();
    }

    private TheLoai docForm() {
        if (!QuanLyDanhMuc.hopLe(txtTenTheLoai, "Tên thể loại", 100, true)) {
            return null;
        }
        if (!QuanLyDanhMuc.hopLe(txtMoTa, "Mô tả", 255, false)) {
            return null;
        }
        TheLoai theLoai = new TheLoai();
        theLoai.setTenTheLoai(txtTenTheLoai.getText().strip());
        theLoai.setMoTa(QuanLyDanhMuc.docTuyChon(txtMoTa));
        return theLoai;
    }

    private void them() {
        TheLoai theLoai = docForm();
        if (theLoai == null) {
            return;
        }
        try {
            // MySQL tự cấp mã cho bản ghi mới.
            if (dao.them(theLoai)) {
                lamMoi();
            } else {
                TienIch.thongBao(this, "Chưa thêm được thể loại.");
            }
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    private boolean daChonDong() {
        if (tblTheLoai.getSelectedRow() < 0) {
            TienIch.thongBao(this, "Vui lòng chọn một dòng.");
            return false;
        }
        return true;
    }

    private void sua() {
        if (!daChonDong()) {
            return;
        }
        TheLoai theLoai = docForm();
        if (theLoai == null) {
            return;
        }
        theLoai.setMaTheLoai(Integer.parseInt(txtMa.getText()));
        try {
            if (dao.sua(theLoai)) {
                lamMoi();
            } else {
                TienIch.thongBao(this, "Dữ liệu đã thay đổi. Hãy bấm Làm mới.");
            }
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    private void xoa() {
        if (!daChonDong()) {
            return;
        }
        int dong = tblTheLoai.convertRowIndexToModel(tblTheLoai.getSelectedRow());
        int maTheLoai = (Integer) model.getValueAt(dong, 0);
        String ten = (String) model.getValueAt(dong, 1);
        if (!TienIch.hoi(this, "Xóa " + ten + " (mã " + maTheLoai + ")?")) {
            return;
        }
        try {
            if (dao.xoa(maTheLoai)) {
                lamMoi();
            } else {
                TienIch.thongBao(this, "Dữ liệu đã thay đổi. Hãy bấm Làm mới.");
            }
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTren = new javax.swing.JPanel();
        pnlForm = new javax.swing.JPanel();
        lblMa = new javax.swing.JLabel();
        txtMa = new javax.swing.JTextField();
        lblTenTheLoai = new javax.swing.JLabel();
        txtTenTheLoai = new javax.swing.JTextField();
        lblMoTa = new javax.swing.JLabel();
        txtMoTa = new javax.swing.JTextField();
        pnlNut = new javax.swing.JPanel();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTim = new javax.swing.JLabel();
        txtTim = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblTheLoai = new javax.swing.JTable();
        lblTong = new javax.swing.JLabel();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setLayout(new java.awt.BorderLayout(6, 6));

        pnlTren.setLayout(new java.awt.BorderLayout());

        pnlForm.setBorder(javax.swing.BorderFactory.createTitledBorder("Thông tin thể loại"));
        pnlForm.setLayout(new java.awt.GridLayout(3, 2, 8, 6));

        lblMa.setText("Mã thể loại (tự tăng):");
        pnlForm.add(lblMa);

        txtMa.setEditable(false);
        pnlForm.add(txtMa);

        lblTenTheLoai.setText("Tên thể loại:");
        pnlForm.add(lblTenTheLoai);
        pnlForm.add(txtTenTheLoai);

        lblMoTa.setText("Mô tả:");
        pnlForm.add(lblMoTa);
        pnlForm.add(txtMoTa);


        pnlTren.add(pnlForm, java.awt.BorderLayout.CENTER);

        pnlNut.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 4));

        btnThem.setText("Thêm");
        pnlNut.add(btnThem);

        btnSua.setText("Sửa");
        pnlNut.add(btnSua);

        btnXoa.setText("Xóa");
        pnlNut.add(btnXoa);

        btnLamMoi.setText("Làm mới");
        pnlNut.add(btnLamMoi);

        lblTim.setText("Tìm:");
        pnlNut.add(lblTim);

        txtTim.setColumns(14);
        pnlNut.add(txtTim);

        btnTim.setText("Tìm");
        pnlNut.add(btnTim);

        pnlTren.add(pnlNut, java.awt.BorderLayout.SOUTH);

        add(pnlTren, java.awt.BorderLayout.NORTH);

        tblTheLoai.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane1.setViewportView(tblTheLoai);

        add(jScrollPane1, java.awt.BorderLayout.CENTER);

        lblTong.setText("Tổng số: 0 thể loại");
        add(lblTong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTim;
    private javax.swing.JButton btnXoa;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblMa;
    private javax.swing.JLabel lblMoTa;
    private javax.swing.JLabel lblTenTheLoai;
    private javax.swing.JLabel lblTim;
    private javax.swing.JLabel lblTong;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlNut;
    private javax.swing.JPanel pnlTren;
    private javax.swing.JTable tblTheLoai;
    private javax.swing.JTextField txtMa;
    private javax.swing.JTextField txtMoTa;
    private javax.swing.JTextField txtTenTheLoai;
    private javax.swing.JTextField txtTim;
    // End of variables declaration//GEN-END:variables
}
