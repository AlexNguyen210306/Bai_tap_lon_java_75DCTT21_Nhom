package app.ui.reader;

import app.dao.DocGiaDAO;
import app.dao.ViPhamDAO;
import app.model.DocGia;
import app.ui.ReaderFrame;
import app.ui.Theme;
import app.util.Session;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.table.DefaultTableModel;

public class ReaderThongTinPanel extends javax.swing.JPanel {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final ReaderFrame parent;
    private final DocGiaDAO dgDAO = new DocGiaDAO();
    private final ViPhamDAO vpDAO = new ViPhamDAO();

    public ReaderThongTinPanel(ReaderFrame parent) {
        this.parent = parent;
        initComponents();
        lblTitle.setForeground(Theme.PRIMARY);
        lblSub.setForeground(Theme.MUTED);
        Theme.styleTable(table);

        btnLuu.addActionListener(e -> luu());
        btnHuy.addActionListener(e -> napThongTin());

        napThongTin();
    }

    private void napThongTin() {
        try {
            DocGia dg = dgDAO.layTheoMa(Session.getMaDG());
            if (dg == null) return;
            Session.setHoSoDocGia(dg);
            int phieuMo = dgDAO.demPhieuMo(dg.getMaDG());
            BigDecimal noPhat = vpDAO.tongNo(dg.getMaDG());

            DefaultTableModel model = (DefaultTableModel) table.getModel();
            model.setRowCount(0);
            model.addRow(new Object[]{"Mã độc giả", dg.getMaDG()});
            model.addRow(new Object[]{"Họ tên", dg.getHoTen()});
            model.addRow(new Object[]{"Ngày sinh", dg.getNgaySinh() == null ? "Chưa cập nhật" : dg.getNgaySinh().format(FMT)});
            model.addRow(new Object[]{"Giới tính", dg.getGioiTinh()});
            model.addRow(new Object[]{"Số điện thoại", dg.getSoDienThoai()});
            model.addRow(new Object[]{"Email", dg.getEmail()});
            model.addRow(new Object[]{"Địa chỉ", dg.getDiaChi()});
            model.addRow(new Object[]{"Trạng thái thẻ", dg.getTrangThai()});
            model.addRow(new Object[]{"Phiếu mượn đang mở", phieuMo});
            model.addRow(new Object[]{"Tiền phạt chưa nộp", String.format("%,.0fđ", noPhat)});

            txtHoTen.setText(dg.getHoTen());
            txtNgaySinh.setText(dg.getNgaySinh() == null ? "" : dg.getNgaySinh().format(FMT));
            if (!dg.getGioiTinh().isEmpty()) cboGioiTinh.setSelectedItem(dg.getGioiTinh());
            txtSDT.setText(dg.getSoDienThoai());
            txtEmail.setText(dg.getEmail());
            txtDiaChi.setText(dg.getDiaChi());

            lblSub.setText(noPhat.compareTo(BigDecimal.ZERO) > 0
                    ? String.format("Bạn còn %,.0fđ tiền phạt chưa nộp.", noPhat)
                    : "Thông tin đọc trực tiếp từ MySQL.");
        } catch (SQLException e) {
            Theme.msgError(this, e.getMessage());
        }
    }

    private void luu() {
        LocalDate ns = null;
        if (!txtNgaySinh.getText().trim().isEmpty()) {
            try { ns = LocalDate.parse(txtNgaySinh.getText().trim(), FMT); }
            catch (Exception e1) {
                try { ns = LocalDate.parse(txtNgaySinh.getText().trim()); }
                catch (Exception e2) { Theme.msgWarn(this, "Ngày sinh không hợp lệ (dd/MM/yyyy)."); return; }
            }
        }
        DocGia dg = new DocGia(Session.getMaDG(), txtHoTen.getText(), ns,
                String.valueOf(cboGioiTinh.getSelectedItem()), txtDiaChi.getText(),
                txtSDT.getText(), txtEmail.getText(), "Đang hoạt động");
        String loi = dgDAO.capNhatHoSo(dg);
        if (loi != null) { Theme.msgWarn(this, loi); return; }
        Session.setHoSoDocGia(dg);
        parent.refreshUserHeader();
        parent.showFeedback("Đã lưu thông tin cá nhân vào CSDL.");
        napThongTin();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSub = new javax.swing.JLabel();
        pnlTableCard = new javax.swing.JPanel();
        scrTable = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        pnlForm = new javax.swing.JPanel();
        pnlFields = new javax.swing.JPanel();
        lblHoTen = new javax.swing.JLabel();
        txtHoTen = new javax.swing.JTextField();
        lblNS = new javax.swing.JLabel();
        txtNgaySinh = new javax.swing.JTextField();
        lblGT = new javax.swing.JLabel();
        cboGioiTinh = new javax.swing.JComboBox<>();
        lblSDT = new javax.swing.JLabel();
        txtSDT = new javax.swing.JTextField();
        lblEmail = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        lblDiaChi = new javax.swing.JLabel();
        txtDiaChi = new javax.swing.JTextField();
        pnlBtns = new javax.swing.JPanel();
        btnHuy = new javax.swing.JButton();
        btnLuu = new javax.swing.JButton();

        setOpaque(false);
        setLayout(new java.awt.BorderLayout(0, 10));

        pnlHeader.setOpaque(false);
        pnlHeader.setLayout(new java.awt.GridLayout(2, 1));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTitle.setText("Thông tin độc giả");
        pnlHeader.add(lblTitle);

        lblSub.setText(" ");
        pnlHeader.add(lblSub);

        add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlTableCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlTableCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        pnlTableCard.setLayout(new java.awt.BorderLayout());

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Thông tin", "Giá trị"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrTable.setViewportView(table);

        pnlTableCard.add(scrTable, java.awt.BorderLayout.CENTER);

        add(pnlTableCard, java.awt.BorderLayout.CENTER);

        pnlForm.setBackground(new java.awt.Color(255, 255, 255));
        pnlForm.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        pnlForm.setLayout(new java.awt.BorderLayout(0, 8));

        pnlFields.setOpaque(false);
        pnlFields.setLayout(new java.awt.GridLayout(2, 6, 8, 6));

        lblHoTen.setText("Họ tên (*):");
        pnlFields.add(lblHoTen);
        pnlFields.add(txtHoTen);

        lblNS.setText("Ngày sinh (dd/MM/yyyy):");
        pnlFields.add(lblNS);
        pnlFields.add(txtNgaySinh);

        lblGT.setText("Giới tính:");
        pnlFields.add(lblGT);

        cboGioiTinh.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Nam", "Nữ", "Khác" }));
        pnlFields.add(cboGioiTinh);

        lblSDT.setText("SĐT (*):");
        pnlFields.add(lblSDT);
        pnlFields.add(txtSDT);

        lblEmail.setText("Email (*):");
        pnlFields.add(lblEmail);
        pnlFields.add(txtEmail);

        lblDiaChi.setText("Địa chỉ:");
        pnlFields.add(lblDiaChi);
        pnlFields.add(txtDiaChi);

        pnlForm.add(pnlFields, java.awt.BorderLayout.CENTER);

        pnlBtns.setOpaque(false);
        pnlBtns.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnHuy.setText("Tải lại");
        pnlBtns.add(btnHuy);

        btnLuu.setText("Lưu thông tin");
        pnlBtns.add(btnLuu);

        pnlForm.add(pnlBtns, java.awt.BorderLayout.SOUTH);

        add(pnlForm, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHuy;
    private javax.swing.JButton btnLuu;
    private javax.swing.JComboBox<String> cboGioiTinh;
    private javax.swing.JLabel lblDiaChi;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblGT;
    private javax.swing.JLabel lblHoTen;
    private javax.swing.JLabel lblNS;
    private javax.swing.JLabel lblSDT;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlBtns;
    private javax.swing.JPanel pnlFields;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlTableCard;
    private javax.swing.JScrollPane scrTable;
    private javax.swing.JTable table;
    private javax.swing.JTextField txtDiaChi;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtHoTen;
    private javax.swing.JTextField txtNgaySinh;
    private javax.swing.JTextField txtSDT;
    // End of variables declaration//GEN-END:variables
}
