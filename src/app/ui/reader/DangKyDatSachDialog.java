package app.ui.reader;

import app.dao.DatSachDAO;
import app.model.GioSach;
import app.ui.Theme;
import app.util.Session;
import app.util.Validation;
import java.awt.Frame;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class DangKyDatSachDialog extends javax.swing.JDialog {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private boolean confirmed;

    public DangKyDatSachDialog(Frame owner, List<GioSach> items) {
        super(owner, true);
        initComponents();
        setLocationRelativeTo(owner);
        lblTitle.setForeground(Theme.PRIMARY);
        lblSub.setForeground(Theme.MUTED);
        lblMsg.setForeground(Theme.MUTED);
        Theme.styleTable(table);

        int tongBan = items.stream().mapToInt(GioSach::getSoLuong).sum();
        lblSub.setText("Độc giả: " + Session.getHoTen() + " · " + items.size()
                + " đầu sách (" + tongBan + " bản)");

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        for (GioSach g : items) model.addRow(new Object[]{g.getTenSach(), g.getTacGia(), g.getSoLuong()});

        txtSDT.setText(Session.getHoSoDocGia() == null ? "" : Session.getHoSoDocGia().getSoDienThoai());
        txtHen.setText(LocalDate.now().plusDays(2).format(FMT));

        btnHuy.addActionListener(e -> dispose());
        btnOK.addActionListener(e -> {
            String sdt = txtSDT.getText().trim();
            if (!Validation.soDienThoai(sdt)) {
                lblMsg.setForeground(Theme.DANGER);
                lblMsg.setText("Số điện thoại phải gồm 9 - 11 chữ số.");
                return;
            }
            LocalDate hen;
            try {
                hen = LocalDate.parse(txtHen.getText().trim(), FMT);
            } catch (Exception ex) {
                lblMsg.setForeground(Theme.DANGER);
                lblMsg.setText("Ngày hẹn phải theo định dạng dd/MM/yyyy.");
                return;
            }
            String loi = new DatSachDAO().datTuGio(Session.getMaDG(), sdt, hen);
            if (loi != null) {
                lblMsg.setForeground(Theme.DANGER);
                lblMsg.setText(loi);
                return;
            }
            confirmed = true;
            Theme.msgInfo(this, "Đã gửi yêu cầu đặt sách thành công!\nNgày hẹn nhận: " + hen.format(FMT));
            dispose();
        });
    }

    public boolean isConfirmed() { return confirmed; }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlRoot = new javax.swing.JPanel();
        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSub = new javax.swing.JLabel();
        scrTable = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        pnlForm = new javax.swing.JPanel();
        pnlFields = new javax.swing.JPanel();
        lblSDT = new javax.swing.JLabel();
        txtSDT = new javax.swing.JTextField();
        lblHen = new javax.swing.JLabel();
        txtHen = new javax.swing.JTextField();
        lblMsg = new javax.swing.JLabel();
        pnlBtns = new javax.swing.JPanel();
        btnHuy = new javax.swing.JButton();
        btnOK = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Đăng ký đặt sách từ giỏ");
        setModal(true);
        setPreferredSize(new java.awt.Dimension(540, 480));

        pnlRoot.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        pnlRoot.setLayout(new java.awt.BorderLayout(0, 10));

        pnlHeader.setOpaque(false);
        pnlHeader.setLayout(new java.awt.GridLayout(2, 1));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTitle.setText("Đăng ký đặt sách");
        pnlHeader.add(lblTitle);

        lblSub.setText(" ");
        pnlHeader.add(lblSub);

        pnlRoot.add(pnlHeader, java.awt.BorderLayout.NORTH);

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Tên sách", "Tác giả", "Số lượng"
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

        pnlForm.setBackground(new java.awt.Color(255, 255, 255));
        pnlForm.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        pnlForm.setLayout(new java.awt.BorderLayout(0, 8));

        pnlFields.setOpaque(false);
        pnlFields.setLayout(new java.awt.GridLayout(2, 2, 8, 6));

        lblSDT.setText("Số điện thoại (*):");
        pnlFields.add(lblSDT);
        pnlFields.add(txtSDT);

        lblHen.setText("Ngày hẹn (dd/MM/yyyy) (*):");
        pnlFields.add(lblHen);
        pnlFields.add(txtHen);

        pnlForm.add(pnlFields, java.awt.BorderLayout.NORTH);

        lblMsg.setText("Ngày hẹn nhận trong vòng 14 ngày.");
        pnlForm.add(lblMsg, java.awt.BorderLayout.CENTER);

        pnlBtns.setOpaque(false);
        pnlBtns.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnHuy.setText("Đóng");
        pnlBtns.add(btnHuy);

        btnOK.setText("Xác nhận đặt sách");
        pnlBtns.add(btnOK);

        pnlForm.add(pnlBtns, java.awt.BorderLayout.SOUTH);

        pnlRoot.add(pnlForm, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlRoot, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHuy;
    private javax.swing.JButton btnOK;
    private javax.swing.JLabel lblHen;
    private javax.swing.JLabel lblMsg;
    private javax.swing.JLabel lblSDT;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlBtns;
    private javax.swing.JPanel pnlFields;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlRoot;
    private javax.swing.JScrollPane scrTable;
    private javax.swing.JTable table;
    private javax.swing.JTextField txtHen;
    private javax.swing.JTextField txtSDT;
    // End of variables declaration//GEN-END:variables
}
