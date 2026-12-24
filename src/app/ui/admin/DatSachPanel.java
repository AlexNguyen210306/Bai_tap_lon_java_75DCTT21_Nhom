package app.ui.admin;

import app.dao.DatSachDAO;
import app.model.DatSach;
import app.ui.PhanTrangPanel;
import app.ui.Theme;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

public class DatSachPanel extends javax.swing.JPanel {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final DatSachDAO dao = new DatSachDAO();
    private final Set<Integer> selectedIds = new HashSet<>();
    private final PhanTrangPanel<DatSach> pager;

    public DatSachPanel() {
        initComponents();
        lblTitle.setForeground(Theme.PRIMARY);
        lblSub.setForeground(Theme.MUTED);
        Theme.styleTable(table);
        table.setDefaultRenderer(Boolean.class, table.getDefaultRenderer(Boolean.class));
        table.getColumnModel().getColumn(0).setMaxWidth(50);

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        pager = new PhanTrangPanel<>(table, model, (d, stt) -> new Object[]{
                selectedIds.contains(d.getMaDat()), d.getMaDat(), d.getDocGia(), d.getSdt(),
                d.getTenSach(), d.getSoLuong(), d.getNgayDat().format(FMT),
                d.getNgayHen().format(FMT), d.getKhaDung(), d.getTrangThai()});
        pnlTableCard.add(pager, BorderLayout.SOUTH);

        model.addTableModelListener(e -> {
            if (e.getColumn() == 0 && e.getFirstRow() >= 0 && e.getFirstRow() < model.getRowCount()) {
                int ma = Integer.parseInt(model.getValueAt(e.getFirstRow(), 1).toString());
                boolean checked = Boolean.TRUE.equals(model.getValueAt(e.getFirstRow(), 0));
                if (checked) selectedIds.add(ma);
                else selectedIds.remove(ma);
            }
        });

        btnTim.addActionListener(e -> loadData());
        txtTim.addActionListener(e -> loadData());
        cboLoc.addActionListener(e -> loadData());
        btnLamMoi.addActionListener(e -> { txtTim.setText(""); cboLoc.setSelectedIndex(0); loadData(); });
        btnChonTatCa.addActionListener(e -> toggleSelectAll());
        btnDuyet.addActionListener(e -> xuLyHangLoat("duyet"));
        btnTuChoi.addActionListener(e -> xuLyHangLoat("tuchoi"));
        btnNhan.addActionListener(e -> xuLyHangLoat("nhan"));
        btnSua.addActionListener(e -> suaYeuCau());

        dao.capNhatHetHan();
        loadData();
    }

    public void loadData() {
        try {
            var ds = dao.danhSach(txtTim.getText(), String.valueOf(cboLoc.getSelectedItem()));
            pager.setData(ds);
            lblSub.setText("Tổng " + ds.size() + " yêu cầu · Giữ chỗ chỉ tính từ trạng thái Đã duyệt");
        } catch (SQLException e) {
            Theme.msgError(this, e.getMessage());
        }
    }

    private void toggleSelectAll() {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        if (model.getRowCount() == 0) return;
        boolean allChecked = true;
        for (int i = 0; i < model.getRowCount(); i++) {
            if (!Boolean.TRUE.equals(model.getValueAt(i, 0))) { allChecked = false; break; }
        }
        boolean next = !allChecked;
        for (int i = 0; i < model.getRowCount(); i++) model.setValueAt(next, i, 0);
        btnChonTatCa.setText(next ? "☐ Bỏ chọn" : "☑ Chọn tất cả");
    }

    private List<Integer> layDanhSachChon() {
        List<Integer> ids = new ArrayList<>(selectedIds);
        if (ids.isEmpty() && pager.getSelectedItem() != null) {
            ids.add(pager.getSelectedItem().getMaDat());
        }
        return ids;
    }

    private void xuLyHangLoat(String loai) {
        List<Integer> ids = layDanhSachChon();
        if (ids.isEmpty()) { Theme.msgInfo(this, "Vui lòng chọn ít nhất một yêu cầu đặt sách."); return; }

        String lyDo = null;
        if ("tuchoi".equals(loai)) {
            lyDo = Theme.input(this, "Nhập lý do từ chối cho " + ids.size() + " yêu cầu (bắt buộc):", "");
            if (lyDo == null || lyDo.isBlank()) return;
        } else if (!Theme.confirm(this, ("duyet".equals(loai) ? "Xác nhận DUYỆT " : "Xác nhận NHẬN SÁCH cho ")
                + ids.size() + " yêu cầu?")) {
            return;
        }

        int ok = 0;
        List<String> errors = new ArrayList<>();
        for (int ma : ids) {
            String loi = switch (loai) {
                case "duyet" -> dao.duyet(ma);
                case "tuchoi" -> dao.tuChoi(ma, lyDo);
                default -> dao.nhanSach(ma);
            };
            if (loi == null) { ok++; selectedIds.remove(ma); }
            else errors.add("#" + ma + ": " + loi);
        }
        String msg = "Thành công: " + ok + " / " + ids.size();
        if (!errors.isEmpty()) msg += "\n\nLỗi:\n" + String.join("\n", errors);
        if (errors.isEmpty()) Theme.msgInfo(this, msg);
        else Theme.msgWarn(this, msg);
        loadData();
    }

    private void suaYeuCau() {
        DatSach d = pager.getSelectedItem();
        if (d == null) { Theme.msgInfo(this, "Chọn một yêu cầu để sửa."); return; }
        if (!"Chờ duyệt".equals(d.getTrangThai())) { Theme.msgWarn(this, "Chỉ sửa được yêu cầu Chờ duyệt."); return; }
        JTextField fSDT = Theme.textField(); fSDT.setText(d.getSdt());
        JTextField fHen = Theme.textField(); fHen.setText(d.getNgayHen().format(FMT));
        JSpinner spSL = new JSpinner(new SpinnerNumberModel(d.getSoLuong(), 1, 100, 1));
        JPanel p = new JPanel(new GridLayout(3, 2, 8, 8));
        p.add(new JLabel("Số điện thoại:")); p.add(fSDT);
        p.add(new JLabel("Ngày hẹn (dd/MM/yyyy):")); p.add(fHen);
        p.add(new JLabel("Số lượng:")); p.add(spSL);
        if (JOptionPane.showConfirmDialog(this, p, "Sửa yêu cầu #" + d.getMaDat(),
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            LocalDate hen = LocalDate.parse(fHen.getText().trim(), FMT);
            String loi = dao.suaYeuCau(d.getMaDat(), fSDT.getText(), hen, (Integer) spSL.getValue());
            if (loi != null) Theme.msgWarn(this, loi);
            loadData();
        } catch (Exception e) {
            Theme.msgWarn(this, "Ngày hẹn không hợp lệ (dd/MM/yyyy).");
        }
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
        btnChonTatCa = new javax.swing.JButton();
        btnDuyet = new javax.swing.JButton();
        btnTuChoi = new javax.swing.JButton();
        btnNhan = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        pnlTableCard = new javax.swing.JPanel();
        scrTable = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();

        setOpaque(false);
        setLayout(new java.awt.BorderLayout(0, 10));

        pnlHeader.setOpaque(false);
        pnlHeader.setLayout(new java.awt.GridLayout(2, 1));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTitle.setText("Quản lý đặt sách");
        pnlHeader.add(lblTitle);

        lblSub.setText("Duyệt yêu cầu đặt trước sách từ độc giả");
        pnlHeader.add(lblSub);

        add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlCenter.setOpaque(false);
        pnlCenter.setLayout(new java.awt.BorderLayout(0, 8));

        pnlToolbar.setOpaque(false);
        pnlToolbar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 0));

        txtTim.setColumns(14);
        pnlToolbar.add(txtTim);

        cboLoc.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Chờ duyệt", "Đã duyệt", "Đã nhận sách", "Từ chối", "Đã hủy", "Hết hạn" }));
        pnlToolbar.add(cboLoc);

        btnTim.setText("Tìm");
        pnlToolbar.add(btnTim);

        btnChonTatCa.setText("☑ Chọn tất cả");
        pnlToolbar.add(btnChonTatCa);

        btnDuyet.setText("Duyệt");
        pnlToolbar.add(btnDuyet);

        btnTuChoi.setText("Từ chối");
        pnlToolbar.add(btnTuChoi);

        btnNhan.setText("Nhận sách");
        pnlToolbar.add(btnNhan);

        btnSua.setText("Sửa");
        pnlToolbar.add(btnSua);

        btnLamMoi.setText("Làm mới");
        pnlToolbar.add(btnLamMoi);

        pnlCenter.add(pnlToolbar, java.awt.BorderLayout.NORTH);

        pnlTableCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlTableCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        pnlTableCard.setLayout(new java.awt.BorderLayout());

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Chọn", "Mã đặt", "Độc giả", "SĐT", "Tên sách", "SL", "Ngày đặt", "Ngày hẹn", "Khả dụng", "Trạng thái"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Boolean.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class
            };
            boolean[] canEdit = new boolean [] {
                true, false, false, false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrTable.setViewportView(table);

        pnlTableCard.add(scrTable, java.awt.BorderLayout.CENTER);

        pnlCenter.add(pnlTableCard, java.awt.BorderLayout.CENTER);

        add(pnlCenter, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnChonTatCa;
    private javax.swing.JButton btnDuyet;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnNhan;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnTim;
    private javax.swing.JButton btnTuChoi;
    private javax.swing.JComboBox<String> cboLoc;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlCenter;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlTableCard;
    private javax.swing.JPanel pnlToolbar;
    private javax.swing.JScrollPane scrTable;
    private javax.swing.JTable table;
    private javax.swing.JTextField txtTim;
    // End of variables declaration//GEN-END:variables
}
