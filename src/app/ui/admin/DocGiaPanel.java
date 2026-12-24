package app.ui.admin;

import app.dao.DocGiaDAO;
import app.model.DocGia;
import app.ui.PhanTrangPanel;
import app.ui.Theme;
import java.awt.BorderLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.table.DefaultTableModel;

public class DocGiaPanel extends javax.swing.JPanel {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final DocGiaDAO dao = new DocGiaDAO();
    private final PhanTrangPanel<DocGia> pager;
    private boolean dangSua;
    private Integer maDangSua;

    public DocGiaPanel() {
        initComponents();
        lblTitle.setForeground(Theme.PRIMARY);
        lblSub.setForeground(Theme.MUTED);
        Theme.styleTable(table);

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        pager = new PhanTrangPanel<>(table, model, (d, stt) -> new Object[]{
                stt, d.getMaDG(), d.getHoTen(),
                d.getNgaySinh() == null ? "" : d.getNgaySinh().format(FMT),
                d.getGioiTinh(), d.getSoDienThoai(), d.getTaiKhoan(),
                String.format("%,.0fđ", d.getNoPhat()), d.getTrangThai()});
        pnlTableCard.add(pager, BorderLayout.SOUTH);

        btnTim.addActionListener(e -> loadData());
        txtTim.addActionListener(e -> loadData());
        btnLamMoi.addActionListener(e -> { txtTim.setText(""); loadData(); });
        btnThem.addActionListener(e -> batDauThem());
        btnSua.addActionListener(e -> batDauSua());
        btnXoa.addActionListener(e -> xoa());
        btnLuu.addActionListener(e -> luu());
        btnHuy.addActionListener(e -> ketThucNhap());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) hienThiChon();
        });

        khoaNhap(true);
        loadData();
    }

    public void loadData() {
        try {
            var ds = dao.danhSach(txtTim.getText(), null);
            pager.setData(ds);
            lblSub.setText("Tổng " + ds.size() + " độc giả");
        } catch (SQLException e) {
            Theme.msgError(this, e.getMessage());
        }
    }

    private void hienThiChon() {
        DocGia d = pager.getSelectedItem();
        if (d == null) return;
        maDangSua = d.getMaDG();
        txtMa.setText(String.valueOf(d.getMaDG()));
        txtHoTen.setText(d.getHoTen());
        txtNgaySinh.setText(d.getNgaySinh() == null ? "" : d.getNgaySinh().format(FMT));
        cboGioiTinh.setSelectedItem(d.getGioiTinh().isEmpty() ? "Nam" : d.getGioiTinh());
        txtSDT.setText(d.getSoDienThoai());
        txtEmail.setText(d.getEmail());
        txtDiaChi.setText(d.getDiaChi());
        cboTT.setSelectedItem(d.getTrangThai());
    }

    private void batDauThem() {
        dangSua = false;
        maDangSua = null;
        txtMa.setText("(tự động)");
        txtHoTen.setText("");
        txtNgaySinh.setText("");
        cboGioiTinh.setSelectedItem("Nam");
        txtSDT.setText("");
        txtEmail.setText("");
        txtDiaChi.setText("");
        cboTT.setSelectedItem("Đang hoạt động");
        khoaNhap(false);
        txtHoTen.requestFocusInWindow();
    }

    private void batDauSua() {
        if (maDangSua == null) { Theme.msgInfo(this, "Chọn một độc giả để sửa."); return; }
        dangSua = true;
        khoaNhap(false);
        txtHoTen.requestFocusInWindow();
    }

    private void luu() {
        LocalDate ns = parseDate(txtNgaySinh.getText().trim());
        if (!txtNgaySinh.getText().trim().isEmpty() && ns == null) {
            Theme.msgWarn(this, "Ngày sinh không đúng định dạng (dd/MM/yyyy hoặc yyyy-MM-dd).");
            return;
        }
        String gt = String.valueOf(cboGioiTinh.getSelectedItem());
        String tt = String.valueOf(cboTT.getSelectedItem());
        String loi = dangSua && maDangSua != null
                ? dao.sua(maDangSua, txtHoTen.getText(), ns, gt, txtSDT.getText(), txtEmail.getText(), txtDiaChi.getText(), tt)
                : dao.them(txtHoTen.getText(), ns, gt, txtSDT.getText(), txtEmail.getText(), txtDiaChi.getText(), tt);
        if (loi != null) { Theme.msgWarn(this, loi); return; }
        ketThucNhap();
        loadData();
    }

    private void xoa() {
        if (maDangSua == null) { Theme.msgInfo(this, "Chọn một độc giả để xóa."); return; }
        if (!Theme.confirm(this, "Xóa hồ sơ \"" + txtHoTen.getText() + "\"?")) return;
        String loi = dao.xoa(maDangSua);
        if (loi != null) { Theme.msgWarn(this, loi); return; }
        ketThucNhap();
        loadData();
    }

    private LocalDate parseDate(String s) {
        if (s.isEmpty()) return null;
        try { return LocalDate.parse(s, FMT); } catch (Exception ignored) {}
        try { return LocalDate.parse(s); } catch (Exception ignored) {}
        return null;
    }

    private void ketThucNhap() {
        dangSua = false;
        maDangSua = null;
        txtMa.setText("");
        txtHoTen.setText("");
        txtNgaySinh.setText("");
        txtSDT.setText("");
        txtEmail.setText("");
        txtDiaChi.setText("");
        khoaNhap(true);
    }

    private void khoaNhap(boolean khoa) {
        txtHoTen.setEnabled(!khoa);
        txtNgaySinh.setEnabled(!khoa);
        cboGioiTinh.setEnabled(!khoa);
        txtSDT.setEnabled(!khoa);
        txtEmail.setEnabled(!khoa);
        txtDiaChi.setEnabled(!khoa);
        cboTT.setEnabled(!khoa);
        btnLuu.setEnabled(!khoa);
        btnHuy.setEnabled(!khoa);
        btnThem.setEnabled(khoa);
        btnSua.setEnabled(khoa);
        btnXoa.setEnabled(khoa);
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
        btnXoa = new javax.swing.JButton();
        pnlTableCard = new javax.swing.JPanel();
        scrTable = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        pnlForm = new javax.swing.JPanel();
        pnlFields = new javax.swing.JPanel();
        lblMa = new javax.swing.JLabel();
        txtMa = new javax.swing.JTextField();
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
        lblTT = new javax.swing.JLabel();
        cboTT = new javax.swing.JComboBox<>();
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
        lblTitle.setText("Quản lý độc giả");
        pnlHeader.add(lblTitle);

        lblSub.setText("Quản lý hồ sơ độc giả");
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

        btnThem.setText("+ Thêm");
        pnlToolbar.add(btnThem);

        btnSua.setText("Sửa");
        pnlToolbar.add(btnSua);

        btnXoa.setText("Xóa");
        pnlToolbar.add(btnXoa);

        pnlCenter.add(pnlToolbar, java.awt.BorderLayout.NORTH);

        pnlTableCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlTableCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        pnlTableCard.setLayout(new java.awt.BorderLayout());

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "STT", "Mã", "Họ tên", "Ngày sinh", "Giới tính", "SĐT", "Tài khoản", "Nợ phạt", "Trạng thái"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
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
        pnlFields.setLayout(new java.awt.GridLayout(3, 6, 8, 6));

        lblMa.setText("Mã ĐG:");
        pnlFields.add(lblMa);

        txtMa.setEditable(false);
        pnlFields.add(txtMa);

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

        lblSDT.setText("SĐT:");
        pnlFields.add(lblSDT);
        pnlFields.add(txtSDT);

        lblEmail.setText("Email:");
        pnlFields.add(lblEmail);
        pnlFields.add(txtEmail);

        lblDiaChi.setText("Địa chỉ:");
        pnlFields.add(lblDiaChi);
        pnlFields.add(txtDiaChi);

        lblTT.setText("Trạng thái:");
        pnlFields.add(lblTT);

        cboTT.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Đang hoạt động", "Bị khóa", "Tạm ngừng" }));
        pnlFields.add(cboTT);
        pnlFields.add(lblSpacer1);
        pnlFields.add(lblSpacer2);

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
    private javax.swing.JButton btnHuy;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnLuu;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTim;
    private javax.swing.JButton btnXoa;
    private javax.swing.JComboBox<String> cboGioiTinh;
    private javax.swing.JComboBox<String> cboTT;
    private javax.swing.JLabel lblDiaChi;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblGT;
    private javax.swing.JLabel lblHoTen;
    private javax.swing.JLabel lblMa;
    private javax.swing.JLabel lblNS;
    private javax.swing.JLabel lblSDT;
    private javax.swing.JLabel lblSpacer1;
    private javax.swing.JLabel lblSpacer2;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTT;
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
    private javax.swing.JTextField txtDiaChi;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtHoTen;
    private javax.swing.JTextField txtMa;
    private javax.swing.JTextField txtNgaySinh;
    private javax.swing.JTextField txtSDT;
    private javax.swing.JTextField txtTim;
    // End of variables declaration//GEN-END:variables
}
