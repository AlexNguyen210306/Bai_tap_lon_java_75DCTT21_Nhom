package app.ui.admin;

import app.dao.DocGiaDAO;
import app.model.DocGia;
import app.ui.Theme;
import java.awt.Window;
import java.sql.SQLException;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class ChonDocGiaDialog extends javax.swing.JDialog {
    private List<DocGia> ds;
    private Integer selectedMaDG;

    public ChonDocGiaDialog(Window owner) {
        super(owner, DEFAULT_MODALITY_TYPE);
        initComponents();
        setLocationRelativeTo(owner);
        lblGuide.setForeground(Theme.MUTED);
        Theme.styleTable(table);

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        try {
            ds = new DocGiaDAO().danhSachChuaCoTaiKhoan();
            for (DocGia d : ds) model.addRow(new Object[]{d.getMaDG(), d.getHoTen(), d.getSoDienThoai()});
            if (!ds.isEmpty()) table.setRowSelectionInterval(0, 0);
            else btnChon.setEnabled(false);
        } catch (SQLException e) {
            Theme.msgError(this, e.getMessage());
        }

        btnHuy.addActionListener(e -> dispose());
        btnChon.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0 && r < ds.size()) {
                selectedMaDG = ds.get(r).getMaDG();
                dispose();
            }
        });
    }

    public Integer getSelectedMaDG() { return selectedMaDG; }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlRoot = new javax.swing.JPanel();
        lblGuide = new javax.swing.JLabel();
        scrTable = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        pnlBtns = new javax.swing.JPanel();
        btnHuy = new javax.swing.JButton();
        btnChon = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Chọn hồ sơ độc giả");
        setModal(true);
        setPreferredSize(new java.awt.Dimension(480, 380));

        pnlRoot.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        pnlRoot.setLayout(new java.awt.BorderLayout(0, 8));

        lblGuide.setText("Chỉ hiện độc giả chưa có tài khoản. Chọn đúng hồ sơ:");
        pnlRoot.add(lblGuide, java.awt.BorderLayout.NORTH);

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã", "Họ tên", "SĐT"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrTable.setViewportView(table);

        pnlRoot.add(scrTable, java.awt.BorderLayout.CENTER);

        pnlBtns.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnHuy.setText("Hủy");
        pnlBtns.add(btnHuy);

        btnChon.setText("Chọn hồ sơ");
        pnlBtns.add(btnChon);

        pnlRoot.add(pnlBtns, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlRoot, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnChon;
    private javax.swing.JButton btnHuy;
    private javax.swing.JLabel lblGuide;
    private javax.swing.JPanel pnlBtns;
    private javax.swing.JPanel pnlRoot;
    private javax.swing.JScrollPane scrTable;
    private javax.swing.JTable table;
    // End of variables declaration//GEN-END:variables
}
