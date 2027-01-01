package muon_tra;

import chung.TienIch;
import java.awt.event.HierarchyEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class UI_PhieuMuonPanel extends javax.swing.JPanel {

    private static final String CHUA_CHON = "-- Chưa chọn --";
    // uuuu và STRICT: không nhận ngày không có thật như 31/02/2026
    private static final DateTimeFormatter DMY = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private final Dao_PhieuMuon dao = new Dao_PhieuMuon();
    private DefaultTableModel modelPhieu;
    private DefaultTableModel modelSach;
    // Dòng thứ r của bảng phiếu ứng với dsPhieu.get(r), bảng sách ứng với dsSach.get(r)
    private List<Model_PhieuMuon> dsPhieu = new ArrayList<>();
    private List<Model_ChiTietSach> dsSach = new ArrayList<>();

    public UI_PhieuMuonPanel() {
        initComponents();
        modelPhieu = taoBang(tblPhieu, "Mã phiếu", "Độc giả", "Các sách (số lượng)",
                "Ngày mượn", "Hạn trả", "Trạng thái");
        modelSach = taoBang(tblChiTiet, "Mã sách", "Tên sách", "Số lượng");
        tblPhieu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) chonDong();
        });

        // Mỗi lần màn hình hiện ra (mở tab) thì tải dữ liệu mới,
        // vì người dùng có thể vừa thêm sách hay độc giả ở tab khác
        addHierarchyListener(e -> {
            boolean vuaAnHien = (e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0;
            if (vuaAnHien && isShowing()) lamMoi();
        });
    }

    // Tạo bảng chỉ để xem, không sửa trực tiếp trên ô
    private DefaultTableModel taoBang(JTable tbl, String... cot) {
        DefaultTableModel m = new DefaultTableModel(cot, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tbl.setModel(m);
        tbl.setRowHeight(22);
        return m;
    }

    // Mục "3 - Tin học" thì trả về 3; chưa chọn thì trả về 0
    private int layMa(JComboBox<String> cbo) {
        if (cbo.getSelectedIndex() <= 0) return 0;
        return Integer.parseInt(((String) cbo.getSelectedItem()).split(" - ")[0]);
    }

    // Chọn sẵn mục có mã cần tìm. Không thấy thì để "Chưa chọn"
    private void chonMa(JComboBox<String> cbo, int ma) {
        cbo.setSelectedIndex(0);
        for (int i = 1; i < cbo.getItemCount(); i++) {
            if (cbo.getItemAt(i).startsWith(ma + " - ")) cbo.setSelectedIndex(i);
        }
    }

    private void doVaoOChon(JComboBox<String> cbo, List<String> dsMuc) {
        cbo.removeAllItems();
        cbo.addItem(CHUA_CHON);
        for (String muc : dsMuc) cbo.addItem(muc);
    }

    // Đổi chữ "25/12/2026" thành ngày. Sai dạng hoặc ngày không có thật thì báo lỗi, trả về null
    private LocalDate docNgay(JTextField o, String ten) {
        try {
            return LocalDate.parse(o.getText().trim(), DMY);
        } catch (DateTimeParseException e) {
            TienIch.thongBao(this, ten + " phải là ngày có thật, dạng dd/MM/yyyy!");
            o.requestFocus();
            return null;
        }
    }

    // Đọc database (qua DAO) rồi đổ vào bảng phiếu
    private void napBang() {
        try {
            dsPhieu = dao.timKiem(txtTim.getText().trim());
            modelPhieu.setRowCount(0);
            for (Model_PhieuMuon pm : dsPhieu) {
                modelPhieu.addRow(new Object[] {
                    pm.getMaPhieuMuon(),
                    pm.getTenDocGia(),
                    pm.getTenCacSach(),
                    pm.getNgayMuon().format(DMY),
                    pm.getHanTra().format(DMY),
                    tenTrangThai(pm)
                });
            }
            lblTong.setText("Tổng số: " + dsPhieu.size() + " phiếu mượn");
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    // Quá hạn không lưu trong database mà so hạn trả với hôm nay
    private String tenTrangThai(Model_PhieuMuon pm) {
        if ("DA_TRA".equals(pm.getTrangThai())) return "Đã trả";
        return pm.getHanTra().isBefore(LocalDate.now()) ? "Quá hạn" : "Đang mượn";
    }

    // Vẽ lại bảng sách nhỏ theo dsSach
    private void hienSach() {
        modelSach.setRowCount(0);
        for (Model_ChiTietSach ct : dsSach) {
            modelSach.addRow(new Object[] {ct.getMaSach(), ct.getTenSach(), ct.getSoLuong()});
        }
    }

    // Bấm một phiếu thì đưa dữ liệu của phiếu đó lên form
    private void chonDong() {
        int r = tblPhieu.getSelectedRow();
        if (r < 0) return;
        Model_PhieuMuon pm = dsPhieu.get(r);
        try {
            dsSach = dao.layChiTiet(pm.getMaPhieuMuon());
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
            return;
        }
        txtMa.setText(String.valueOf(pm.getMaPhieuMuon()));
        chonMa(cboDocGia, pm.getMaDocGia());
        txtNgayMuon.setText(pm.getNgayMuon().format(DMY));
        txtHanTra.setText(pm.getHanTra().format(DMY));
        txtTrangThai.setText(tenTrangThai(pm));
        hienSach();
    }

    // Đưa form về trống, nạp lại ô chọn và bảng. Ngày mượn mặc định là hôm nay
    private void lamMoi() {
        txtMa.setText("");
        txtTrangThai.setText("");
        txtSoLuong.setText("1");
        txtTim.setText("");
        dsSach = new ArrayList<>();
        hienSach();
        try {
            doVaoOChon(cboDocGia, dao.layDocGia());
            doVaoOChon(cboSach, dao.laySach());
            LocalDate homNay = LocalDate.now();
            txtNgayMuon.setText(homNay.format(DMY));
            txtHanTra.setText(homNay.plusDays(dao.layGiaTriNoiQuy(2)).format(DMY));
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
            return; // mất kết nối thì không báo lỗi thêm lần nữa ở napBang
        }
        napBang();
    }

    // Kiểm tra form theo nội quy; sai thì báo lỗi và trả về null
    private Model_PhieuMuon docForm() throws SQLException {
        int maPhieu = txtMa.getText().isEmpty() ? 0 : Integer.parseInt(txtMa.getText());
        int maDocGia = layMa(cboDocGia);
        if (maDocGia == 0) {
            TienIch.thongBao(this, "Chưa chọn độc giả!");
            return null;
        }
        LocalDate ngayMuon = docNgay(txtNgayMuon, "Ngày mượn");
        if (ngayMuon == null) return null;
        LocalDate hanTra = docNgay(txtHanTra, "Hạn trả");
        if (hanTra == null) return null;
        if (ngayMuon.isAfter(LocalDate.now())) {
            TienIch.thongBao(this, "Ngày mượn không được sau hôm nay!");
            return null;
        }
        int soNgayToiDa = dao.layGiaTriNoiQuy(2);
        if (hanTra.isBefore(ngayMuon) || hanTra.isAfter(ngayMuon.plusDays(soNgayToiDa))) {
            TienIch.thongBao(this, "Hạn trả phải từ ngày mượn đến tối đa "
                    + soNgayToiDa + " ngày sau!");
            return null;
        }
        if (dsSach.isEmpty()) {
            TienIch.thongBao(this, "Phiếu chưa có sách nào!");
            return null;
        }
        int soMuon = 0;
        for (Model_ChiTietSach ct : dsSach) soMuon += ct.getSoLuong();
        int dangGiu = dao.soSachDangGiu(maDocGia, maPhieu);
        int toiDa = dao.layGiaTriNoiQuy(1);
        if (dangGiu + soMuon > toiDa) {
            TienIch.thongBao(this, "Mỗi độc giả chỉ được giữ tối đa " + toiDa
                    + " cuốn. Người này đang giữ " + dangGiu + " cuốn ở phiếu khác!");
            return null;
        }
        return new Model_PhieuMuon(maPhieu, maDocGia, ngayMuon, hanTra, "DANG_MUON", dsSach);
    }

    // Lấy mã phiếu đang chọn để sửa, xóa; không được phép thì báo lỗi và trả về 0
    private int layMaDuocPhepDoi(String viec) throws SQLException {
        if (txtMa.getText().isEmpty()) {
            TienIch.thongBao(this, "Chọn phiếu cần " + viec + " trong bảng!");
            return 0;
        }
        int ma = Integer.parseInt(txtMa.getText());
        if (dao.daCoPhieuTra(ma)) {
            TienIch.thongBao(this, "Phiếu này đã có phiếu trả nên không " + viec + " được!");
            return 0;
        }
        return ma;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTren = new javax.swing.JPanel();
        pnlHaiCot = new javax.swing.JPanel();
        pnlForm = new javax.swing.JPanel();
        lblMa = new javax.swing.JLabel();
        txtMa = new javax.swing.JTextField();
        lblDocGia = new javax.swing.JLabel();
        cboDocGia = new javax.swing.JComboBox<>();
        lblNgayMuon = new javax.swing.JLabel();
        txtNgayMuon = new javax.swing.JTextField();
        lblHanTra = new javax.swing.JLabel();
        txtHanTra = new javax.swing.JTextField();
        lblTrangThai = new javax.swing.JLabel();
        txtTrangThai = new javax.swing.JTextField();
        pnlSach = new javax.swing.JPanel();
        pnlChonSach = new javax.swing.JPanel();
        cboSach = new javax.swing.JComboBox<>();
        pnlNutSach = new javax.swing.JPanel();
        lblSoLuong = new javax.swing.JLabel();
        txtSoLuong = new javax.swing.JTextField();
        btnThemSach = new javax.swing.JButton();
        btnBoSach = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblChiTiet = new javax.swing.JTable();
        pnlNut = new javax.swing.JPanel();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTim = new javax.swing.JLabel();
        txtTim = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblPhieu = new javax.swing.JTable();
        lblTong = new javax.swing.JLabel();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setLayout(new java.awt.BorderLayout(6, 6));

        pnlTren.setLayout(new java.awt.BorderLayout());

        pnlHaiCot.setLayout(new java.awt.GridLayout(1, 2, 8, 0));

        pnlForm.setBorder(javax.swing.BorderFactory.createTitledBorder("Thông tin phiếu mượn"));
        pnlForm.setLayout(new java.awt.GridLayout(5, 2, 8, 6));

        lblMa.setText("Mã phiếu (tự tăng):");
        pnlForm.add(lblMa);

        txtMa.setEditable(false);
        pnlForm.add(txtMa);

        lblDocGia.setText("Độc giả:");
        pnlForm.add(lblDocGia);
        pnlForm.add(cboDocGia);

        lblNgayMuon.setText("Ngày mượn (dd/MM/yyyy):");
        pnlForm.add(lblNgayMuon);
        pnlForm.add(txtNgayMuon);

        lblHanTra.setText("Hạn trả (dd/MM/yyyy):");
        pnlForm.add(lblHanTra);
        pnlForm.add(txtHanTra);

        lblTrangThai.setText("Trạng thái:");
        pnlForm.add(lblTrangThai);

        txtTrangThai.setEditable(false);
        pnlForm.add(txtTrangThai);

        pnlHaiCot.add(pnlForm);

        pnlSach.setBorder(javax.swing.BorderFactory.createTitledBorder("Sách trong phiếu"));
        pnlSach.setLayout(new java.awt.BorderLayout());

        pnlChonSach.setLayout(new java.awt.BorderLayout());

        pnlChonSach.add(cboSach, java.awt.BorderLayout.CENTER);

        pnlNutSach.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 4));

        lblSoLuong.setText("Số lượng:");
        pnlNutSach.add(lblSoLuong);

        txtSoLuong.setColumns(4);
        txtSoLuong.setText("1");
        pnlNutSach.add(txtSoLuong);

        btnThemSach.setText("Thêm sách");
        btnThemSach.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemSachActionPerformed(evt);
            }
        });
        pnlNutSach.add(btnThemSach);

        btnBoSach.setText("Bỏ sách");
        btnBoSach.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBoSachActionPerformed(evt);
            }
        });
        pnlNutSach.add(btnBoSach);

        pnlChonSach.add(pnlNutSach, java.awt.BorderLayout.SOUTH);

        pnlSach.add(pnlChonSach, java.awt.BorderLayout.NORTH);

        jScrollPane1.setPreferredSize(new java.awt.Dimension(300, 110));

        tblChiTiet.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane1.setViewportView(tblChiTiet);

        pnlSach.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        pnlHaiCot.add(pnlSach);

        pnlTren.add(pnlHaiCot, java.awt.BorderLayout.CENTER);

        pnlNut.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 4));

        btnThem.setText("Thêm");
        btnThem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemActionPerformed(evt);
            }
        });
        pnlNut.add(btnThem);

        btnSua.setText("Sửa");
        btnSua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSuaActionPerformed(evt);
            }
        });
        pnlNut.add(btnSua);

        btnXoa.setText("Xóa");
        btnXoa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoaActionPerformed(evt);
            }
        });
        pnlNut.add(btnXoa);

        btnLamMoi.setText("Làm mới");
        btnLamMoi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLamMoiActionPerformed(evt);
            }
        });
        pnlNut.add(btnLamMoi);

        lblTim.setText("Tìm:");
        pnlNut.add(lblTim);

        txtTim.setColumns(14);
        pnlNut.add(txtTim);

        btnTim.setText("Tìm");
        btnTim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimActionPerformed(evt);
            }
        });
        pnlNut.add(btnTim);

        pnlTren.add(pnlNut, java.awt.BorderLayout.SOUTH);

        add(pnlTren, java.awt.BorderLayout.NORTH);

        tblPhieu.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane2.setViewportView(tblPhieu);

        add(jScrollPane2, java.awt.BorderLayout.CENTER);

        lblTong.setText("Tổng số: 0 phiếu mượn");
        add(lblTong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnThemSachActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemSachActionPerformed
        int maSach = layMa(cboSach);
        if (maSach == 0) {
            TienIch.thongBao(this, "Chưa chọn sách!");
            return;
        }
        // Chỉ nhận 1 đến 3 chữ số, không nhận số bắt đầu bằng 0
        String sl = txtSoLuong.getText().trim();
        if (!sl.matches("[1-9]\\d{0,2}")) {
            TienIch.thongBao(this, "Số lượng phải là số nguyên từ 1 đến 999!");
            return;
        }
        for (Model_ChiTietSach ct : dsSach) {
            if (ct.getMaSach() == maSach) {
                TienIch.thongBao(this, "Sách này đã có trong phiếu. Hãy bỏ ra rồi thêm lại!");
                return;
            }
        }
        // Mục có dạng "3 - Mắt biếc (còn 5)", cắt lấy phần tên
        String muc = (String) cboSach.getSelectedItem();
        String ten = muc.substring(muc.indexOf(" - ") + 3, muc.lastIndexOf(" (còn "));
        dsSach.add(new Model_ChiTietSach(maSach, ten, Integer.parseInt(sl), null));
        hienSach();
    }//GEN-LAST:event_btnThemSachActionPerformed

    private void btnBoSachActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBoSachActionPerformed
        int r = tblChiTiet.getSelectedRow();
        if (r < 0) {
            TienIch.thongBao(this, "Chọn sách cần bỏ trong bảng sách của phiếu!");
            return;
        }
        dsSach.remove(r);
        hienSach();
    }//GEN-LAST:event_btnBoSachActionPerformed

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        if (!txtMa.getText().isEmpty()) {
            TienIch.thongBao(this, "Form đang mở phiếu cũ. Bấm Làm mới rồi nhập phiếu mới!");
            return;
        }
        try {
            Model_PhieuMuon pm = docForm();
            if (pm == null) return;
            if (!dao.them(pm)) {
                TienIch.thongBao(this, "Trong kho không đủ sách!");
                return;
            }
            lamMoi();
            TienIch.thongBao(this, "Đã lập phiếu mượn!");
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        try {
            if (layMaDuocPhepDoi("sửa") == 0) return;
            Model_PhieuMuon pm = docForm();
            if (pm == null) return;
            if (!dao.sua(pm)) {
                TienIch.thongBao(this, "Trong kho không đủ sách!");
                return;
            }
            lamMoi();
            TienIch.thongBao(this, "Đã sửa phiếu mượn mã " + pm.getMaPhieuMuon());
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        try {
            int ma = layMaDuocPhepDoi("xóa");
            if (ma == 0) return;
            if (!TienIch.hoi(this, "Xóa phiếu mượn mã " + ma + "? Sách sẽ được cộng lại vào kho.")) return;
            dao.xoa(ma);
            lamMoi();
            TienIch.thongBao(this, "Đã xóa phiếu mượn mã " + ma);
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }//GEN-LAST:event_btnXoaActionPerformed

    private void btnLamMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLamMoiActionPerformed
        lamMoi();
    }//GEN-LAST:event_btnLamMoiActionPerformed

    private void btnTimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimActionPerformed
        napBang();
    }//GEN-LAST:event_btnTimActionPerformed
    // Chỉ để chạy thử riêng màn hình này: bấm Shift + F6
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Phiếu mượn");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setContentPane(new UI_PhieuMuonPanel());
            f.setSize(950, 600);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBoSach;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnThemSach;
    private javax.swing.JButton btnTim;
    private javax.swing.JButton btnXoa;
    private javax.swing.JComboBox<String> cboDocGia;
    private javax.swing.JComboBox<String> cboSach;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblDocGia;
    private javax.swing.JLabel lblHanTra;
    private javax.swing.JLabel lblMa;
    private javax.swing.JLabel lblNgayMuon;
    private javax.swing.JLabel lblSoLuong;
    private javax.swing.JLabel lblTim;
    private javax.swing.JLabel lblTong;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JPanel pnlChonSach;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlHaiCot;
    private javax.swing.JPanel pnlNut;
    private javax.swing.JPanel pnlNutSach;
    private javax.swing.JPanel pnlSach;
    private javax.swing.JPanel pnlTren;
    private javax.swing.JTable tblChiTiet;
    private javax.swing.JTable tblPhieu;
    private javax.swing.JTextField txtHanTra;
    private javax.swing.JTextField txtMa;
    private javax.swing.JTextField txtNgayMuon;
    private javax.swing.JTextField txtSoLuong;
    private javax.swing.JTextField txtTim;
    private javax.swing.JTextField txtTrangThai;
    // End of variables declaration//GEN-END:variables
}
