package app.ui.admin;

import app.dao.DocGiaDAO;
import app.dao.SachDAO;
import app.dao.ViPhamDAO;
import app.model.DocGia;
import app.model.Sach;
import app.model.ViPham;
import app.ui.PhanTrangPanel;
import app.ui.Theme;
import java.awt.BorderLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

public class ViPhamPanel extends javax.swing.JPanel {
    private final ViPhamDAO dao = new ViPhamDAO();
    private final PhanTrangPanel<ViPham> pager;
    private boolean dangSua;
    private Integer maDangSua;

    public ViPhamPanel() {
        initComponents();
        lblTitle.setForeground(Theme.PRIMARY);
        lblSub.setForeground(Theme.MUTED);
        Theme.styleTable(table);

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        pager = new PhanTrangPanel<>(table, model, (v, stt) -> new Object[]{
                stt, v.getMaVP(), v.getDocGia(), v.getTenSach() == null ? "—" : v.getTenSach(),
                v.getLoiViPham(), v.getHinhThucXuLy(), String.format("%,.0fđ", v.getSoTienPhat()), v.getTrangThai()});
        pnlTableCard.add(pager, BorderLayout.SOUTH);

        btnTim.addActionListener(e -> loadData());
        txtTim.addActionListener(e -> loadData());
        btnLamMoi.addActionListener(e -> { txtTim.setText(""); loadData(); });
        btnThem.addActionListener(e -> batDauThem());
        btnSua.addActionListener(e -> batDauSua());
        btnLuu.addActionListener(e -> luu());
        btnHuy.addActionListener(e -> ketThucNhap());
        btnNop.addActionListener(e -> xuLy("Đã nộp phạt"));
        btnBoiThuong.addActionListener(e -> xuLy("Đã bồi thường"));
        btnMien.addActionListener(e -> xuLy("Được miễn"));
        btnHuyVP.addActionListener(e -> xuLy("Đã hủy"));
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) hienThiChon();
        });

        napCombos();
        khoaNhap(true);
        loadData();
    }

    private void napCombos() {
        try {
            cboDG.removeAllItems();
            for (DocGia d : new DocGiaDAO().danhSach("", null)) cboDG.addItem(d);
            cboSach.removeAllItems();
            cboSach.addItem(null);
            for (Sach s : new SachDAO().danhSach("", false)) cboSach.addItem(s);
        } catch (SQLException e) {
            Theme.msgError(this, e.getMessage());
        }
    }

    public void loadData() {
        try {
            var ds = dao.danhSach(txtTim.getText(), null);
            pager.setData(ds);
            lblSub.setText("Tổng " + ds.size() + " vi phạm · Độc giả còn nợ phạt chưa được mượn sách");
        } catch (SQLException e) {
            Theme.msgError(this, e.getMessage());
        }
    }

    private void hienThiChon() {
        ViPham v = pager.getSelectedItem();
        if (v == null) return;
        maDangSua = v.getMaVP();
        txtMa.setText(String.valueOf(v.getMaVP()));
        cboLoai.setSelectedItem(v.getLoiViPham());
        cboHinhThuc.setSelectedItem(v.getHinhThucXuLy());
        txtTien.setText(v.getSoTienPhat().toPlainString());
    }

    private void batDauThem() {
        dangSua = false;
        maDangSua = null;
        txtMa.setText("(tự động)");
        txtTien.setText("0");
        khoaNhap(false);
    }

    private void batDauSua() {
        ViPham v = pager.getSelectedItem();
        if (v == null) { Theme.msgInfo(this, "Chọn một vi phạm."); return; }
        if (!"Chưa xử lý".equals(v.getTrangThai())) { Theme.msgWarn(this, "Vi phạm đã xử lý, không sửa được."); return; }
        dangSua = true;
        maDangSua = v.getMaVP();
        khoaNhap(false);
        cboDG.setEnabled(false);
        cboSach.setEnabled(false);
        cboLoai.setEnabled(false);
    }

    private void luu() {
        BigDecimal tien;
        try {
            tien = new BigDecimal(txtTien.getText().trim());
            if (tien.compareTo(BigDecimal.ZERO) < 0) throw new NumberFormatException();
        } catch (Exception e) {
            Theme.msgWarn(this, "Số tiền phạt phải là số không âm.");
            return;
        }
        String loi;
        if (dangSua && maDangSua != null) {
            loi = dao.suaTien(maDangSua, tien, String.valueOf(cboHinhThuc.getSelectedItem()));
        } else {
            DocGia dg = (DocGia) cboDG.getSelectedItem();
            if (dg == null) { Theme.msgWarn(this, "Chọn độc giả vi phạm."); return; }
            Sach s = (Sach) cboSach.getSelectedItem();
            loi = dao.them(dg.getMaDG(), s == null ? null : s.getMaSach(),
                    String.valueOf(cboLoai.getSelectedItem()), String.valueOf(cboHinhThuc.getSelectedItem()), tien);
        }
        if (loi != null) { Theme.msgWarn(this, loi); return; }
        ketThucNhap();
        loadData();
    }

    private void xuLy(String trangThaiMoi) {
        ViPham v = pager.getSelectedItem();
        if (v == null) { Theme.msgInfo(this, "Chọn một vi phạm cần xử lý."); return; }
        String ghiChu = null;
        if ("Được miễn".equals(trangThaiMoi) || "Đã hủy".equals(trangThaiMoi)) {
            ghiChu = Theme.input(this, "Nhập lý do (" + trangThaiMoi + "):", "");
            if (ghiChu == null || ghiChu.isBlank()) return;
        } else if (!Theme.confirm(this, "Chuyển vi phạm #" + v.getMaVP() + " sang \"" + trangThaiMoi + "\"?")) {
            return;
        }
        String loi = dao.xuLy(v.getMaVP(), trangThaiMoi, ghiChu);
        if (loi != null) Theme.msgWarn(this, loi);
        loadData();
    }

    private void ketThucNhap() {
        dangSua = false;
        maDangSua = null;
        txtMa.setText("");
        txtTien.setText("");
        khoaNhap(true);
    }

    private void khoaNhap(boolean khoa) {
        cboDG.setEnabled(!khoa);
        cboSach.setEnabled(!khoa);
        cboLoai.setEnabled(!khoa);
        cboHinhThuc.setEnabled(!khoa);
        txtTien.setEnabled(!khoa);
        btnLuu.setEnabled(!khoa);
        btnHuy.setEnabled(!khoa);
        btnThem.setEnabled(khoa);
        btnSua.setEnabled(khoa);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSub = new javax.swing.JLabel();
        pnlCenter = new javax.swing.JPanel();
        pnlToolbar = new javax.swing.JPanel();
        txtTim = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnNop = new javax.swing.JButton();
        btnBoiThuong = new javax.swing.JButton();
        btnMien = new javax.swing.JButton();
        btnHuyVP = new javax.swing.JButton();
        pnlTableCard = new javax.swing.JPanel();
        scrTable = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        pnlForm = new javax.swing.JPanel();
        pnlFields = new javax.swing.JPanel();
        lblMa = new javax.swing.JLabel();
        txtMa = new javax.swing.JTextField();
        lblDG = new javax.swing.JLabel();
        cboDG = new javax.swing.JComboBox<>();
        lblSach = new javax.swing.JLabel();
        cboSach = new javax.swing.JComboBox<>();
        lblLoai = new javax.swing.JLabel();
        cboLoai = new javax.swing.JComboBox<>();
        lblHinhThuc = new javax.swing.JLabel();
        cboHinhThuc = new javax.swing.JComboBox<>();
        lblTien = new javax.swing.JLabel();
        txtTien = new javax.swing.JTextField();
        pnlFormBtns = new javax.swing.JPanel();
        btnLuu = new javax.swing.JButton();
        btnHuy = new javax.swing.JButton();

        setOpaque(false);
        setLayout(new java.awt.BorderLayout(0, 10));

        pnlHeader.setOpaque(false);
        pnlHeader.setLayout(new java.awt.GridLayout(2, 1));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTitle.setText("Quản lý vi phạm");
        pnlHeader.add(lblTitle);

        lblSub.setText("Quản lý vi phạm & xử lý tiền phạt");
        pnlHeader.add(lblSub);

        add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlCenter.setOpaque(false);
        pnlCenter.setLayout(new java.awt.BorderLayout(0, 8));

        pnlToolbar.setOpaque(false);
        pnlToolbar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 0));

        txtTim.setColumns(14);
        pnlToolbar.add(txtTim);

        btnTim.setText("Tìm");
        pnlToolbar.add(btnTim);

        btnLamMoi.setText("Làm mới");
        pnlToolbar.add(btnLamMoi);

        btnThem.setText("+ Thêm");
        pnlToolbar.add(btnThem);

        btnSua.setText("Sửa tiền");
        pnlToolbar.add(btnSua);

        btnNop.setText("Đã nộp phạt");
        pnlToolbar.add(btnNop);

        btnBoiThuong.setText("Đã bồi thường");
        pnlToolbar.add(btnBoiThuong);

        btnMien.setText("Miễn phạt");
        pnlToolbar.add(btnMien);

        btnHuyVP.setText("Hủy VP");
        pnlToolbar.add(btnHuyVP);

        pnlCenter.add(pnlToolbar, java.awt.BorderLayout.NORTH);

        pnlTableCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlTableCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        pnlTableCard.setLayout(new java.awt.BorderLayout());

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "STT", "Mã VP", "Độc giả", "Sách", "Lỗi vi phạm", "Hình thức", "Tiền phạt", "Trạng thái"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrTable.setViewportView(table);

        pnlTableCard.add(scrTable, java.awt.BorderLayout.CENTER);

        pnlCenter.add(pnlTableCard, java.awt.BorderLayout.CENTER);

        add(pnlCenter, java.awt.BorderLayout.CENTER);

        pnlForm.setBackground(new java.awt.Color(255, 255, 255));
        pnlForm.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        pnlForm.setLayout(new java.awt.BorderLayout(0, 8));

        pnlFields.setOpaque(false);
        pnlFields.setLayout(new java.awt.GridLayout(2, 6, 8, 6));

        lblMa.setText("Mã VP:");
        pnlFields.add(lblMa);

        txtMa.setEditable(false);
        pnlFields.add(txtMa);

        lblDG.setText("Độc giả (*):");
        pnlFields.add(lblDG);
        pnlFields.add(cboDG);

        lblSach.setText("Sách:");
        pnlFields.add(lblSach);
        pnlFields.add(cboSach);

        lblLoai.setText("Lỗi vi phạm:");
        pnlFields.add(lblLoai);

        cboLoai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Trả sách quá hạn", "Làm hư hỏng sách", "Mất sách", "Vi phạm khác" }));
        pnlFields.add(cboLoai);

        lblHinhThuc.setText("Hình thức:");
        pnlFields.add(lblHinhThuc);

        cboHinhThuc.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Phạt tiền mặt", "Bồi thường", "Khiển trách" }));
        pnlFields.add(cboHinhThuc);

        lblTien.setText("Tiền phạt (đ):");
        pnlFields.add(lblTien);
        pnlFields.add(txtTien);

        pnlForm.add(pnlFields, java.awt.BorderLayout.CENTER);

        pnlFormBtns.setOpaque(false);
        pnlFormBtns.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnLuu.setText("Lưu");
        pnlFormBtns.add(btnLuu);

        btnHuy.setText("Hủy");
        pnlFormBtns.add(btnHuy);

        pnlForm.add(pnlFormBtns, java.awt.BorderLayout.SOUTH);

        add(pnlForm, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBoiThuong;
    private javax.swing.JButton btnHuy;
    private javax.swing.JButton btnHuyVP;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnLuu;
    private javax.swing.JButton btnMien;
    private javax.swing.JButton btnNop;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTim;
    private javax.swing.JComboBox<DocGia> cboDG;
    private javax.swing.JComboBox<String> cboHinhThuc;
    private javax.swing.JComboBox<String> cboLoai;
    private javax.swing.JComboBox<Sach> cboSach;
    private javax.swing.JLabel lblDG;
    private javax.swing.JLabel lblHinhThuc;
    private javax.swing.JLabel lblLoai;
    private javax.swing.JLabel lblMa;
    private javax.swing.JLabel lblSach;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTien;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlCenter;
    private javax.swing.JPanel pnlFields;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlFormBtns;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlTableCard;
    private javax.swing.JPanel pnlToolbar;
    private javax.swing.JScrollPane scrTable;
    private javax.swing.JTable table;
    private javax.swing.JTextField txtMa;
    private javax.swing.JTextField txtTien;
    private javax.swing.JTextField txtTim;
    // End of variables declaration//GEN-END:variables
}
