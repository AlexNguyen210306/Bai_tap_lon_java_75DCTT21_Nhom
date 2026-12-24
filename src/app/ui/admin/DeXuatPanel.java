package app.ui.admin;

import app.dao.DeXuatDAO;
import app.model.DeXuat;
import app.ui.PhanTrangPanel;
import app.ui.Theme;
import java.awt.BorderLayout;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class DeXuatPanel extends javax.swing.JPanel {
    private final DeXuatDAO dao = new DeXuatDAO();
    private final PhanTrangPanel<DeXuat> pager;
    private DeXuat selected;

    public DeXuatPanel() {
        initComponents();
        lblTitle.setForeground(Theme.PRIMARY);
        lblSub.setForeground(Theme.MUTED);
        Theme.styleTable(table);

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        pager = new PhanTrangPanel<>(table, model, (d, stt) -> new Object[]{
                stt, d.getMaDX(), d.getTenSachDX(), d.getNguoiDeXuat(),
                d.getTacGiaSach(), d.getTrangThai(), d.getLyDoTuChoi()});
        pnlTableCard.add(pager, BorderLayout.SOUTH);

        btnTim.addActionListener(e -> loadData());
        txtTim.addActionListener(e -> loadData());
        cboLoc.addActionListener(e -> loadData());
        btnLamMoi.addActionListener(e -> { txtTim.setText(""); cboLoc.setSelectedIndex(0); loadData(); });
        btnChapNhan.addActionListener(e -> chapNhan());
        btnTuChoi.addActionListener(e -> tuChoi());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) hienThiChon();
        });

        loadData();
    }

    public void loadData() {
        try {
            var ds = dao.danhSach(txtTim.getText(), String.valueOf(cboLoc.getSelectedItem()));
            pager.setData(ds);
            lblSub.setText("Tổng " + ds.size() + " đề xuất");
        } catch (SQLException e) {
            Theme.msgError(this, e.getMessage());
        }
    }

    private void hienThiChon() {
        selected = pager.getSelectedItem();
        if (selected == null) return;
        txtMa.setText("#" + selected.getMaDX());
        txtNguoi.setText(selected.getNguoiDeXuat());
        txtTen.setText(selected.getTenSachDX());
        txtTacGia.setText(selected.getTacGiaSach());
        txtLyDoDX.setText(selected.getLyDoDX());
        txtLyDoTC.setText(selected.getLyDoTuChoi());
    }

    private void chapNhan() {
        if (selected == null) { Theme.msgInfo(this, "Chọn một đề xuất để chấp nhận."); return; }
        if (!"Chờ xử lý".equals(selected.getTrangThai())) { Theme.msgInfo(this, "Đề xuất này đã được xử lý."); return; }
        int choice = JOptionPane.showConfirmDialog(this,
                "Tạo luôn đầu sách trong kho từ đề xuất \"" + selected.getTenSachDX() + "\"?",
                "Duyệt đề xuất", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.CANCEL_OPTION || choice == JOptionPane.CLOSED_OPTION) return;
        String loi;
        if (choice == JOptionPane.YES_OPTION) {
            TaoSachDialog dlg = new TaoSachDialog(SwingUtilities.getWindowAncestor(this), selected.getTenSachDX());
            dlg.setVisible(true);
            if (!dlg.isConfirmed()) return;
            loi = dao.duyet(selected.getMaDX(), true, null, true,
                    dlg.getMaTL(), dlg.getMaTG(), dlg.getMaNXB(), dlg.getNamXB(), dlg.getSoLuong());
        } else {
            loi = dao.duyet(selected.getMaDX(), true, null, false, null, null, null, null, null);
        }
        if (loi != null) Theme.msgWarn(this, loi);
        else Theme.msgInfo(this, "Đã chấp nhận đề xuất #" + selected.getMaDX());
        loadData();
    }

    private void tuChoi() {
        if (selected == null) { Theme.msgInfo(this, "Chọn một đề xuất để từ chối."); return; }
        if (!"Chờ xử lý".equals(selected.getTrangThai())) { Theme.msgInfo(this, "Đề xuất này đã được xử lý."); return; }
        String lyDo = txtLyDoTC.getText().trim();
        if (lyDo.isEmpty()) lyDo = Theme.input(this, "Nhập lý do từ chối (bắt buộc):", "");
        if (lyDo == null || lyDo.isBlank()) return;
        String loi = dao.duyet(selected.getMaDX(), false, lyDo, false, null, null, null, null, null);
        if (loi != null) Theme.msgWarn(this, loi);
        else Theme.msgInfo(this, "Đã từ chối đề xuất #" + selected.getMaDX());
        loadData();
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
        btnChapNhan = new javax.swing.JButton();
        btnTuChoi = new javax.swing.JButton();
        pnlTableCard = new javax.swing.JPanel();
        scrTable = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        pnlForm = new javax.swing.JPanel();
        lblMa = new javax.swing.JLabel();
        txtMa = new javax.swing.JTextField();
        lblNguoi = new javax.swing.JLabel();
        txtNguoi = new javax.swing.JTextField();
        lblTG = new javax.swing.JLabel();
        txtTacGia = new javax.swing.JTextField();
        lblTen = new javax.swing.JLabel();
        txtTen = new javax.swing.JTextField();
        lblLyDoDX = new javax.swing.JLabel();
        txtLyDoDX = new javax.swing.JTextField();
        lblLyDoTC = new javax.swing.JLabel();
        txtLyDoTC = new javax.swing.JTextField();

        setOpaque(false);
        setLayout(new java.awt.BorderLayout(0, 10));

        pnlHeader.setOpaque(false);
        pnlHeader.setLayout(new java.awt.GridLayout(2, 1));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTitle.setText("Quản lý đề xuất sách");
        pnlHeader.add(lblTitle);

        lblSub.setText("Duyệt đề xuất bổ sung sách từ độc giả");
        pnlHeader.add(lblSub);

        add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlCenter.setOpaque(false);
        pnlCenter.setLayout(new java.awt.BorderLayout(0, 8));

        pnlToolbar.setOpaque(false);
        pnlToolbar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));

        txtTim.setColumns(16);
        pnlToolbar.add(txtTim);

        cboLoc.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Chờ xử lý", "Chấp nhận", "Từ chối", "Đã hủy" }));
        pnlToolbar.add(cboLoc);

        btnTim.setText("Tìm kiếm");
        pnlToolbar.add(btnTim);

        btnLamMoi.setText("Làm mới");
        pnlToolbar.add(btnLamMoi);

        btnChapNhan.setText("Chấp nhận");
        pnlToolbar.add(btnChapNhan);

        btnTuChoi.setText("Từ chối");
        pnlToolbar.add(btnTuChoi);

        pnlCenter.add(pnlToolbar, java.awt.BorderLayout.NORTH);

        pnlTableCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlTableCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        pnlTableCard.setLayout(new java.awt.BorderLayout());

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "STT", "Mã DX", "Tên sách đề xuất", "Người đề xuất", "Tác giả", "Trạng thái", "Lý do từ chối"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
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
        pnlForm.setLayout(new java.awt.GridLayout(2, 6, 8, 6));

        lblMa.setText("Mã DX:");
        pnlForm.add(lblMa);

        txtMa.setEditable(false);
        pnlForm.add(txtMa);

        lblNguoi.setText("Người đề xuất:");
        pnlForm.add(lblNguoi);

        txtNguoi.setEditable(false);
        pnlForm.add(txtNguoi);

        lblTG.setText("Tác giả:");
        pnlForm.add(lblTG);

        txtTacGia.setEditable(false);
        pnlForm.add(txtTacGia);

        lblTen.setText("Tên sách ĐX:");
        pnlForm.add(lblTen);

        txtTen.setEditable(false);
        pnlForm.add(txtTen);

        lblLyDoDX.setText("Lý do ĐX:");
        pnlForm.add(lblLyDoDX);

        txtLyDoDX.setEditable(false);
        pnlForm.add(txtLyDoDX);

        lblLyDoTC.setText("Lý do từ chối:");
        pnlForm.add(lblLyDoTC);
        pnlForm.add(txtLyDoTC);

        add(pnlForm, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnChapNhan;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnTim;
    private javax.swing.JButton btnTuChoi;
    private javax.swing.JComboBox<String> cboLoc;
    private javax.swing.JLabel lblLyDoDX;
    private javax.swing.JLabel lblLyDoTC;
    private javax.swing.JLabel lblMa;
    private javax.swing.JLabel lblNguoi;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTG;
    private javax.swing.JLabel lblTen;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlCenter;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlTableCard;
    private javax.swing.JPanel pnlToolbar;
    private javax.swing.JScrollPane scrTable;
    private javax.swing.JTable table;
    private javax.swing.JTextField txtLyDoDX;
    private javax.swing.JTextField txtLyDoTC;
    private javax.swing.JTextField txtMa;
    private javax.swing.JTextField txtNguoi;
    private javax.swing.JTextField txtTacGia;
    private javax.swing.JTextField txtTen;
    private javax.swing.JTextField txtTim;
    // End of variables declaration//GEN-END:variables
}
