package app.ui.reader;

import app.dao.DatSachDAO;
import app.model.DatSach;
import app.ui.Theme;
import app.util.Session;
import java.awt.Frame;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class LichSuDatSachDialog extends javax.swing.JDialog {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final DatSachDAO dao = new DatSachDAO();
    private List<DatSach> ds;

    public LichSuDatSachDialog(Frame owner) {
        super(owner, true);
        initComponents();
        setLocationRelativeTo(owner);
        lblTitle.setForeground(Theme.PRIMARY);
        lblInfo.setForeground(Theme.MUTED);
        Theme.styleTable(table);

        table.getSelectionModel().addListSelectionListener(e -> capNhatNut());
        btnHuyDon.addActionListener(e -> huyDon());
        btnClose.addActionListener(e -> dispose());

        loadData();
    }

    private void loadData() {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        try {
            ds = dao.cuaDocGia(Session.getMaDG());
            for (DatSach d : ds) {
                model.addRow(new Object[]{d.getMaDat(), d.getTenSach(), d.getSoLuong(),
                        d.getNgayDat().format(FMT), d.getNgayHen().format(FMT),
                        d.getTrangThai(), d.getLyDoTuChoi()});
            }
            lblInfo.setText(ds.isEmpty() ? "Bạn chưa có đơn đặt sách nào."
                    : "Tổng cộng " + ds.size() + " đơn đặt.");
        } catch (SQLException e) {
            Theme.msgError(this, e.getMessage());
        }
        capNhatNut();
    }

    private void capNhatNut() {
        int r = table.getSelectedRow();
        if (r < 0 || ds == null || r >= ds.size()) { btnHuyDon.setEnabled(false); return; }
        String tt = ds.get(r).getTrangThai();
        btnHuyDon.setEnabled("Chờ duyệt".equals(tt) || "Đã duyệt".equals(tt));
    }

    private void huyDon() {
        int r = table.getSelectedRow();
        if (r < 0 || ds == null) return;
        DatSach d = ds.get(r);
        if (!Theme.confirm(this, "Hủy yêu cầu đặt sách \"" + d.getTenSach() + "\" (#" + d.getMaDat() + ")?")) return;
        String loi = dao.huy(d.getMaDat(), "Độc giả hủy yêu cầu");
        if (loi != null) Theme.msgWarn(this, loi);
        loadData();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlRoot = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        scrTable = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        pnlSouth = new javax.swing.JPanel();
        lblInfo = new javax.swing.JLabel();
        pnlBtns = new javax.swing.JPanel();
        btnHuyDon = new javax.swing.JButton();
        btnClose = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Lịch sử & theo dõi đơn đặt sách");
        setModal(true);
        setPreferredSize(new java.awt.Dimension(800, 460));

        pnlRoot.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        pnlRoot.setLayout(new java.awt.BorderLayout(0, 10));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        lblTitle.setText("Đơn đặt sách của bạn");
        pnlRoot.add(lblTitle, java.awt.BorderLayout.NORTH);

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã đặt", "Tên sách", "SL", "Ngày đặt", "Ngày hẹn", "Trạng thái", "Ghi chú / Lý do"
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

        pnlRoot.add(scrTable, java.awt.BorderLayout.CENTER);

        pnlSouth.setOpaque(false);
        pnlSouth.setLayout(new java.awt.BorderLayout());

        lblInfo.setText(" ");
        pnlSouth.add(lblInfo, java.awt.BorderLayout.WEST);

        pnlBtns.setOpaque(false);
        pnlBtns.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnHuyDon.setText("Hủy yêu cầu đặt");
        pnlBtns.add(btnHuyDon);

        btnClose.setText("Đóng");
        pnlBtns.add(btnClose);

        pnlSouth.add(pnlBtns, java.awt.BorderLayout.EAST);

        pnlRoot.add(pnlSouth, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlRoot, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnHuyDon;
    private javax.swing.JLabel lblInfo;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlBtns;
    private javax.swing.JPanel pnlRoot;
    private javax.swing.JPanel pnlSouth;
    private javax.swing.JScrollPane scrTable;
    private javax.swing.JTable table;
    // End of variables declaration//GEN-END:variables
}
