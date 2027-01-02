package danh_muc_sach;

import chung.TienIch;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class TacGiaPanel extends JPanel {
    private final TacGiaDAO dao = new TacGiaDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã", "Tên tác giả", "Quốc tịch"}, 0);

    public TacGiaPanel() {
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
        tblTacGia.setModel(model);
        tblTacGia.setDefaultEditor(Object.class, null);
        tblTacGia.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblTacGia.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                chonDong();
            }
        });
    }

    private void napBang() {
        String tuKhoa = txtTim.getText().strip();
        try {
            List<TacGia> danhSach = tuKhoa.isEmpty() ? dao.layTatCa() : dao.timKiem(tuKhoa);
            tblTacGia.clearSelection();
            model.setRowCount(0);
            for (TacGia tacGia : danhSach) {
                model.addRow(new Object[]{
                    tacGia.getMaTacGia(),
                    tacGia.getTenTacGia(),
                    tacGia.getQuocTich()
                });
            }
            lblTong.setText("Tổng số: " + danhSach.size() + " tác giả");
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    private void chonDong() {
        int dong = tblTacGia.getSelectedRow();
        if (dong < 0) {
            xoaTrangForm();
            return;
        }
        // Dùng chỉ số của model để vẫn lấy đúng dữ liệu khi đổi vị trí cột.
        dong = tblTacGia.convertRowIndexToModel(dong);
        txtMa.setText(model.getValueAt(dong, 0).toString());
        txtTenTacGia.setText((String) model.getValueAt(dong, 1));
        txtQuocTich.setText((String) model.getValueAt(dong, 2));
    }

    private void xoaTrangForm() {
        txtMa.setText("");
        txtTenTacGia.setText("");
        txtQuocTich.setText("");
    }

    private void lamMoi() {
        txtTim.setText("");
        tblTacGia.clearSelection();
        xoaTrangForm();
        napBang();
        txtTenTacGia.requestFocusInWindow();
    }

    private TacGia docForm() {
        if (!QuanLyDanhMuc.hopLe(txtTenTacGia, "Tên tác giả", 100, true)) {
            return null;
        }
        if (!QuanLyDanhMuc.hopLe(txtQuocTich, "Quốc tịch", 100, false)) {
            return null;
        }
        TacGia tacGia = new TacGia();
        tacGia.setTenTacGia(txtTenTacGia.getText().strip());
        tacGia.setQuocTich(QuanLyDanhMuc.docTuyChon(txtQuocTich));
        return tacGia;
    }

    private void them() {
        TacGia tacGia = docForm();
        if (tacGia == null) {
            return;
        }
        try {
            // MySQL tự cấp mã cho bản ghi mới.
            if (dao.them(tacGia)) {
                lamMoi();
            } else {
                TienIch.thongBao(this, "Chưa thêm được tác giả.");
            }
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    private boolean daChonDong() {
        if (tblTacGia.getSelectedRow() < 0) {
            TienIch.thongBao(this, "Vui lòng chọn một dòng.");
            return false;
        }
        return true;
    }

    private void sua() {
        if (!daChonDong()) {
            return;
        }
        TacGia tacGia = docForm();
        if (tacGia == null) {
            return;
        }
        tacGia.setMaTacGia(Integer.parseInt(txtMa.getText()));
        try {
            if (dao.sua(tacGia)) {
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
        int dong = tblTacGia.convertRowIndexToModel(tblTacGia.getSelectedRow());
        int maTacGia = (Integer) model.getValueAt(dong, 0);
        String ten = (String) model.getValueAt(dong, 1);
        if (!TienIch.hoi(this, "Xóa " + ten + " (mã " + maTacGia + ")?")) {
            return;
        }
        try {
            if (dao.xoa(maTacGia)) {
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
        lblTenTacGia = new javax.swing.JLabel();
        txtTenTacGia = new javax.swing.JTextField();
        lblQuocTich = new javax.swing.JLabel();
        txtQuocTich = new javax.swing.JTextField();
        pnlNut = new javax.swing.JPanel();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTim = new javax.swing.JLabel();
        txtTim = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblTacGia = new javax.swing.JTable();
        lblTong = new javax.swing.JLabel();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setLayout(new java.awt.BorderLayout(6, 6));

        pnlTren.setLayout(new java.awt.BorderLayout());

        pnlForm.setBorder(javax.swing.BorderFactory.createTitledBorder("Thông tin tác giả"));
        pnlForm.setLayout(new java.awt.GridLayout(3, 2, 8, 6));

        lblMa.setText("Mã tác giả (tự tăng):");
        pnlForm.add(lblMa);

        txtMa.setEditable(false);
        pnlForm.add(txtMa);

        lblTenTacGia.setText("Tên tác giả:");
        pnlForm.add(lblTenTacGia);
        pnlForm.add(txtTenTacGia);

        lblQuocTich.setText("Quốc tịch:");
        pnlForm.add(lblQuocTich);
        pnlForm.add(txtQuocTich);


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

        tblTacGia.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane1.setViewportView(tblTacGia);

        add(jScrollPane1, java.awt.BorderLayout.CENTER);

        lblTong.setText("Tổng số: 0 tác giả");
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
    private javax.swing.JLabel lblQuocTich;
    private javax.swing.JLabel lblTenTacGia;
    private javax.swing.JLabel lblTim;
    private javax.swing.JLabel lblTong;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlNut;
    private javax.swing.JPanel pnlTren;
    private javax.swing.JTable tblTacGia;
    private javax.swing.JTextField txtMa;
    private javax.swing.JTextField txtQuocTich;
    private javax.swing.JTextField txtTenTacGia;
    private javax.swing.JTextField txtTim;
    // End of variables declaration//GEN-END:variables
}
