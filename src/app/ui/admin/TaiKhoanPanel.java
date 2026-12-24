package app.ui.admin;

import app.dao.TaiKhoanDAO;
import app.model.TaiKhoan;
import app.ui.PhanTrangPanel;
import app.ui.Theme;
import app.util.Session;
import java.awt.BorderLayout;
import java.sql.SQLException;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class TaiKhoanPanel extends javax.swing.JPanel {
    private final TaiKhoanDAO dao = new TaiKhoanDAO();
    private final PhanTrangPanel<TaiKhoan> pager;
    private boolean dangSua;
    private Integer maDangSua, maDGDangChon;

    public TaiKhoanPanel() {
        initComponents();
        lblTitle.setForeground(Theme.PRIMARY);
        lblSub.setForeground(Theme.MUTED);
        Theme.styleTable(table);

        if (!Session.coQuyenQuanLyTaiKhoan()) {
            removeAll();
            add(Theme.label("Bạn không có quyền truy cập chức năng này.", 15, true, Theme.DANGER), BorderLayout.CENTER);
            pager = null;
            return;
        }

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        pager = new PhanTrangPanel<>(table, model, (tk, stt) -> new Object[]{
                stt, tk.getMaTK(), tk.getTenDangNhap(), tk.getVaiTro(),
                tk.getTrangThaiText(), tk.getMaDG() == null ? "—" : tk.getMaDG(), tk.getLyDoKhoa()});
        pnlTableCard.add(pager, BorderLayout.SOUTH);

        btnTim.addActionListener(e -> loadData());
        txtTim.addActionListener(e -> loadData());
        btnLamMoi.addActionListener(e -> { txtTim.setText(""); loadData(); });
        btnThem.addActionListener(e -> batDauThem());
        btnSua.addActionListener(e -> batDauSua());
        btnKhoa.addActionListener(e -> doiTrangThai());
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
            var ds = dao.danhSach(txtTim.getText());
            pager.setData(ds);
            lblSub.setText("Tổng " + ds.size() + " tài khoản");
        } catch (SQLException e) {
            Theme.msgError(this, e.getMessage());
        }
    }

    private void hienThiChon() {
        TaiKhoan tk = pager.getSelectedItem();
        if (tk == null) return;
        maDangSua = tk.getMaTK();
        maDGDangChon = tk.getMaDG();
        txtMa.setText(String.valueOf(tk.getMaTK()));
        txtUser.setText(tk.getTenDangNhap());
        cboVaiTro.setSelectedItem(tk.getVaiTro());
        cboTT.setSelectedItem(tk.getTrangThaiText());
        txtPass.setText("");
        txtPass2.setText("");
    }

    private void batDauThem() {
        dangSua = false;
        maDangSua = null;
        maDGDangChon = null;
        txtMa.setText("(tự động)");
        txtUser.setText("");
        txtPass.setText("");
        txtPass2.setText("");
        cboVaiTro.setSelectedItem("Thủ thư");
        cboTT.setSelectedItem("Đang hoạt động");
        khoaNhap(false);
        txtUser.requestFocusInWindow();
    }

    private void batDauSua() {
        if (maDangSua == null) { Theme.msgInfo(this, "Chọn một tài khoản để sửa."); return; }
        dangSua = true;
        khoaNhap(false);
        txtUser.setEnabled(false);
    }

    private void luu() {
        String vaiTro = String.valueOf(cboVaiTro.getSelectedItem());
        boolean hoatDong = "Đang hoạt động".equals(cboTT.getSelectedItem());
        String lyDo = null;
        if (!hoatDong) {
            lyDo = Theme.input(this, "Nhập lý do khóa tài khoản:", "");
            if (lyDo == null || lyDo.isBlank()) return;
        }
        String p1 = new String(txtPass.getPassword());
        String p2 = new String(txtPass2.getPassword());
        if ((!dangSua || !p1.isEmpty()) && !p1.equals(p2)) {
            Theme.msgWarn(this, "Mật khẩu nhập lại chưa khớp.");
            return;
        }
        if ("Độc giả".equals(vaiTro) && maDGDangChon == null) {
            ChonDocGiaDialog dlg = new ChonDocGiaDialog(SwingUtilities.getWindowAncestor(this));
            dlg.setVisible(true);
            if (dlg.getSelectedMaDG() == null) return;
            maDGDangChon = dlg.getSelectedMaDG();
        }
        if (dangSua && maDangSua != null) {
            String loi = dao.sua(maDangSua, vaiTro, maDGDangChon, hoatDong, lyDo);
            if (loi != null) { Theme.msgWarn(this, loi); return; }
            if (!p1.isEmpty()) {
                String loiMk = dao.datLaiMatKhau(maDangSua, p1);
                if (loiMk != null) { Theme.msgWarn(this, loiMk); return; }
            }
        } else {
            String loi = dao.them(txtUser.getText(), p1, vaiTro,
                    "Độc giả".equals(vaiTro) ? maDGDangChon : null, hoatDong, lyDo);
            if (loi != null) { Theme.msgWarn(this, loi); return; }
        }
        ketThucNhap();
        loadData();
    }

    private void doiTrangThai() {
        TaiKhoan tk = pager.getSelectedItem();
        if (tk == null) { Theme.msgInfo(this, "Chọn một tài khoản."); return; }
        String loi;
        if (tk.isTrangThai()) {
            String lyDo = Theme.input(this, "Nhập lý do khóa tài khoản \"" + tk.getTenDangNhap() + "\":", "");
            if (lyDo == null || lyDo.isBlank()) return;
            loi = dao.khoa(tk.getMaTK(), lyDo);
        } else {
            if (!Theme.confirm(this, "Mở khóa tài khoản \"" + tk.getTenDangNhap() + "\"?")) return;
            loi = dao.moKhoa(tk.getMaTK());
        }
        if (loi != null) Theme.msgWarn(this, loi);
        loadData();
    }

    private void xoa() {
        TaiKhoan tk = pager.getSelectedItem();
        if (tk == null) { Theme.msgInfo(this, "Chọn một tài khoản để xóa."); return; }
        if (!Theme.confirm(this, "Xóa tài khoản \"" + tk.getTenDangNhap() + "\"?")) return;
        String loi = dao.xoa(tk.getMaTK());
        if (loi != null) { Theme.msgWarn(this, loi); return; }
        ketThucNhap();
        loadData();
    }

    private void ketThucNhap() {
        dangSua = false;
        maDangSua = null;
        maDGDangChon = null;
        txtMa.setText("");
        txtUser.setText("");
        txtPass.setText("");
        txtPass2.setText("");
        khoaNhap(true);
    }

    private void khoaNhap(boolean khoa) {
        txtUser.setEnabled(!khoa);
        txtPass.setEnabled(!khoa);
        txtPass2.setEnabled(!khoa);
        cboVaiTro.setEnabled(!khoa);
        cboTT.setEnabled(!khoa);
        btnLuu.setEnabled(!khoa);
        btnHuy.setEnabled(!khoa);
        btnThem.setEnabled(khoa);
        btnSua.setEnabled(khoa);
        btnKhoa.setEnabled(khoa);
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
        btnKhoa = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        pnlTableCard = new javax.swing.JPanel();
        scrTable = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        pnlForm = new javax.swing.JPanel();
        pnlFields = new javax.swing.JPanel();
        lblMa = new javax.swing.JLabel();
        txtMa = new javax.swing.JTextField();
        lblUser = new javax.swing.JLabel();
        txtUser = new javax.swing.JTextField();
        lblVaiTro = new javax.swing.JLabel();
        cboVaiTro = new javax.swing.JComboBox<>();
        lblPass = new javax.swing.JLabel();
        txtPass = new javax.swing.JPasswordField();
        lblPass2 = new javax.swing.JLabel();
        txtPass2 = new javax.swing.JPasswordField();
        lblTT = new javax.swing.JLabel();
        cboTT = new javax.swing.JComboBox<>();
        pnlFormBtns = new javax.swing.JPanel();
        btnLuu = new javax.swing.JButton();
        btnHuy = new javax.swing.JButton();

        setOpaque(false);
        setLayout(new java.awt.BorderLayout(0, 10));

        pnlHeader.setOpaque(false);
        pnlHeader.setLayout(new java.awt.GridLayout(2, 1));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTitle.setText("Quản lý tài khoản");
        pnlHeader.add(lblTitle);

        lblSub.setText("Quản lý tài khoản hệ thống (chỉ Quản trị viên)");
        pnlHeader.add(lblSub);

        add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlCenter.setOpaque(false);
        pnlCenter.setLayout(new java.awt.BorderLayout(0, 8));

        pnlToolbar.setOpaque(false);
        pnlToolbar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));

        txtTim.setColumns(16);
        pnlToolbar.add(txtTim);

        btnTim.setText("Tìm kiếm");
        pnlToolbar.add(btnTim);

        btnLamMoi.setText("Làm mới");
        pnlToolbar.add(btnLamMoi);

        btnThem.setText("+ Thêm");
        pnlToolbar.add(btnThem);

        btnSua.setText("Sửa");
        pnlToolbar.add(btnSua);

        btnKhoa.setText("Khóa / Mở khóa");
        pnlToolbar.add(btnKhoa);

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
                "STT", "Mã TK", "Tên đăng nhập", "Vai trò", "Trạng thái", "Mã ĐG", "Lý do khóa"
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
        pnlForm.setLayout(new java.awt.BorderLayout(0, 8));

        pnlFields.setOpaque(false);
        pnlFields.setLayout(new java.awt.GridLayout(2, 6, 8, 6));

        lblMa.setText("Mã TK:");
        pnlFields.add(lblMa);

        txtMa.setEditable(false);
        pnlFields.add(txtMa);

        lblUser.setText("Tên đăng nhập (*):");
        pnlFields.add(lblUser);
        pnlFields.add(txtUser);

        lblVaiTro.setText("Vai trò:");
        pnlFields.add(lblVaiTro);

        cboVaiTro.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Thủ thư", "Quản trị viên", "Độc giả" }));
        pnlFields.add(cboVaiTro);

        lblPass.setText("Mật khẩu:");
        pnlFields.add(lblPass);
        pnlFields.add(txtPass);

        lblPass2.setText("Nhập lại MK:");
        pnlFields.add(lblPass2);
        pnlFields.add(txtPass2);

        lblTT.setText("Trạng thái:");
        pnlFields.add(lblTT);

        cboTT.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Đang hoạt động", "Bị khóa" }));
        pnlFields.add(cboTT);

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
    private javax.swing.JButton btnKhoa;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnLuu;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTim;
    private javax.swing.JButton btnXoa;
    private javax.swing.JComboBox<String> cboTT;
    private javax.swing.JComboBox<String> cboVaiTro;
    private javax.swing.JLabel lblMa;
    private javax.swing.JLabel lblPass;
    private javax.swing.JLabel lblPass2;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTT;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblUser;
    private javax.swing.JLabel lblVaiTro;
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
    private javax.swing.JPasswordField txtPass;
    private javax.swing.JPasswordField txtPass2;
    private javax.swing.JTextField txtTim;
    private javax.swing.JTextField txtUser;
    // End of variables declaration//GEN-END:variables
}
