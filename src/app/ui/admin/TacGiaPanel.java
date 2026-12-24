package app.ui.admin;

import app.dao.DanhMucDAO;
import app.model.TacGia;
import app.ui.PhanTrangPanel;
import app.ui.Theme;
import java.awt.BorderLayout;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

public class TacGiaPanel extends javax.swing.JPanel {
    private final DanhMucDAO dao = new DanhMucDAO();
    private final PhanTrangPanel<TacGia> pager;
    private boolean dangSua;
    private Integer maDangSua;

    public TacGiaPanel() {
        initComponents();
        lblTitle.setForeground(Theme.PRIMARY);
        lblSub.setForeground(Theme.MUTED);
        Theme.styleTable(table);

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        pager = new PhanTrangPanel<>(table, model,
                (t, stt) -> new Object[]{stt, t.getMaTG(), t.getTenTG(), t.getQuocTich(), t.getTieuSu()});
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
            var ds = dao.layTacGia(txtTim.getText());
            pager.setData(ds);
            lblSub.setText("Tổng " + ds.size() + " tác giả");
        } catch (SQLException e) {
            Theme.msgError(this, e.getMessage());
        }
    }

    private void hienThiChon() {
        TacGia t = pager.getSelectedItem();
        if (t == null) return;
        maDangSua = t.getMaTG();
        txtMa.setText(String.valueOf(t.getMaTG()));
        txtTen.setText(t.getTenTG());
        txtQuocTich.setText(t.getQuocTich());
        txtTieuSu.setText(t.getTieuSu());
    }

    private void batDauThem() {
        dangSua = false;
        maDangSua = null;
        txtMa.setText("(tự động)");
        txtTen.setText("");
        txtQuocTich.setText("");
        txtTieuSu.setText("");
        khoaNhap(false);
        txtTen.requestFocusInWindow();
    }

    private void batDauSua() {
        if (maDangSua == null) { Theme.msgInfo(this, "Chọn một tác giả để sửa."); return; }
        dangSua = true;
        khoaNhap(false);
        txtTen.requestFocusInWindow();
    }

    private void luu() {
        String ten = txtTen.getText().trim();
        if (ten.isEmpty()) { Theme.msgWarn(this, "Tên tác giả bắt buộc."); return; }
        try {
            dao.luuTacGia(dangSua ? maDangSua : null, ten, txtQuocTich.getText(), txtTieuSu.getText());
            ketThucNhap();
            loadData();
        } catch (SQLException e) {
            Theme.msgError(this, e.getMessage());
        }
    }

    private void xoa() {
        if (maDangSua == null) { Theme.msgInfo(this, "Chọn một tác giả để xóa."); return; }
        if (!Theme.confirm(this, "Xóa tác giả \"" + txtTen.getText() + "\"?")) return;
        try {
            dao.xoaTacGia(maDangSua);
            ketThucNhap();
            loadData();
        } catch (SQLException e) {
            Theme.msgWarn(this, "Tác giả đang có sách trong kho, không thể xóa.");
        }
    }

    private void ketThucNhap() {
        dangSua = false;
        maDangSua = null;
        txtMa.setText("");
        txtTen.setText("");
        txtQuocTich.setText("");
        txtTieuSu.setText("");
        khoaNhap(true);
    }

    private void khoaNhap(boolean khoa) {
        txtTen.setEnabled(!khoa);
        txtQuocTich.setEnabled(!khoa);
        txtTieuSu.setEnabled(!khoa);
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
        lblTen = new javax.swing.JLabel();
        txtTen = new javax.swing.JTextField();
        lblQuocTich = new javax.swing.JLabel();
        txtQuocTich = new javax.swing.JTextField();
        lblTieuSu = new javax.swing.JLabel();
        txtTieuSu = new javax.swing.JTextField();
        pnlFormBtns = new javax.swing.JPanel();
        btnLuu = new javax.swing.JButton();
        btnHuy = new javax.swing.JButton();

        setOpaque(false);
        setLayout(new java.awt.BorderLayout(0, 10));

        pnlHeader.setOpaque(false);
        pnlHeader.setLayout(new java.awt.GridLayout(2, 1));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTitle.setText("Quản lý tác giả");
        pnlHeader.add(lblTitle);

        lblSub.setText("Quản lý tác giả");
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
                "STT", "Mã", "Tên tác giả", "Quốc tịch", "Tiểu sử"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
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
        pnlFields.setLayout(new java.awt.GridLayout(2, 4, 8, 6));

        lblMa.setText("Mã TG:");
        pnlFields.add(lblMa);

        txtMa.setEditable(false);
        pnlFields.add(txtMa);

        lblTen.setText("Tên tác giả (*):");
        pnlFields.add(lblTen);
        pnlFields.add(txtTen);

        lblQuocTich.setText("Quốc tịch:");
        pnlFields.add(lblQuocTich);
        pnlFields.add(txtQuocTich);

        lblTieuSu.setText("Tiểu sử:");
        pnlFields.add(lblTieuSu);
        pnlFields.add(txtTieuSu);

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
    private javax.swing.JLabel lblMa;
    private javax.swing.JLabel lblQuocTich;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTen;
    private javax.swing.JLabel lblTieuSu;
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
    private javax.swing.JTextField txtQuocTich;
    private javax.swing.JTextField txtTen;
    private javax.swing.JTextField txtTieuSu;
    private javax.swing.JTextField txtTim;
    // End of variables declaration//GEN-END:variables
}
