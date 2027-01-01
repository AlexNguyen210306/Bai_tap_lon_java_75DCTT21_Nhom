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

public class UI_PhieuTraPanel extends javax.swing.JPanel {

    private static final String CHUA_CHON = "-- Chưa chọn --";
    // uuuu và STRICT: không nhận ngày không có thật như 31/02/2026
    private static final DateTimeFormatter DMY = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private final Dao_PhieuTra dao = new Dao_PhieuTra();
    private final Dao_ViPham daoViPham = new Dao_ViPham();
    private DefaultTableModel modelPhieu;
    private DefaultTableModel modelSach;
    private List<Model_PhieuTra> dsPhieu = new ArrayList<>();
    private List<Model_ChiTietSach> dsSach = new ArrayList<>();    // sách trả lần này
    private List<Model_ChiTietSach> dsChuaTra = new ArrayList<>(); // sách còn phải trả
    private Model_PhieuMuon phieuMuon; // phiếu mượn đang chọn
    private boolean dangNap;           // true: code đang đổi ô chọn, không phải người dùng

    public UI_PhieuTraPanel() {
        initComponents();
        modelPhieu = taoBang(tblPhieu, "Mã phiếu trả", "Mã phiếu mượn", "Độc giả",
                "Các sách (số lượng)", "Hạn trả", "Ngày trả");
        modelSach = taoBang(tblChiTiet, "Mã sách", "Tên sách", "Số lượng", "Tình trạng");
        tblPhieu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) chonDong();
        });
        cboPhieuMuon.addActionListener(e -> {
            if (!dangNap) chonPhieuMuon();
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

    private void napBang() {
        try {
            dsPhieu = dao.timKiem(txtTim.getText().trim());
            modelPhieu.setRowCount(0);
            for (Model_PhieuTra pt : dsPhieu) {
                modelPhieu.addRow(new Object[] {
                    pt.getMaPhieuTra(),
                    pt.getMaPhieuMuon(),
                    pt.getTenDocGia(),
                    pt.getTenCacSach(),
                    pt.getHanTra().format(DMY),
                    pt.getNgayTra().format(DMY)
                });
            }
            lblTong.setText("Tổng số: " + dsPhieu.size() + " phiếu trả");
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    private void hienSach() {
        modelSach.setRowCount(0);
        for (Model_ChiTietSach ct : dsSach) {
            modelSach.addRow(new Object[] {
                ct.getMaSach(), ct.getTenSach(), ct.getSoLuong(), ct.getTinhTrang()
            });
        }
    }

    // Đổ sách còn phải trả vào ô chọn sách
    private void napOChonSach() {
        List<String> ds = new ArrayList<>();
        for (Model_ChiTietSach ct : dsChuaTra) {
            ds.add(ct.getMaSach() + " - " + ct.getTenSach() + " (chưa trả " + ct.getSoLuong() + ")");
        }
        doVaoOChon(cboSach, ds);
    }

    // Người dùng chọn phiếu mượn: điền sẵn toàn bộ sách chưa trả, tình trạng bình thường
    private void chonPhieuMuon() {
        int ma = layMa(cboPhieuMuon);
        phieuMuon = null;
        dsChuaTra = new ArrayList<>();
        txtHanTra.setText("");
        try {
            if (ma > 0) {
                phieuMuon = dao.layPhieuMuon(ma);
                dsChuaTra = dao.laySachChuaTra(ma, 0);
                if (phieuMuon != null) txtHanTra.setText(phieuMuon.getHanTra().format(DMY));
            }
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
        dsSach = new ArrayList<>(dsChuaTra);
        napOChonSach();
        hienSach();
    }

    // Bấm một phiếu trả thì đưa lên form. Phiếu mượn của nó bị khóa, không cho đổi
    private void chonDong() {
        int r = tblPhieu.getSelectedRow();
        if (r < 0) return;
        Model_PhieuTra pt = dsPhieu.get(r);
        try {
            phieuMuon = dao.layPhieuMuon(pt.getMaPhieuMuon());
            dsSach = dao.layChiTiet(pt.getMaPhieuTra());
            dsChuaTra = dao.laySachChuaTra(pt.getMaPhieuMuon(), pt.getMaPhieuTra());
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
            return;
        }
        txtMa.setText(String.valueOf(pt.getMaPhieuTra()));
        dangNap = true;
        List<String> mot = new ArrayList<>();
        mot.add(pt.getMaPhieuMuon() + " - " + pt.getTenDocGia());
        doVaoOChon(cboPhieuMuon, mot);
        chonMa(cboPhieuMuon, pt.getMaPhieuMuon());
        cboPhieuMuon.setEnabled(false);
        dangNap = false;
        txtHanTra.setText(pt.getHanTra().format(DMY));
        txtNgayTra.setText(pt.getNgayTra().format(DMY));
        napOChonSach();
        hienSach();
    }

    private void lamMoi() {
        txtMa.setText("");
        txtHanTra.setText("");
        txtNgayTra.setText(LocalDate.now().format(DMY));
        txtSoLuong.setText("1");
        cboTinhTrang.setSelectedIndex(0);
        txtTim.setText("");
        phieuMuon = null;
        dsSach = new ArrayList<>();
        dsChuaTra = new ArrayList<>();
        napOChonSach();
        hienSach();
        dangNap = true;
        try {
            List<String> ds = new ArrayList<>();
            for (Model_PhieuMuon pm : dao.layPhieuDangMuon()) {
                ds.add(pm.getMaPhieuMuon() + " - " + pm.getTenDocGia());
            }
            doVaoOChon(cboPhieuMuon, ds);
            cboPhieuMuon.setEnabled(true);
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
            return;
        } finally {
            dangNap = false;
        }
        napBang();
    }

    // Kiểm tra form; sai thì báo lỗi và trả về null
    private Model_PhieuTra docForm() {
        if (phieuMuon == null) {
            TienIch.thongBao(this, "Chưa chọn phiếu mượn!");
            return null;
        }
        LocalDate ngayTra = docNgay(txtNgayTra, "Ngày trả");
        if (ngayTra == null) return null;
        if (ngayTra.isBefore(phieuMuon.getNgayMuon()) || ngayTra.isAfter(LocalDate.now())) {
            TienIch.thongBao(this, "Ngày trả phải từ ngày mượn ("
                    + phieuMuon.getNgayMuon().format(DMY) + ") đến hôm nay!");
            return null;
        }
        if (dsSach.isEmpty()) {
            TienIch.thongBao(this, "Phiếu trả chưa có sách nào!");
            return null;
        }
        int ma = txtMa.getText().isEmpty() ? 0 : Integer.parseInt(txtMa.getText());
        return new Model_PhieuTra(ma, phieuMuon.getMaPhieuMuon(), ngayTra, dsSach);
    }

    // Trả xong thì xem có vi phạm không, hỏi rồi mới ghi vào bảng vi phạm
    private void ghiViPham(Model_PhieuTra pt, LocalDate hanTra) throws SQLException {
        long tien = daoViPham.tinhTienTraMuon(hanTra, pt.getNgayTra());
        if (pt.getNgayTra().isAfter(hanTra) && TienIch.hoi(this,
                "Phiếu này trả muộn, tiền phạt " + tien + " đồng. Ghi vi phạm?")) {
            daoViPham.them(new Model_ViPham(0, pt.getMaPhieuMuon(), Dao_ViPham.TRA_MUON,
                    "Hạn " + hanTra.format(DMY) + ", trả " + pt.getNgayTra().format(DMY),
                    tien, false));
        }
        for (Model_ChiTietSach ct : pt.getDsSach()) {
            if ("BINH_THUONG".equals(ct.getTinhTrang())) continue;
            boolean mat = "MAT".equals(ct.getTinhTrang());
            String moTa = (mat ? "Mất " : "Hỏng ") + ct.getSoLuong() + " cuốn " + ct.getTenSach();
            if (TienIch.hoi(this, moTa + ". Ghi vi phạm?\n(Tiền phạt tạm để 0, nhập ở tab Vi phạm)")) {
                // Ghi chú trong database tối đa 255 ký tự
                if (moTa.length() > 255) moTa = moTa.substring(0, 255);
                daoViPham.them(new Model_ViPham(0, pt.getMaPhieuMuon(),
                        mat ? Dao_ViPham.LAM_MAT : Dao_ViPham.LAM_HONG, moTa, 0, false));
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTren = new javax.swing.JPanel();
        pnlHaiCot = new javax.swing.JPanel();
        pnlForm = new javax.swing.JPanel();
        lblMa = new javax.swing.JLabel();
        txtMa = new javax.swing.JTextField();
        lblPhieuMuon = new javax.swing.JLabel();
        cboPhieuMuon = new javax.swing.JComboBox<>();
        lblHanTra = new javax.swing.JLabel();
        txtHanTra = new javax.swing.JTextField();
        lblNgayTra = new javax.swing.JLabel();
        txtNgayTra = new javax.swing.JTextField();
        pnlSach = new javax.swing.JPanel();
        pnlChonSach = new javax.swing.JPanel();
        cboSach = new javax.swing.JComboBox<>();
        pnlNutSach = new javax.swing.JPanel();
        lblSoLuong = new javax.swing.JLabel();
        txtSoLuong = new javax.swing.JTextField();
        cboTinhTrang = new javax.swing.JComboBox<>();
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

        pnlForm.setBorder(javax.swing.BorderFactory.createTitledBorder("Thông tin phiếu trả"));
        pnlForm.setLayout(new java.awt.GridLayout(4, 2, 8, 6));

        lblMa.setText("Mã phiếu trả (tự tăng):");
        pnlForm.add(lblMa);

        txtMa.setEditable(false);
        pnlForm.add(txtMa);

        lblPhieuMuon.setText("Phiếu mượn:");
        pnlForm.add(lblPhieuMuon);
        pnlForm.add(cboPhieuMuon);

        lblHanTra.setText("Hạn trả:");
        pnlForm.add(lblHanTra);

        txtHanTra.setEditable(false);
        pnlForm.add(txtHanTra);

        lblNgayTra.setText("Ngày trả (dd/MM/yyyy):");
        pnlForm.add(lblNgayTra);
        pnlForm.add(txtNgayTra);

        pnlHaiCot.add(pnlForm);

        pnlSach.setBorder(javax.swing.BorderFactory.createTitledBorder("Sách trả lần này"));
        pnlSach.setLayout(new java.awt.BorderLayout());

        pnlChonSach.setLayout(new java.awt.BorderLayout());

        pnlChonSach.add(cboSach, java.awt.BorderLayout.CENTER);

        pnlNutSach.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 4));

        lblSoLuong.setText("SL:");
        pnlNutSach.add(lblSoLuong);

        txtSoLuong.setColumns(3);
        txtSoLuong.setText("1");
        pnlNutSach.add(txtSoLuong);

        cboTinhTrang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "BINH_THUONG", "HONG", "MAT" }));
        pnlNutSach.add(cboTinhTrang);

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

        lblTong.setText("Tổng số: 0 phiếu trả");
        add(lblTong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnThemSachActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemSachActionPerformed
        int viTri = cboSach.getSelectedIndex() - 1; // mục 0 là "Chưa chọn"
        if (viTri < 0) {
            TienIch.thongBao(this, "Chưa chọn sách!");
            return;
        }
        String sl = txtSoLuong.getText().trim();
        if (!sl.matches("[1-9]\\d{0,2}")) {
            TienIch.thongBao(this, "Số lượng phải là số nguyên từ 1 đến 999!");
            return;
        }
        int soLuong = Integer.parseInt(sl);
        String tinhTrang = (String) cboTinhTrang.getSelectedItem();
        Model_ChiTietSach sach = dsChuaTra.get(viTri);
        int daNhap = 0;
        for (Model_ChiTietSach ct : dsSach) {
            if (ct.getMaSach() != sach.getMaSach()) continue;
            if (ct.getTinhTrang().equals(tinhTrang)) {
                TienIch.thongBao(this, "Sách với tình trạng này đã có. Hãy bỏ ra rồi thêm lại!");
                return;
            }
            daNhap += ct.getSoLuong();
        }
        if (daNhap + soLuong > sach.getSoLuong()) {
            TienIch.thongBao(this, "Chỉ còn phải trả " + sach.getSoLuong()
                    + " cuốn, trong bảng đã có " + daNhap + " cuốn!");
            return;
        }
        dsSach.add(new Model_ChiTietSach(sach.getMaSach(), sach.getTenSach(), soLuong, tinhTrang));
        hienSach();
    }//GEN-LAST:event_btnThemSachActionPerformed

    private void btnBoSachActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBoSachActionPerformed
        int r = tblChiTiet.getSelectedRow();
        if (r < 0) {
            TienIch.thongBao(this, "Chọn sách cần bỏ trong bảng sách trả!");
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
        Model_PhieuTra pt = docForm();
        if (pt == null) return;
        LocalDate hanTra = phieuMuon.getHanTra();
        try {
            dao.them(pt);
            lamMoi();
            TienIch.thongBao(this, "Đã lập phiếu trả!");
            ghiViPham(pt, hanTra);
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        if (txtMa.getText().isEmpty()) {
            TienIch.thongBao(this, "Chọn phiếu cần sửa trong bảng!");
            return;
        }
        Model_PhieuTra pt = docForm();
        if (pt == null) return;
        try {
            if (!dao.sua(pt)) {
                TienIch.thongBao(this, "Không sửa được vì sách đã được người khác mượn!");
                return;
            }
            lamMoi();
            TienIch.thongBao(this, "Đã sửa phiếu trả mã " + pt.getMaPhieuTra()
                    + ". Nếu có vi phạm thì sửa lại ở tab Vi phạm.");
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        int r = tblPhieu.getSelectedRow();
        if (r < 0) {
            TienIch.thongBao(this, "Chọn phiếu cần xóa trong bảng!");
            return;
        }
        Model_PhieuTra pt = dsPhieu.get(r);
        if (!TienIch.hoi(this, "Xóa phiếu trả mã " + pt.getMaPhieuTra()
                + "? Sách sẽ trở lại trạng thái đang mượn.")) return;
        try {
            if (!dao.xoa(pt)) {
                TienIch.thongBao(this, "Không xóa được vì sách đã được người khác mượn!");
                return;
            }
            lamMoi();
            TienIch.thongBao(this, "Đã xóa phiếu trả mã " + pt.getMaPhieuTra());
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
            JFrame f = new JFrame("Phiếu trả");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setContentPane(new UI_PhieuTraPanel());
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
    private javax.swing.JComboBox<String> cboPhieuMuon;
    private javax.swing.JComboBox<String> cboSach;
    private javax.swing.JComboBox<String> cboTinhTrang;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblHanTra;
    private javax.swing.JLabel lblMa;
    private javax.swing.JLabel lblNgayTra;
    private javax.swing.JLabel lblPhieuMuon;
    private javax.swing.JLabel lblSoLuong;
    private javax.swing.JLabel lblTim;
    private javax.swing.JLabel lblTong;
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
    private javax.swing.JTextField txtNgayTra;
    private javax.swing.JTextField txtSoLuong;
    private javax.swing.JTextField txtTim;
    // End of variables declaration//GEN-END:variables
}
