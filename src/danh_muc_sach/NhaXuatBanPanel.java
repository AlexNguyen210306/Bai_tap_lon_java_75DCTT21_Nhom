package danh_muc_sach;

import chung.TienIch;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class NhaXuatBanPanel extends JPanel {
    private final NhaXuatBanDAO dao = new NhaXuatBanDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã", "Tên nhà xuất bản", "Địa chỉ", "Số điện thoại"}, 0);

    public NhaXuatBanPanel() {
        initComponents();
        khoiTaoBang();
        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnXoa.addActionListener(e -> xoa());
        btnLamMoi.addActionListener(e -> lamMoi());
        btnTim.addActionListener(e -> napBang());
        txtTim.addActionListener(e -> napBang());
        napBang();
    }

    private void khoiTaoBang() {
        tblNhaXuatBan.setModel(model);
        tblNhaXuatBan.setDefaultEditor(Object.class, null);
        tblNhaXuatBan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblNhaXuatBan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                chonDong();
            }
        });
    }

    private void napBang() {
        String tuKhoa = txtTim.getText().strip();
        try {
            List<NhaXuatBan> danhSach = tuKhoa.isEmpty() ? dao.layTatCa() : dao.timKiem(tuKhoa);
            tblNhaXuatBan.clearSelection();
            model.setRowCount(0);
            for (NhaXuatBan nhaXuatBan : danhSach) {
                model.addRow(new Object[]{
                    nhaXuatBan.getMaNhaXuatBan(),
                    nhaXuatBan.getTenNhaXuatBan(),
                    nhaXuatBan.getDiaChi(),
                    nhaXuatBan.getSoDienThoai()
                });
            }
            lblTong.setText("Tổng số: " + danhSach.size() + " nhà xuất bản");
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    private void chonDong() {
        int dong = tblNhaXuatBan.getSelectedRow();
        if (dong < 0) {
            xoaTrangForm();
            return;
        }
        // Dùng chỉ số của model để vẫn lấy đúng dữ liệu khi đổi vị trí cột.
        dong = tblNhaXuatBan.convertRowIndexToModel(dong);
        txtMa.setText(model.getValueAt(dong, 0).toString());
        txtTenNhaXuatBan.setText((String) model.getValueAt(dong, 1));
        txtDiaChi.setText((String) model.getValueAt(dong, 2));
        txtSoDienThoai.setText((String) model.getValueAt(dong, 3));
    }

    private void xoaTrangForm() {
        txtMa.setText("");
        txtTenNhaXuatBan.setText("");
        txtDiaChi.setText("");
        txtSoDienThoai.setText("");
    }

    private void lamMoi() {
        txtTim.setText("");
        tblNhaXuatBan.clearSelection();
        xoaTrangForm();
        napBang();
        txtTenNhaXuatBan.requestFocusInWindow();
    }

    private NhaXuatBan docForm() {
        if (!QuanLyDanhMuc.hopLe(txtTenNhaXuatBan, "Tên nhà xuất bản", 150, true)) {
            return null;
        }
        if (!QuanLyDanhMuc.hopLe(txtDiaChi, "Địa chỉ", 255, false)) {
            return null;
        }
        if (!QuanLyDanhMuc.hopLe(txtSoDienThoai, "Số điện thoại", 15, false)) {
            return null;
        }
        String soDienThoai = QuanLyDanhMuc.docTuyChon(txtSoDienThoai);
        if (soDienThoai != null && !soDienThoai.matches("[+]?[0-9]{7,15}")) {
            TienIch.thongBao(this, "Số điện thoại cần 7–15 chữ số, có thể bắt đầu bằng +.");
            txtSoDienThoai.requestFocusInWindow();
            return null;
        }
        NhaXuatBan nhaXuatBan = new NhaXuatBan();
        nhaXuatBan.setTenNhaXuatBan(txtTenNhaXuatBan.getText().strip());
        nhaXuatBan.setDiaChi(QuanLyDanhMuc.docTuyChon(txtDiaChi));
        nhaXuatBan.setSoDienThoai(soDienThoai);
        return nhaXuatBan;
    }

    private void them() {
        NhaXuatBan nhaXuatBan = docForm();
        if (nhaXuatBan == null) {
            return;
        }
        try {
            // MySQL tự cấp mã cho bản ghi mới.
            if (dao.them(nhaXuatBan)) {
                lamMoi();
            } else {
                TienIch.thongBao(this, "Chưa thêm được nhà xuất bản.");
            }
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    private boolean daChonDong() {
        if (tblNhaXuatBan.getSelectedRow() < 0) {
            TienIch.thongBao(this, "Vui lòng chọn một dòng.");
            return false;
        }
        return true;
    }

    private void sua() {
        if (!daChonDong()) {
            return;
        }
        NhaXuatBan nhaXuatBan = docForm();
        if (nhaXuatBan == null) {
            return;
        }
        nhaXuatBan.setMaNhaXuatBan(Integer.parseInt(txtMa.getText()));
        try {
            if (dao.sua(nhaXuatBan)) {
                lamMoi();
            } else {
                TienIch.thongBao(this, "Dữ liệu đã thay đổi. Hãy bấm Làm mới.");
            }
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    private void xoa() {
        if (!daChonDong()) {
            return;
        }
        int dong = tblNhaXuatBan.convertRowIndexToModel(tblNhaXuatBan.getSelectedRow());
        int maNhaXuatBan = (Integer) model.getValueAt(dong, 0);
        String ten = (String) model.getValueAt(dong, 1);
        if (!TienIch.hoi(this, "Xóa " + ten + " (mã " + maNhaXuatBan + ")?")) {
            return;
        }
        try {
            if (dao.xoa(maNhaXuatBan)) {
                lamMoi();
            } else {
                TienIch.thongBao(this, "Dữ liệu đã thay đổi. Hãy bấm Làm mới.");
            }
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTren = new javax.swing.JPanel();
        pnlForm = new javax.swing.JPanel();
        lblMa = new javax.swing.JLabel();
        txtMa = new javax.swing.JTextField();
        lblTenNhaXuatBan = new javax.swing.JLabel();
        txtTenNhaXuatBan = new javax.swing.JTextField();
        lblDiaChi = new javax.swing.JLabel();
        txtDiaChi = new javax.swing.JTextField();
        lblSoDienThoai = new javax.swing.JLabel();
        txtSoDienThoai = new javax.swing.JTextField();
        pnlNut = new javax.swing.JPanel();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTim = new javax.swing.JLabel();
        txtTim = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblNhaXuatBan = new javax.swing.JTable();
        lblTong = new javax.swing.JLabel();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setLayout(new java.awt.BorderLayout(6, 6));

        pnlTren.setLayout(new java.awt.BorderLayout());

        pnlForm.setBorder(javax.swing.BorderFactory.createTitledBorder("Thông tin nhà xuất bản"));
        pnlForm.setLayout(new java.awt.GridLayout(4, 2, 8, 6));

        lblMa.setText("Mã nhà xuất bản (tự tăng):");
        pnlForm.add(lblMa);

        txtMa.setEditable(false);
        pnlForm.add(txtMa);

        lblTenNhaXuatBan.setText("Tên nhà xuất bản:");
        pnlForm.add(lblTenNhaXuatBan);
        pnlForm.add(txtTenNhaXuatBan);

        lblDiaChi.setText("Địa chỉ:");
        pnlForm.add(lblDiaChi);
        pnlForm.add(txtDiaChi);

        lblSoDienThoai.setText("Số điện thoại:");
        pnlForm.add(lblSoDienThoai);
        pnlForm.add(txtSoDienThoai);

        pnlTren.add(pnlForm, java.awt.BorderLayout.CENTER);

        pnlNut.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 4));

        btnThem.setText("Thêm");
        pnlNut.add(btnThem);

        btnSua.setText("Sửa");
        pnlNut.add(btnSua);

        btnXoa.setText("Xóa");
        pnlNut.add(btnXoa);

        btnLamMoi.setText("Làm mới");
        pnlNut.add(btnLamMoi);

        lblTim.setText("Tìm:");
        pnlNut.add(lblTim);

        txtTim.setColumns(14);
        pnlNut.add(txtTim);

        btnTim.setText("Tìm");
        pnlNut.add(btnTim);

        pnlTren.add(pnlNut, java.awt.BorderLayout.SOUTH);

        add(pnlTren, java.awt.BorderLayout.NORTH);

        tblNhaXuatBan.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane1.setViewportView(tblNhaXuatBan);

        add(jScrollPane1, java.awt.BorderLayout.CENTER);

        lblTong.setText("Tổng số: 0 nhà xuất bản");
        add(lblTong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTim;
    private javax.swing.JButton btnXoa;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblSoDienThoai;
    private javax.swing.JLabel lblMa;
    private javax.swing.JLabel lblDiaChi;
    private javax.swing.JLabel lblTenNhaXuatBan;
    private javax.swing.JLabel lblTim;
    private javax.swing.JLabel lblTong;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlNut;
    private javax.swing.JPanel pnlTren;
    private javax.swing.JTable tblNhaXuatBan;
    private javax.swing.JTextField txtSoDienThoai;
    private javax.swing.JTextField txtMa;
    private javax.swing.JTextField txtDiaChi;
    private javax.swing.JTextField txtTenNhaXuatBan;
    private javax.swing.JTextField txtTim;
    // End of variables declaration//GEN-END:variables
}
