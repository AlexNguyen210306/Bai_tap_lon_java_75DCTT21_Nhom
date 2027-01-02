package yeu_cau_cua_doc_gia;

import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class DatSachPanel extends javax.swing.JPanel {
    private final DatSachDAO dao = new DatSachDAO();
    private DefaultTableModel model;

    public DatSachPanel() {
        initComponents();
        model = new DefaultTableModel(new String[] { "Mã đặt sách", "Mã độc giả", "Mã sách", "Số lượng", "Ngày đặt (yyyy-MM-dd)", "Trạng thái" }, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tblDuLieu.setModel(model);
        tblDuLieu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) chonDong();
        });
        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnXoa.addActionListener(e -> xoa());
        btnLamMoi.addActionListener(e -> lamMoi());
        btnTim.addActionListener(e -> napBang());
        lamMoi();
    }

    private int docSo(String text, String ten) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(ten + " phải là số nguyên");
        }
    }

    private DatSach docForm(boolean canMa) {
        DatSach item = new DatSach(0, docSo(txtMaDocGia.getText(), "Mã độc giả"), docSo(txtMaSach.getText(), "Mã sách"), docSo(txtSoLuong.getText(), "Số lượng"), txtNgayDat.getText().trim(), txtTrangThai.getText().trim());
        if (item.getMaDocGia() <= 0) throw new IllegalArgumentException("Mã độc giả phải lớn hơn 0");
        if (item.getMaSach() <= 0) throw new IllegalArgumentException("Mã sách phải lớn hơn 0");
        if (item.getSoLuong() <= 0) throw new IllegalArgumentException("Số lượng phải lớn hơn 0");
        try {
            int nam = java.time.LocalDate.parse(item.getNgayDat()).getYear();
            if (nam < 1000 || nam > 9999) throw new IllegalArgumentException("Năm phải từ 1000 đến 9999");
        } catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException("Ngày đặt phải có dạng yyyy-MM-dd");
        }
        if (item.getTrangThai().isEmpty()) throw new IllegalArgumentException("Nhập trạng thái");
        if (item.getTrangThai().codePointCount(0, item.getTrangThai().length()) > 20)
            throw new IllegalArgumentException("Trạng thái tối đa 20 ký tự");
        if (canMa) item.setMaDatSach(docSo(txtMaDatSach.getText(), "Mã"));
        return item;
    }

    private void napBang() {
        try {
            String ma = txtMaDocGia.getText().trim();
            int maDocGia = ma.isEmpty() ? 0 : docSo(ma, "Mã độc giả");
            if (!ma.isEmpty() && maDocGia <= 0) throw new IllegalArgumentException("Mã độc giả phải lớn hơn 0");
            ArrayList<DatSach> ds = dao.danhSach(maDocGia);
            String tuKhoa = txtTim.getText().trim().toLowerCase();
            model.setRowCount(0);
            for (DatSach item : ds) {
                Object[] row = { item.getMaDatSach(), item.getMaDocGia(), item.getMaSach(), item.getSoLuong(), item.getNgayDat(), item.getTrangThai() };
                String text = java.util.Arrays.toString(row).toLowerCase();
                if (text.contains(tuKhoa)) model.addRow(row);
            }
            lblTong.setText("Tổng số: " + model.getRowCount());
        } catch (SQLException | IllegalArgumentException e) {
            baoLoi(e.getMessage());
        }
    }

    private void chonDong() {
        int row = tblDuLieu.getSelectedRow();
        if (row < 0) return;
        txtMaDatSach.setText(String.valueOf(model.getValueAt(row, 0)));
        txtMaDocGia.setText(String.valueOf(model.getValueAt(row, 1)));
        txtMaSach.setText(String.valueOf(model.getValueAt(row, 2)));
        txtSoLuong.setText(String.valueOf(model.getValueAt(row, 3)));
        txtNgayDat.setText(String.valueOf(model.getValueAt(row, 4)));
        txtTrangThai.setText(String.valueOf(model.getValueAt(row, 5)));
    }

    private void them() {
        try {
            dao.them(docForm(false));
            napBang();
        } catch (SQLException | IllegalArgumentException e) {
            baoLoi(e.getMessage());
        }
    }

    private void sua() {
        try {
            if (txtMaDatSach.getText().isEmpty()) throw new IllegalArgumentException("Chọn dòng cần sửa");
            dao.sua(docForm(true));
            napBang();
        } catch (SQLException | IllegalArgumentException e) {
            baoLoi(e.getMessage());
        }
    }

    private void xoa() {
        try {
            int row = tblDuLieu.getSelectedRow();
            if (row < 0) throw new IllegalArgumentException("Chọn dòng cần xóa");
            if (JOptionPane.showConfirmDialog(this, "Xóa dòng đã chọn?", "Xác nhận",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            dao.xoa(docSo(txtMaDatSach.getText(), "Mã"));
            napBang();
        } catch (SQLException | IllegalArgumentException e) {
            baoLoi(e.getMessage());
        }
    }

    private void lamMoi() {
        tblDuLieu.clearSelection();
        txtMaDatSach.setText("");
        txtMaDocGia.setText("");
        txtMaSach.setText("");
        txtSoLuong.setText("");
        txtNgayDat.setText(java.time.LocalDate.now().toString());
        txtTrangThai.setText("CHO_DUYET");
        txtTim.setText("");
        napBang();
    }

    private void baoLoi(String message) {
        JOptionPane.showMessageDialog(this, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlTren = new javax.swing.JPanel();
        pnlForm = new javax.swing.JPanel();
        pnlNut = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDuLieu = new javax.swing.JTable();
        lblTong = new javax.swing.JLabel("Tổng số: 0");
        lblTim = new javax.swing.JLabel("Từ khóa:");
        txtTim = new javax.swing.JTextField(12);
        btnThem = new javax.swing.JButton("Thêm");
        btnSua = new javax.swing.JButton("Sửa");
        btnXoa = new javax.swing.JButton("Xóa");
        btnLamMoi = new javax.swing.JButton("Làm mới");
        btnTim = new javax.swing.JButton("Tìm");
        setLayout(new java.awt.BorderLayout(6, 6));
        pnlTren.setLayout(new java.awt.BorderLayout());
        pnlForm.setBorder(javax.swing.BorderFactory.createTitledBorder("Thông tin đặt sách"));
        pnlForm.setLayout(new java.awt.GridLayout(6, 2, 8, 6));
        lblMaDatSach = new javax.swing.JLabel("Mã đặt sách:");
        txtMaDatSach = new javax.swing.JTextField();
        txtMaDatSach.setEditable(false);
        pnlForm.add(lblMaDatSach);
        pnlForm.add(txtMaDatSach);
        lblMaDocGia = new javax.swing.JLabel("Mã độc giả:");
        txtMaDocGia = new javax.swing.JTextField();
        pnlForm.add(lblMaDocGia);
        pnlForm.add(txtMaDocGia);
        lblMaSach = new javax.swing.JLabel("Mã sách:");
        txtMaSach = new javax.swing.JTextField();
        pnlForm.add(lblMaSach);
        pnlForm.add(txtMaSach);
        lblSoLuong = new javax.swing.JLabel("Số lượng:");
        txtSoLuong = new javax.swing.JTextField();
        pnlForm.add(lblSoLuong);
        pnlForm.add(txtSoLuong);
        lblNgayDat = new javax.swing.JLabel("Ngày đặt (yyyy-MM-dd):");
        txtNgayDat = new javax.swing.JTextField();
        pnlForm.add(lblNgayDat);
        pnlForm.add(txtNgayDat);
        lblTrangThai = new javax.swing.JLabel("Trạng thái:");
        txtTrangThai = new javax.swing.JTextField();
        pnlForm.add(lblTrangThai);
        pnlForm.add(txtTrangThai);
        pnlTren.add(pnlForm, java.awt.BorderLayout.CENTER);
        pnlNut.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        pnlNut.add(btnThem);
        pnlNut.add(btnSua);
        pnlNut.add(btnXoa);
        pnlNut.add(btnLamMoi);
        pnlNut.add(lblTim);
        pnlNut.add(txtTim);
        pnlNut.add(btnTim);
        pnlTren.add(pnlNut, java.awt.BorderLayout.SOUTH);
        add(pnlTren, java.awt.BorderLayout.NORTH);
        tblDuLieu.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane1.setViewportView(tblDuLieu);
        add(jScrollPane1, java.awt.BorderLayout.CENTER);
        add(lblTong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel pnlTren;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlNut;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblDuLieu;
    private javax.swing.JLabel lblTong;
    private javax.swing.JLabel lblTim;
    private javax.swing.JTextField txtTim;
    private javax.swing.JTextField txtMaDatSach;
    private javax.swing.JTextField txtMaDocGia;
    private javax.swing.JTextField txtMaSach;
    private javax.swing.JTextField txtSoLuong;
    private javax.swing.JTextField txtNgayDat;
    private javax.swing.JTextField txtTrangThai;
    private javax.swing.JLabel lblMaDatSach;
    private javax.swing.JLabel lblMaDocGia;
    private javax.swing.JLabel lblMaSach;
    private javax.swing.JLabel lblSoLuong;
    private javax.swing.JLabel lblNgayDat;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnXoa;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnTim;
    // End of variables declaration//GEN-END:variables
}

