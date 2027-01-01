package kho_sach;

import chung.TienIch;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class SachPanel extends javax.swing.JPanel {

    private final SachDAO dao = new SachDAO();
    private DefaultTableModel model;
    // Danh sách đang hiện trên bảng, dòng thứ r của bảng ứng với ds.get(r)
    private List<Sach> ds = new ArrayList<>();

    private static final String CHUA_CHON = "-- Chưa chọn --";

    public SachPanel() {
        initComponents();
        khoiTaoBang();
        napBang();
    }

    // Đặt tên cột, không cho sửa trực tiếp trên bảng
    private void khoiTaoBang() {
        model = new DefaultTableModel(new String[] {
            "Mã sách", "Tên sách", "Số lượng", "Thể loại", "Tác giả",
            "Nhà xuất bản", "Kệ sách", "Nhà cung cấp"
        }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblSach.setModel(model);
        tblSach.setRowHeight(22);
        tblSach.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) chonDong();
        });
    }

    // Nạp dữ liệu cho 5 ô chọn, xong thì ô nào cũng ở mục "Chưa chọn"
    private void napOChon() throws SQLException {
        doVaoOChon(cboTheLoai, dao.layTheLoai());
        doVaoOChon(cboTacGia, dao.layTacGia());
        doVaoOChon(cboNhaXuatBan, dao.layNhaXuatBan());
        doVaoOChon(cboKeSach, dao.layKeSach());
        doVaoOChon(cboNhaCungCap, dao.layNhaCungCap());
    }

    private void doVaoOChon(JComboBox<String> cbo, List<String> dsMuc) {
        cbo.removeAllItems();
        cbo.addItem(CHUA_CHON);
        for (String muc : dsMuc) cbo.addItem(muc);
    }

    // Mục "3 - Tin học" thì trả về 3; chưa chọn thì trả về null
    private Integer layMa(JComboBox<String> cbo) {
        if (cbo.getSelectedIndex() <= 0) return null;
        String muc = (String) cbo.getSelectedItem();
        return Integer.parseInt(muc.split(" - ")[0]);
    }

    // Chọn sẵn mục có mã cần tìm; mã null thì để "Chưa chọn"
    private void chonMa(JComboBox<String> cbo, Integer ma) {
        cbo.setSelectedIndex(0);
        for (int i = 1; i < cbo.getItemCount(); i++) {
            if (cbo.getItemAt(i).startsWith(ma + " - ")) cbo.setSelectedIndex(i);
        }
    }

    // Đọc database (qua DAO) rồi đổ vào bảng, đồng thời đưa form về trống
    private void napBang() {
        try {
            ds = dao.timKiem(txtTim.getText().trim());
            model.setRowCount(0);
            xoaForm();
            napOChon();
            for (Sach s : ds) {
                model.addRow(new Object[] {
                    s.getMaSach(),
                    s.getTenSach(),
                    s.getSoLuong(),
                    s.getTenTheLoai(),
                    s.getTenTacGia(),
                    s.getTenNhaXuatBan(),
                    s.getTenKe() == null ? "" : s.getTenKe(),
                    s.getTenNhaCungCap() == null ? "" : s.getTenNhaCungCap()
                });
            }
            lblTong.setText("Tổng số: " + ds.size() + " sách");
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    // Bấm một dòng thì đưa dữ liệu của dòng đó lên form
    private void chonDong() {
        int r = tblSach.getSelectedRow();
        if (r < 0) return;
        Sach s = ds.get(r);
        txtMa.setText(String.valueOf(s.getMaSach()));
        txtTenSach.setText(s.getTenSach());
        txtSoLuong.setText(String.valueOf(s.getSoLuong()));
        chonMa(cboTheLoai, s.getMaTheLoai());
        chonMa(cboTacGia, s.getMaTacGia());
        chonMa(cboNhaXuatBan, s.getMaNhaXuatBan());
        chonMa(cboKeSach, s.getMaKe());
        chonMa(cboNhaCungCap, s.getMaNhaCungCap());
    }

    // Kiểm tra dữ liệu trên form; sai thì báo lỗi và trả về null
    private Sach docForm() {
        String tenSach = txtTenSach.getText().trim();
        if (tenSach.isEmpty() || tenSach.length() > 255) {
            TienIch.thongBao(this, "Tên sách không được trống và tối đa 255 ký tự!");
            txtTenSach.requestFocus();
            return null;
        }
        // Chỉ nhận 1 đến 6 chữ số nên không bị lỗi khi đổi sang int
        String soLuong = txtSoLuong.getText().trim();
        if (!soLuong.matches("\\d{1,6}")) {
            TienIch.thongBao(this, "Số lượng phải là số nguyên từ 0 đến 999999!");
            txtSoLuong.requestFocus();
            return null;
        }
        Integer maTheLoai = layMa(cboTheLoai);
        Integer maTacGia = layMa(cboTacGia);
        Integer maNhaXuatBan = layMa(cboNhaXuatBan);
        if (maTheLoai == null || maTacGia == null || maNhaXuatBan == null) {
            TienIch.thongBao(this, "Phải chọn thể loại, tác giả và nhà xuất bản!");
            return null;
        }
        // Thêm mới thì ô mã đang trống, tạm để mã là 0
        String ma = txtMa.getText();
        return new Sach(
                ma.isEmpty() ? 0 : Integer.parseInt(ma),
                tenSach,
                Integer.parseInt(soLuong),
                maTheLoai,
                maTacGia,
                maNhaXuatBan,
                layMa(cboKeSach),
                layMa(cboNhaCungCap));
    }

    private void xoaForm() {
        txtMa.setText("");
        txtTenSach.setText("");
        txtSoLuong.setText("");
    }

    // Bỏ từ khóa tìm kiếm, tải lại toàn bộ bảng
    private void lamMoi() {
        txtTim.setText("");
        napBang();
        txtTenSach.requestFocus();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTren = new javax.swing.JPanel();
        pnlForm = new javax.swing.JPanel();
        lblMa = new javax.swing.JLabel();
        txtMa = new javax.swing.JTextField();
        lblTenSach = new javax.swing.JLabel();
        txtTenSach = new javax.swing.JTextField();
        lblSoLuong = new javax.swing.JLabel();
        txtSoLuong = new javax.swing.JTextField();
        lblTheLoai = new javax.swing.JLabel();
        cboTheLoai = new javax.swing.JComboBox<>();
        lblTacGia = new javax.swing.JLabel();
        cboTacGia = new javax.swing.JComboBox<>();
        lblNhaXuatBan = new javax.swing.JLabel();
        cboNhaXuatBan = new javax.swing.JComboBox<>();
        lblKeSach = new javax.swing.JLabel();
        cboKeSach = new javax.swing.JComboBox<>();
        lblNhaCungCap = new javax.swing.JLabel();
        cboNhaCungCap = new javax.swing.JComboBox<>();
        pnlNut = new javax.swing.JPanel();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTim = new javax.swing.JLabel();
        txtTim = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblSach = new javax.swing.JTable();
        lblTong = new javax.swing.JLabel();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setLayout(new java.awt.BorderLayout(6, 6));

        pnlTren.setLayout(new java.awt.BorderLayout());

        pnlForm.setBorder(javax.swing.BorderFactory.createTitledBorder("Thông tin sách"));
        pnlForm.setLayout(new java.awt.GridLayout(4, 4, 8, 6));

        lblMa.setText("Mã sách (tự tăng):");
        pnlForm.add(lblMa);

        txtMa.setEditable(false);
        pnlForm.add(txtMa);

        lblTenSach.setText("Tên sách:");
        pnlForm.add(lblTenSach);
        pnlForm.add(txtTenSach);

        lblSoLuong.setText("Số lượng:");
        pnlForm.add(lblSoLuong);
        pnlForm.add(txtSoLuong);

        lblTheLoai.setText("Thể loại:");
        pnlForm.add(lblTheLoai);
        pnlForm.add(cboTheLoai);

        lblTacGia.setText("Tác giả:");
        pnlForm.add(lblTacGia);
        pnlForm.add(cboTacGia);

        lblNhaXuatBan.setText("Nhà xuất bản:");
        pnlForm.add(lblNhaXuatBan);
        pnlForm.add(cboNhaXuatBan);

        lblKeSach.setText("Kệ sách:");
        pnlForm.add(lblKeSach);
        pnlForm.add(cboKeSach);

        lblNhaCungCap.setText("Nhà cung cấp:");
        pnlForm.add(lblNhaCungCap);
        pnlForm.add(cboNhaCungCap);

        pnlTren.add(pnlForm, java.awt.BorderLayout.CENTER);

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

        tblSach.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane1.setViewportView(tblSach);

        add(jScrollPane1, java.awt.BorderLayout.CENTER);

        lblTong.setText("Tổng số: 0 sách");
        add(lblTong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        Sach s = docForm();
        if (s == null) return;
        try {
            if (dao.biTrung(s, 0)) {
                TienIch.thongBao(this, "Sách này đã có (trùng tên, tác giả và nhà xuất bản)!");
                return;
            }
            dao.them(s);
            lamMoi();
            TienIch.thongBao(this, "Đã thêm: " + s.getTenSach());
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        if (txtMa.getText().isEmpty()) {
            TienIch.thongBao(this, "Chọn sách cần sửa trong bảng!");
            return;
        }
        Sach s = docForm();
        if (s == null) return;
        try {
            if (dao.biTrung(s, s.getMaSach())) {
                TienIch.thongBao(this, "Sách này đã có (trùng tên, tác giả và nhà xuất bản)!");
                return;
            }
            dao.sua(s);
            lamMoi();
            TienIch.thongBao(this, "Đã sửa sách mã " + s.getMaSach());
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        if (txtMa.getText().isEmpty()) {
            TienIch.thongBao(this, "Chọn sách cần xóa trong bảng!");
            return;
        }
        int maSach = Integer.parseInt(txtMa.getText());
        if (!TienIch.hoi(this, "Xóa sách mã " + maSach + "?")) return;
        try {
            dao.xoa(maSach);
            lamMoi();
            TienIch.thongBao(this, "Đã xóa sách mã " + maSach);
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
            JFrame f = new JFrame("Quản lý sách");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setContentPane(new SachPanel());
            f.setSize(900, 520);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTim;
    private javax.swing.JButton btnXoa;
    private javax.swing.JComboBox<String> cboKeSach;
    private javax.swing.JComboBox<String> cboNhaCungCap;
    private javax.swing.JComboBox<String> cboNhaXuatBan;
    private javax.swing.JComboBox<String> cboTacGia;
    private javax.swing.JComboBox<String> cboTheLoai;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblKeSach;
    private javax.swing.JLabel lblMa;
    private javax.swing.JLabel lblNhaCungCap;
    private javax.swing.JLabel lblNhaXuatBan;
    private javax.swing.JLabel lblSoLuong;
    private javax.swing.JLabel lblTacGia;
    private javax.swing.JLabel lblTenSach;
    private javax.swing.JLabel lblTheLoai;
    private javax.swing.JLabel lblTim;
    private javax.swing.JLabel lblTong;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlNut;
    private javax.swing.JPanel pnlTren;
    private javax.swing.JTable tblSach;
    private javax.swing.JTextField txtMa;
    private javax.swing.JTextField txtSoLuong;
    private javax.swing.JTextField txtTenSach;
    private javax.swing.JTextField txtTim;
    // End of variables declaration//GEN-END:variables
}
