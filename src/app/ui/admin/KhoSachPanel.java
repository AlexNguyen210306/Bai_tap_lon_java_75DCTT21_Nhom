package app.ui.admin;

import app.dao.DanhMucDAO;
import app.dao.SachDAO;
import app.model.NhaXuatBan;
import app.model.Sach;
import app.model.TacGia;
import app.model.TheLoai;
import app.ui.PhanTrangPanel;
import app.ui.Theme;
import java.awt.BorderLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.JComboBox;
import javax.swing.table.DefaultTableModel;

public class KhoSachPanel extends javax.swing.JPanel {
    private final SachDAO sachDAO = new SachDAO();
    private final DanhMucDAO dmDAO = new DanhMucDAO();
    private final PhanTrangPanel<Sach> pager;
    private boolean dangSua;
    private Integer maDangSua;
    private int dangMuon, giuCho;

    public KhoSachPanel() {
        initComponents();
        lblTitle.setForeground(Theme.PRIMARY);
        lblSub.setForeground(Theme.MUTED);
        Theme.styleTable(table);

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        pager = new PhanTrangPanel<>(table, model, (s, stt) -> new Object[]{
                stt, s.getMaSach(), s.getTenSach(), s.getTenTL(), s.getTenTG(),
                s.getTong(), s.getDangMuon(), s.getGiuCho(), s.getKhaDung(), s.getTrangThai()});
        pnlTableCard.add(pager, BorderLayout.SOUTH);

        btnTim.addActionListener(e -> loadData());
        txtTim.addActionListener(e -> loadData());
        btnLamMoi.addActionListener(e -> { txtTim.setText(""); napDanhMuc(); loadData(); });
        btnThem.addActionListener(e -> batDauThem());
        btnSua.addActionListener(e -> batDauSua());
        btnXoa.addActionListener(e -> xoa());
        btnLuu.addActionListener(e -> luu());
        btnHuy.addActionListener(e -> ketThucNhap());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) hienThiChon();
        });

        napDanhMuc();
        khoaNhap(true);
        loadData();
    }

    private void napDanhMuc() {
        try {
            cboTL.removeAllItems();
            for (TheLoai x : dmDAO.layTheLoai("")) cboTL.addItem(x);
            cboTG.removeAllItems();
            for (TacGia x : dmDAO.layTacGia("")) cboTG.addItem(x);
            cboNXB.removeAllItems();
            for (NhaXuatBan x : dmDAO.layNXB("")) cboNXB.addItem(x);
        } catch (SQLException e) {
            Theme.msgError(this, e.getMessage());
        }
    }

    public void loadData() {
        try {
            var ds = sachDAO.danhSach(txtTim.getText(), false);
            pager.setData(ds);
            lblSub.setText("Tổng " + ds.size() + " đầu sách · Tổng bản khả dụng: " + sachDAO.demBanKhaDung());
        } catch (SQLException e) {
            Theme.msgError(this, e.getMessage());
        }
    }

    private void hienThiChon() {
        Sach s = pager.getSelectedItem();
        if (s == null) return;
        maDangSua = s.getMaSach();
        dangMuon = s.getDangMuon();
        giuCho = s.getGiuCho();
        txtMa.setText(String.valueOf(s.getMaSach()));
        txtTen.setText(s.getTenSach());
        txtNam.setText(s.getNamXuatBan() == null ? "" : String.valueOf(s.getNamXuatBan()));
        txtSoLuong.setText(String.valueOf(s.getTong()));
        cboTT.setSelectedItem(s.getTrangThai());
        chonTheoTen(cboTL, s.getTenTL());
        chonTheoTen(cboTG, s.getTenTG());
        chonTheoTen(cboNXB, s.getTenNXB());
        lblSub.setText("Đang mượn " + dangMuon + " · Giữ chỗ " + giuCho + " · Khả dụng " + s.getKhaDung());
    }

    private <T> void chonTheoTen(JComboBox<T> cb, String text) {
        for (int i = 0; i < cb.getItemCount(); i++) {
            if (cb.getItemAt(i).toString().equals(text)) { cb.setSelectedIndex(i); return; }
        }
    }

    private void batDauThem() {
        dangSua = false;
        maDangSua = null;
        dangMuon = giuCho = 0;
        txtMa.setText("(tự động)");
        txtTen.setText("");
        txtNam.setText("");
        txtSoLuong.setText("1");
        cboTT.setSelectedItem("Đang phục vụ");
        khoaNhap(false);
        txtTen.requestFocusInWindow();
    }

    private void batDauSua() {
        if (maDangSua == null) { Theme.msgInfo(this, "Chọn một đầu sách để sửa."); return; }
        dangSua = true;
        khoaNhap(false);
        txtTen.requestFocusInWindow();
    }

    private void luu() {
        String ten = txtTen.getText().trim();
        if (ten.isEmpty()) { Theme.msgWarn(this, "Tên sách bắt buộc."); return; }
        TheLoai tl = (TheLoai) cboTL.getSelectedItem();
        TacGia tg = (TacGia) cboTG.getSelectedItem();
        NhaXuatBan nxb = (NhaXuatBan) cboNXB.getSelectedItem();
        if (tl == null || tg == null || nxb == null) {
            Theme.msgWarn(this, "Chọn đủ thể loại, tác giả và nhà xuất bản.");
            return;
        }
        int soLuong;
        try {
            soLuong = Integer.parseInt(txtSoLuong.getText().trim());
            if (soLuong < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            Theme.msgWarn(this, "Số lượng phải là số nguyên không âm.");
            return;
        }
        if (soLuong < dangMuon + giuCho) {
            Theme.msgWarn(this, "Số lượng không được nhỏ hơn số đang mượn và giữ chỗ (" + (dangMuon + giuCho) + ").");
            return;
        }
        Integer nam = null;
        if (!txtNam.getText().trim().isEmpty()) {
            try {
                int n = Integer.parseInt(txtNam.getText().trim());
                if (n < 1900 || n > LocalDate.now().getYear() + 1) throw new NumberFormatException();
                nam = n;
            } catch (NumberFormatException e) {
                Theme.msgWarn(this, "Năm xuất bản không hợp lệ.");
                return;
            }
        }
        try {
            sachDAO.luu(dangSua ? maDangSua : null, ten, tl.getMaTL(), tg.getMaTG(), nxb.getMaNXB(),
                    nam, soLuong, String.valueOf(cboTT.getSelectedItem()));
            ketThucNhap();
            loadData();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) Theme.msgWarn(this, "Đã có đầu sách cùng tên của tác giả này.");
            else Theme.msgError(this, e.getMessage());
        }
    }

    private void xoa() {
        if (maDangSua == null) { Theme.msgInfo(this, "Chọn một đầu sách."); return; }
        try {
            if (sachDAO.demThamChieu(maDangSua) > 0) {
                if (Theme.confirm(this, "Sách đã có giao dịch nên không xóa cứng được. Chuyển sang \"Ngừng lưu thông\"?")) {
                    sachDAO.ngungLuuThong(maDangSua);
                    ketThucNhap();
                    loadData();
                }
                return;
            }
            if (!Theme.confirm(this, "Xóa đầu sách \"" + txtTen.getText() + "\"?")) return;
            sachDAO.xoa(maDangSua);
            ketThucNhap();
            loadData();
        } catch (SQLException e) {
            Theme.msgError(this, e.getMessage());
        }
    }

    private void ketThucNhap() {
        dangSua = false;
        maDangSua = null;
        dangMuon = giuCho = 0;
        txtMa.setText("");
        txtTen.setText("");
        txtNam.setText("");
        txtSoLuong.setText("");
        khoaNhap(true);
    }

    private void khoaNhap(boolean khoa) {
        txtTen.setEnabled(!khoa);
        txtNam.setEnabled(!khoa);
        txtSoLuong.setEnabled(!khoa);
        cboTL.setEnabled(!khoa);
        cboTG.setEnabled(!khoa);
        cboNXB.setEnabled(!khoa);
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
        lblTen = new javax.swing.JLabel();
        txtTen = new javax.swing.JTextField();
        lblNam = new javax.swing.JLabel();
        txtNam = new javax.swing.JTextField();
        lblTL = new javax.swing.JLabel();
        cboTL = new javax.swing.JComboBox<>();
        lblTG = new javax.swing.JLabel();
        cboTG = new javax.swing.JComboBox<>();
        lblNXB = new javax.swing.JLabel();
        cboNXB = new javax.swing.JComboBox<>();
        lblSL = new javax.swing.JLabel();
        txtSoLuong = new javax.swing.JTextField();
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
        lblTitle.setText("Quản lý kho sách");
        pnlHeader.add(lblTitle);

        lblSub.setText("Quản lý kho sách và tồn khả dụng");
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
                "STT", "Mã", "Tên sách", "Thể loại", "Tác giả", "Tổng", "Đang mượn", "Giữ chỗ", "Khả dụng", "Trạng thái"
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
        pnlFields.setLayout(new java.awt.GridLayout(3, 6, 8, 6));

        lblMa.setText("Mã sách:");
        pnlFields.add(lblMa);

        txtMa.setEditable(false);
        pnlFields.add(txtMa);

        lblTen.setText("Tên sách (*):");
        pnlFields.add(lblTen);
        pnlFields.add(txtTen);

        lblNam.setText("Năm XB:");
        pnlFields.add(lblNam);
        pnlFields.add(txtNam);

        lblTL.setText("Thể loại:");
        pnlFields.add(lblTL);
        pnlFields.add(cboTL);

        lblTG.setText("Tác giả:");
        pnlFields.add(lblTG);
        pnlFields.add(cboTG);

        lblNXB.setText("Nhà XB:");
        pnlFields.add(lblNXB);
        pnlFields.add(cboNXB);

        lblSL.setText("Số lượng (*):");
        pnlFields.add(lblSL);
        pnlFields.add(txtSoLuong);

        lblTT.setText("Trạng thái:");
        pnlFields.add(lblTT);

        cboTT.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Đang phục vụ", "Tạm ngừng phục vụ", "Bảo quản", "Ngừng lưu thông" }));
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
    private javax.swing.JComboBox<NhaXuatBan> cboNXB;
    private javax.swing.JComboBox<TacGia> cboTG;
    private javax.swing.JComboBox<TheLoai> cboTL;
    private javax.swing.JComboBox<String> cboTT;
    private javax.swing.JLabel lblMa;
    private javax.swing.JLabel lblNXB;
    private javax.swing.JLabel lblNam;
    private javax.swing.JLabel lblSL;
    private javax.swing.JLabel lblSpacer1;
    private javax.swing.JLabel lblSpacer2;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTG;
    private javax.swing.JLabel lblTL;
    private javax.swing.JLabel lblTT;
    private javax.swing.JLabel lblTen;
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
    private javax.swing.JTextField txtNam;
    private javax.swing.JTextField txtSoLuong;
    private javax.swing.JTextField txtTen;
    private javax.swing.JTextField txtTim;
    // End of variables declaration//GEN-END:variables
}
