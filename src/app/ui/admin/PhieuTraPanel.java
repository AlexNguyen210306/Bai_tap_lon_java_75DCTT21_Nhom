package app.ui.admin;

import app.dao.MuonTraDAO;
import app.model.PhieuMuon;
import app.model.PhieuTra;
import app.ui.PhanTrangPanel;
import app.ui.Theme;
import java.awt.BorderLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import javax.swing.table.DefaultTableModel;

public class PhieuTraPanel extends javax.swing.JPanel {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final MuonTraDAO dao = new MuonTraDAO();
    private final PhanTrangPanel<PhieuTra> pager;

    public PhieuTraPanel() {
        initComponents();
        lblTitle.setForeground(Theme.PRIMARY);
        lblSub.setForeground(Theme.MUTED);
        Theme.styleTable(table);

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        pager = new PhanTrangPanel<>(table, model, (p, stt) -> new Object[]{
                stt, p.getMaPT(), p.getMaPM(), p.getDocGia(), p.getTenSach(), p.getSoLuongTra(),
                p.getNgayTra().format(FMT), p.getTinhTrang(),
                String.format("%,.0fđ", p.getTienPhat()), p.getTrangThai()});
        pnlTableCard.add(pager, BorderLayout.SOUTH);

        btnTim.addActionListener(e -> loadData());
        txtTim.addActionListener(e -> loadData());
        btnLamMoi.addActionListener(e -> { txtTim.setText(""); napPhieuMo(); loadData(); });
        btnThem.addActionListener(e -> batDauThem());
        btnHuyPT.addActionListener(e -> huyPhieuTra());
        btnLuu.addActionListener(e -> luu());
        btnHuy.addActionListener(e -> khoaNhap(true));
        cboPM.addActionListener(e -> capNhatPhat());
        cboTinhTrang.addActionListener(e -> capNhatPhat());
        txtNgayTra.addActionListener(e -> capNhatPhat());

        napPhieuMo();
        khoaNhap(true);
        loadData();
    }

    private void napPhieuMo() {
        try {
            cboPM.removeAllItems();
            for (PhieuMuon pm : dao.phieuMuonMo()) cboPM.addItem(pm);
        } catch (SQLException e) {
            Theme.msgError(this, e.getMessage());
        }
    }

    public void loadData() {
        try {
            var ds = dao.danhSachPhieuTra(txtTim.getText(), null);
            pager.setData(ds);
            lblSub.setText("Tổng " + ds.size() + " phiếu trả · Trễ 1-7 ngày: 5.000đ/ngày, sau đó 10.000đ/ngày; hư 50.000đ; mất 100.000đ");
        } catch (SQLException e) {
            Theme.msgError(this, e.getMessage());
        }
    }

    private void batDauThem() {
        napPhieuMo();
        txtNgayTra.setText(LocalDate.now().format(FMT));
        cboTinhTrang.setSelectedIndex(0);
        khoaNhap(false);
        capNhatPhat();
    }

    private void capNhatPhat() {
        PhieuMuon pm = (PhieuMuon) cboPM.getSelectedItem();
        if (pm == null) { txtTienPhat.setText("0đ"); return; }
        if (txtSLTra.getText().isBlank()) txtSLTra.setText(String.valueOf(pm.getConLai()));
        LocalDate ngayTra = parseDate(txtNgayTra.getText().trim());
        if (ngayTra == null) ngayTra = LocalDate.now();
        int tre = ngayTra.isAfter(pm.getHanTra()) ? (int) ChronoUnit.DAYS.between(pm.getHanTra(), ngayTra) : 0;
        BigDecimal phat = MuonTraDAO.tinhPhat(tre, String.valueOf(cboTinhTrang.getSelectedItem()));
        txtTienPhat.setText(String.format("%,.0fđ", phat));
    }

    private void luu() {
        PhieuMuon pm = (PhieuMuon) cboPM.getSelectedItem();
        if (pm == null) { Theme.msgWarn(this, "Chọn phiếu mượn còn nợ sách."); return; }
        int sl;
        try {
            sl = Integer.parseInt(txtSLTra.getText().trim());
            if (sl < 1 || sl > pm.getConLai()) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            Theme.msgWarn(this, "Số lượng trả phải từ 1 đến " + pm.getConLai() + ".");
            return;
        }
        LocalDate ngayTra = parseDate(txtNgayTra.getText().trim());
        if (ngayTra == null) { Theme.msgWarn(this, "Ngày trả không hợp lệ (dd/MM/yyyy)."); return; }
        Object[] kq = dao.tra(pm.getMaPM(), sl, ngayTra, String.valueOf(cboTinhTrang.getSelectedItem()));
        if (kq[0] != null) { Theme.msgWarn(this, kq[0].toString()); return; }
        BigDecimal phat = (BigDecimal) kq[1];
        khoaNhap(true);
        napPhieuMo();
        loadData();
        Theme.msgInfo(this, String.format("Đã lập phiếu trả %d bản. Tiền phạt: %,.0fđ.", sl, phat));
    }

    private void huyPhieuTra() {
        PhieuTra pt = pager.getSelectedItem();
        if (pt == null) { Theme.msgInfo(this, "Chọn một phiếu trả để hủy."); return; }
        String lyDo = Theme.input(this, "Lý do hủy phiếu trả #" + pt.getMaPT() + ":", "");
        if (lyDo == null || lyDo.isBlank()) return;
        String loi = dao.huyPhieuTra(pt.getMaPT(), lyDo);
        if (loi != null) Theme.msgWarn(this, loi);
        napPhieuMo();
        loadData();
    }

    private LocalDate parseDate(String s) {
        try { return LocalDate.parse(s, FMT); } catch (Exception ignored) {}
        try { return LocalDate.parse(s); } catch (Exception ignored) {}
        return null;
    }

    private void khoaNhap(boolean khoa) {
        cboPM.setEnabled(!khoa);
        txtSLTra.setEnabled(!khoa);
        txtNgayTra.setEnabled(!khoa);
        cboTinhTrang.setEnabled(!khoa);
        btnLuu.setEnabled(!khoa);
        btnHuy.setEnabled(!khoa);
        btnThem.setEnabled(khoa);
        btnHuyPT.setEnabled(khoa);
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
        btnHuyPT = new javax.swing.JButton();
        pnlTableCard = new javax.swing.JPanel();
        scrTable = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        pnlForm = new javax.swing.JPanel();
        pnlFields = new javax.swing.JPanel();
        lblPM = new javax.swing.JLabel();
        cboPM = new javax.swing.JComboBox<>();
        lblSL = new javax.swing.JLabel();
        txtSLTra = new javax.swing.JTextField();
        lblNgayTra = new javax.swing.JLabel();
        txtNgayTra = new javax.swing.JTextField();
        lblTinhTrang = new javax.swing.JLabel();
        cboTinhTrang = new javax.swing.JComboBox<>();
        lblPhat = new javax.swing.JLabel();
        txtTienPhat = new javax.swing.JTextField();
        lblSpacer1 = new javax.swing.JLabel();
        lblSpacer2 = new javax.swing.JLabel();
        pnlFormBtns = new javax.swing.JPanel();
        btnLuu = new javax.swing.JButton();
        btnHuy = new javax.swing.JButton();

        setOpaque(false);
        setLayout(new java.awt.BorderLayout(0, 10));

        pnlHeader.setOpaque(false);
        pnlHeader.setLayout(new java.awt.GridLayout(2, 1));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTitle.setText("Quản lý phiếu trả");
        pnlHeader.add(lblTitle);

        lblSub.setText("Lập & quản lý phiếu trả sách");
        pnlHeader.add(lblSub);

        add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlCenter.setOpaque(false);
        pnlCenter.setLayout(new java.awt.BorderLayout(0, 8));

        pnlToolbar.setOpaque(false);
        pnlToolbar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));

        txtTim.setColumns(18);
        pnlToolbar.add(txtTim);

        btnTim.setText("Tìm kiếm");
        pnlToolbar.add(btnTim);

        btnLamMoi.setText("Làm mới");
        pnlToolbar.add(btnLamMoi);

        btnThem.setText("+ Lập phiếu trả");
        pnlToolbar.add(btnThem);

        btnHuyPT.setText("Hủy phiếu trả");
        pnlToolbar.add(btnHuyPT);

        pnlCenter.add(pnlToolbar, java.awt.BorderLayout.NORTH);

        pnlTableCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlTableCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        pnlTableCard.setLayout(new java.awt.BorderLayout());

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "STT", "Mã PT", "Mã PM", "Độc giả", "Tên sách", "SL trả", "Ngày trả", "Tình trạng", "Tiền phạt", "Trạng thái"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, false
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
        pnlFields.setLayout(new java.awt.GridLayout(3, 4, 8, 6));

        lblPM.setText("Phiếu mượn đang mở (*):");
        pnlFields.add(lblPM);
        pnlFields.add(cboPM);

        lblSL.setText("SL trả (*):");
        pnlFields.add(lblSL);
        pnlFields.add(txtSLTra);

        lblNgayTra.setText("Ngày trả (dd/MM/yyyy):");
        pnlFields.add(lblNgayTra);
        pnlFields.add(txtNgayTra);

        lblTinhTrang.setText("Tình trạng sách:");
        pnlFields.add(lblTinhTrang);

        cboTinhTrang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tốt", "Hư hỏng", "Mất sách" }));
        pnlFields.add(cboTinhTrang);

        lblPhat.setText("Dự tính phạt:");
        pnlFields.add(lblPhat);

        txtTienPhat.setEditable(false);
        pnlFields.add(txtTienPhat);
        pnlFields.add(lblSpacer1);
        pnlFields.add(lblSpacer2);

        pnlForm.add(pnlFields, java.awt.BorderLayout.CENTER);

        pnlFormBtns.setOpaque(false);
        pnlFormBtns.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnLuu.setText("Xác nhận trả");
        pnlFormBtns.add(btnLuu);

        btnHuy.setText("Hủy");
        pnlFormBtns.add(btnHuy);

        pnlForm.add(pnlFormBtns, java.awt.BorderLayout.SOUTH);

        add(pnlForm, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHuy;
    private javax.swing.JButton btnHuyPT;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnLuu;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTim;
    private javax.swing.JComboBox<PhieuMuon> cboPM;
    private javax.swing.JComboBox<String> cboTinhTrang;
    private javax.swing.JLabel lblNgayTra;
    private javax.swing.JLabel lblPM;
    private javax.swing.JLabel lblPhat;
    private javax.swing.JLabel lblSL;
    private javax.swing.JLabel lblSpacer1;
    private javax.swing.JLabel lblSpacer2;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTinhTrang;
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
    private javax.swing.JTextField txtNgayTra;
    private javax.swing.JTextField txtSLTra;
    private javax.swing.JTextField txtTienPhat;
    private javax.swing.JTextField txtTim;
    // End of variables declaration//GEN-END:variables
}
