package chung;

import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import nguoi_dung.UI_DangNhapFrame;

// Màn hình chính: gắn màn hình của cả nhóm vào các tab
public class UI_MainFrame extends javax.swing.JFrame {

    public UI_MainFrame() {
        initComponents();
        lblNguoiDung.setText("Xin chào: " + Phien.getTenDangNhap()
                + "  |  Quyền: " + (Phien.laQuanLy() ? "Quản lý" : "Độc giả"));

        if (Phien.laQuanLy()) {
            themNhom("Danh mục sách", "danh_muc_sach",
                    "Thể loại", "TheLoai", "Tác giả", "TacGia", "Nhà xuất bản", "NhaXuatBan");
            themNhom("Kho sách", "kho_sach",
                    "Sách", "Sach", "Kệ sách", "KeSach", "Nhà cung cấp", "NhaCungCap");
            themNhom("Người dùng", "nguoi_dung",
                    "Độc giả", "Docgia", "Tài khoản", "TaiKhoan", "Nội quy", "NoiQuy");
            themNhom("Mượn trả", "muon_tra",
                    "Phiếu mượn", "PhieuMuon", "Phiếu trả", "PhieuTra", "Vi phạm", "ViPham");
        }
        // Quản lý và độc giả đều thấy nhóm này
        themNhom("Yêu cầu của độc giả", "yeu_cau_cua_doc_gia",
                "Giỏ sách", "GioSach", "Đặt sách", "DatSach", "Đề xuất", "DeXuat");

        setSize(1050, 680);
        setLocationRelativeTo(null);
    }

    // Thêm một nhóm gồm nhiều màn hình. ds xếp theo cặp: tên tab, tên phần
    private void themNhom(String tenNhom, String goi, String... ds) {
        JTabbedPane nhom = new JTabbedPane();
        for (int i = 0; i < ds.length; i += 2) {
            JPanel manHinh = taoManHinh(goi, ds[i + 1]);
            if (manHinh != null) nhom.addTab(ds[i], manHinh);
        }
        // Nhóm chưa có màn hình nào thì không hiện
        if (nhom.getTabCount() > 0) tabChinh.addTab(tenNhom, nhom);
    }

    // Tìm màn hình theo tên lớp. Nhận cả hai cách đặt tên: UI_SachPanel và SachPanel.
    // Dùng Class.forName thay cho new SachPanel() để phần nào chưa gộp vào main
    // thì project vẫn chạy được, chỉ thiếu tab đó
    private JPanel taoManHinh(String goi, String tenPhan) {
        String[] tenLop = {goi + ".UI_" + tenPhan + "Panel", goi + "." + tenPhan + "Panel"};
        for (String ten : tenLop) {
            try {
                return (JPanel) Class.forName(ten).getDeclaredConstructor().newInstance();
            } catch (ClassNotFoundException e) {
                // Không có lớp tên này thì thử tên tiếp theo
            } catch (ReflectiveOperationException e) {
                TienIch.thongBao(this, "Không mở được màn hình " + ten);
                e.printStackTrace();
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblNguoiDung = new javax.swing.JLabel();
        btnDangXuat = new javax.swing.JButton();
        tabChinh = new javax.swing.JTabbedPane();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Quản lý thư viện");

        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12));
        pnlHeader.setLayout(new java.awt.BorderLayout());

        lblNguoiDung.setText("Xin chào:");
        pnlHeader.add(lblNguoiDung, java.awt.BorderLayout.CENTER);

        btnDangXuat.setText("Đăng xuất");
        btnDangXuat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDangXuatActionPerformed(evt);
            }
        });
        pnlHeader.add(btnDangXuat, java.awt.BorderLayout.EAST);

        getContentPane().add(pnlHeader, java.awt.BorderLayout.NORTH);
        getContentPane().add(tabChinh, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnDangXuatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDangXuatActionPerformed
        if (!TienIch.hoi(this, "Bạn muốn đăng xuất?")) return;
        Phien.ketThuc();
        dispose();
        new UI_DangNhapFrame().setVisible(true);
    }//GEN-LAST:event_btnDangXuatActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDangXuat;
    private javax.swing.JLabel lblNguoiDung;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JTabbedPane tabChinh;
    // End of variables declaration//GEN-END:variables
}
