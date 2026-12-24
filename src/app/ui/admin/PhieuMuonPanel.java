package app.ui.admin;

import app.dao.DocGiaDAO;
import app.dao.MuonTraDAO;
import app.dao.SachDAO;
import app.model.DocGia;
import app.model.PhieuMuon;
import app.model.Sach;
import app.ui.PhanTrangPanel;
import app.ui.Theme;
import java.awt.BorderLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.table.DefaultTableModel;

public class PhieuMuonPanel extends javax.swing.JPanel {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final MuonTraDAO dao = new MuonTraDAO();
    private final PhanTrangPanel<PhieuMuon> pager;
    private boolean dangGiaHan;
    private Integer maDangSua;

    public PhieuMuonPanel() {
        initComponents();
        lblTitle.setForeground(Theme.PRIMARY);
        lblSub.setForeground(Theme.MUTED);
        Theme.styleTable(table);

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        pager = new PhanTrangPanel<>(table, model, (p, stt) -> new Object[]{
                stt, p.getMaPM(), p.getDocGia(), p.getTenSach(), p.getSoLuong(),
                p.getDaTra(), p.getConLai(), p.getNgayMuon().format(FMT),
                p.getHanTra().format(FMT), p.getTrangThai()});
        pnlTableCard.add(pager, BorderLayout.SOUTH);

        btnTim.addActionListener(e -> loadData());
        txtTim.addActionListener(e -> loadData());
        cboLoc.addActionListener(e -> loadData());
        btnLamMoi.addActionListener(e -> { txtTim.setText(""); cboLoc.setSelectedIndex(0); napCombos(); loadData(); });
        btnThem.addActionListener(e -> batDauThem());
        btnGiaHan.addActionListener(e -> batDauGiaHan());
        btnHuyPhieu.addActionListener(e -> huyPhieu());
        btnLuu.addActionListener(e -> luu());
        btnHuy.addActionListener(e -> ketThucNhap());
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
            for (DocGia d : new DocGiaDAO().danhSach("", "Đang hoạt động")) cboDG.addItem(d);
            cboSach.removeAllItems();
            for (Sach s : new SachDAO().danhSach("", true)) cboSach.addItem(s);
        } catch (SQLException e) {
            Theme.msgError(this, e.getMessage());
        }
    }

    public void loadData() {
        try {
            var ds = dao.danhSachPhieuMuon(txtTim.getText(), String.valueOf(cboLoc.getSelectedItem()));
            pager.setData(ds);
            lblSub.setText("Tổng " + ds.size() + " phiếu mượn · Quá hạn suy ra từ hạn trả");
        } catch (SQLException e) {
            Theme.msgError(this, e.getMessage());
        }
    }

    private void hienThiChon() {
        PhieuMuon p = pager.getSelectedItem();
        if (p == null) return;
        maDangSua = p.getMaPM();
        txtMa.setText(String.valueOf(p.getMaPM()));
        txtSL.setText(String.valueOf(p.getSoLuong()));
        txtNgayMuon.setText(p.getNgayMuon().format(FMT));
        txtHanTra.setText(p.getHanTra().format(FMT));
    }

    private void batDauThem() {
        napCombos();
        dangGiaHan = false;
        maDangSua = null;
        txtMa.setText("(tự động)");
        txtSL.setText("1");
        txtNgayMuon.setText(LocalDate.now().format(FMT));
        txtHanTra.setText(LocalDate.now().plusDays(14).format(FMT));
        khoaNhap(false);
    }

    private void batDauGiaHan() {
        PhieuMuon p = pager.getSelectedItem();
        if (p == null) { Theme.msgInfo(this, "Chọn một phiếu mượn để gia hạn."); return; }
        if ("Đã trả đủ".equals(p.getTrangThai()) || "Đã hủy".equals(p.getTrangThai())) {
            Theme.msgWarn(this, "Phiếu đã đóng, không thể gia hạn.");
            return;
        }
        dangGiaHan = true;
        maDangSua = p.getMaPM();
        txtHanTra.setText(p.getHanTra().plusDays(7).format(FMT));
        khoaNhap(false);
        cboDG.setEnabled(false);
        cboSach.setEnabled(false);
        txtSL.setEnabled(false);
        txtNgayMuon.setEnabled(false);
    }

    private void luu() {
        LocalDate han = parseDate(txtHanTra.getText().trim());
        if (han == null) { Theme.msgWarn(this, "Hạn trả không hợp lệ (dd/MM/yyyy)."); return; }
        if (dangGiaHan && maDangSua != null) {
            String loi = dao.giaHan(maDangSua, han);
            if (loi != null) { Theme.msgWarn(this, loi); return; }
            ketThucNhap();
            loadData();
            return;
        }
        DocGia dg = (DocGia) cboDG.getSelectedItem();
        Sach s = (Sach) cboSach.getSelectedItem();
        if (dg == null || s == null) { Theme.msgWarn(this, "Chọn độc giả và sách."); return; }
        int sl;
        try {
            sl = Integer.parseInt(txtSL.getText().trim());
            if (sl < 1) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            Theme.msgWarn(this, "Số lượng phải là số nguyên dương.");
            return;
        }
        LocalDate ngayMuon = parseDate(txtNgayMuon.getText().trim());
        if (ngayMuon == null) { Theme.msgWarn(this, "Ngày mượn không hợp lệ (dd/MM/yyyy)."); return; }
        String loi = dao.muon(dg.getMaDG(), s.getMaSach(), sl, ngayMuon, han);
        if (loi != null) { Theme.msgWarn(this, loi); return; }
        ketThucNhap();
        napCombos();
        loadData();
        Theme.msgInfo(this, "Đã lập phiếu mượn.");
    }

    private void huyPhieu() {
        PhieuMuon p = pager.getSelectedItem();
        if (p == null) { Theme.msgInfo(this, "Chọn một phiếu mượn để hủy."); return; }
        String lyDo = Theme.input(this, "Lý do hủy phiếu #" + p.getMaPM() + ":", "");
        if (lyDo == null || lyDo.isBlank()) return;
        String loi = dao.huyPhieuMuon(p.getMaPM(), lyDo);
        if (loi != null) Theme.msgWarn(this, loi);
        loadData();
    }

    private LocalDate parseDate(String s) {
        try { return LocalDate.parse(s, FMT); } catch (Exception ignored) {}
        try { return LocalDate.parse(s); } catch (Exception ignored) {}
        return null;
    }

    private void ketThucNhap() {
        dangGiaHan = false;
        maDangSua = null;
        txtMa.setText("");
        txtSL.setText("");
        txtNgayMuon.setText("");
        txtHanTra.setText("");
        khoaNhap(true);
    }

    private void khoaNhap(boolean khoa) {
        cboDG.setEnabled(!khoa);
        cboSach.setEnabled(!khoa);
        txtSL.setEnabled(!khoa);
        txtNgayMuon.setEnabled(!khoa);
        txtHanTra.setEnabled(!khoa);
        btnLuu.setEnabled(!khoa);
        btnHuy.setEnabled(!khoa);
        btnThem.setEnabled(khoa);
        btnGiaHan.setEnabled(khoa);
        btnHuyPhieu.setEnabled(khoa);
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
        cboLoc = new javax.swing.JComboBox<>();
        btnTim = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        btnThem = new javax.swing.JButton();
        btnGiaHan = new javax.swing.JButton();
        btnHuyPhieu = new javax.swing.JButton();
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
        lblSL = new javax.swing.JLabel();
        txtSL = new javax.swing.JTextField();
        lblNgayMuon = new javax.swing.JLabel();
        txtNgayMuon = new javax.swing.JTextField();
        lblHanTra = new javax.swing.JLabel();
        txtHanTra = new javax.swing.JTextField();
        pnlFormBtns = new javax.swing.JPanel();
        btnLuu = new javax.swing.JButton();
        btnHuy = new javax.swing.JButton();

        setOpaque(false);
        setLayout(new java.awt.BorderLayout(0, 10));

        pnlHeader.setOpaque(false);
        pnlHeader.setLayout(new java.awt.GridLayout(2, 1));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTitle.setText("Quản lý phiếu mượn");
        pnlHeader.add(lblTitle);

        lblSub.setText("Quản lý phiếu mượn sách");
        pnlHeader.add(lblSub);

        add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlCenter.setOpaque(false);
        pnlCenter.setLayout(new java.awt.BorderLayout(0, 8));

        pnlToolbar.setOpaque(false);
        pnlToolbar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));

        txtTim.setColumns(15);
        pnlToolbar.add(txtTim);

        cboLoc.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Đang mượn", "Đã trả một phần", "Đã trả đủ", "Quá hạn", "Đã hủy" }));
        pnlToolbar.add(cboLoc);

        btnTim.setText("Tìm");
        pnlToolbar.add(btnTim);

        btnLamMoi.setText("Làm mới");
        pnlToolbar.add(btnLamMoi);

        btnThem.setText("+ Lập phiếu");
        pnlToolbar.add(btnThem);

        btnGiaHan.setText("Gia hạn");
        pnlToolbar.add(btnGiaHan);

        btnHuyPhieu.setText("Hủy phiếu");
        pnlToolbar.add(btnHuyPhieu);

        pnlCenter.add(pnlToolbar, java.awt.BorderLayout.NORTH);

        pnlTableCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlTableCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        pnlTableCard.setLayout(new java.awt.BorderLayout());

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "STT", "Mã PM", "Độc giả", "Tên sách", "SL", "Đã trả", "Còn lại", "Ngày mượn", "Hạn trả", "Trạng thái"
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
        pnlFields.setLayout(new java.awt.GridLayout(2, 6, 8, 6));

        lblMa.setText("Mã PM:");
        pnlFields.add(lblMa);

        txtMa.setEditable(false);
        pnlFields.add(txtMa);

        lblDG.setText("Độc giả (*):");
        pnlFields.add(lblDG);
        pnlFields.add(cboDG);

        lblSach.setText("Sách (*):");
        pnlFields.add(lblSach);
        pnlFields.add(cboSach);

        lblSL.setText("Số lượng:");
        pnlFields.add(lblSL);
        pnlFields.add(txtSL);

        lblNgayMuon.setText("Ngày mượn (dd/MM/yyyy):");
        pnlFields.add(lblNgayMuon);
        pnlFields.add(txtNgayMuon);

        lblHanTra.setText("Hạn trả (dd/MM/yyyy):");
        pnlFields.add(lblHanTra);
        pnlFields.add(txtHanTra);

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
    private javax.swing.JButton btnGiaHan;
    private javax.swing.JButton btnHuy;
    private javax.swing.JButton btnHuyPhieu;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnLuu;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTim;
    private javax.swing.JComboBox<DocGia> cboDG;
    private javax.swing.JComboBox<String> cboLoc;
    private javax.swing.JComboBox<Sach> cboSach;
    private javax.swing.JLabel lblDG;
    private javax.swing.JLabel lblHanTra;
    private javax.swing.JLabel lblMa;
    private javax.swing.JLabel lblNgayMuon;
    private javax.swing.JLabel lblSL;
    private javax.swing.JLabel lblSach;
    private javax.swing.JLabel lblSub;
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
    private javax.swing.JTextField txtHanTra;
    private javax.swing.JTextField txtMa;
    private javax.swing.JTextField txtNgayMuon;
    private javax.swing.JTextField txtSL;
    private javax.swing.JTextField txtTim;
    // End of variables declaration//GEN-END:variables
}
