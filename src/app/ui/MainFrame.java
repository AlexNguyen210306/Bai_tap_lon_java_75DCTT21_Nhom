package app.ui;

import app.dao.NhatKyDAO;
import app.dao.SachDAO;
import app.ui.admin.*;
import app.util.Session;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

public class MainFrame extends javax.swing.JFrame {

    public MainFrame() {
        initComponents();
        setTitle("LibHub — Quản lý thư viện (" + Session.getVaiTro() + ")");
        getContentPane().setBackground(Theme.CANVAS);
        pnlRight.setBackground(Theme.CANVAS);
        pnlContent.setBackground(Theme.CANVAS);
        lblBrand.setForeground(Theme.PRIMARY);
        lblUser.setText(Session.getTenDangNhap() + " · " + Session.getVaiTro());
        lblUser.setForeground(Theme.MUTED);

        btnTaiKhoan.setVisible(Session.coQuyenQuanLyTaiKhoan());

        btnHome.addActionListener(e -> showHome());
        btnKhoSach.addActionListener(e -> showPanel("Kho sách", new KhoSachPanel()));
        btnTheLoai.addActionListener(e -> showPanel("Thể loại", new TheLoaiPanel()));
        btnTacGia.addActionListener(e -> showPanel("Tác giả", new TacGiaPanel()));
        btnNXB.addActionListener(e -> showPanel("Nhà xuất bản", new NhaXuatBanPanel()));
        btnDocGia.addActionListener(e -> showPanel("Độc giả", new DocGiaPanel()));
        btnTaiKhoan.addActionListener(e -> showPanel("Tài khoản", new TaiKhoanPanel()));
        btnPhieuMuon.addActionListener(e -> showPanel("Phiếu mượn", new PhieuMuonPanel()));
        btnPhieuTra.addActionListener(e -> showPanel("Phiếu trả", new PhieuTraPanel()));
        btnDatSach.addActionListener(e -> showPanel("Đặt sách", new DatSachPanel()));
        btnDeXuat.addActionListener(e -> showPanel("Đề xuất sách", new DeXuatPanel()));
        btnViPham.addActionListener(e -> showPanel("Vi phạm", new ViPhamPanel()));
        btnNhatKy.addActionListener(e -> showPanel("Nhật ký hoạt động", new NhatKyPanel()));
        btnLogout.addActionListener(e -> dangXuat());

        showHome();
    }

    private void showPanel(String title, JPanel panel) {
        pnlContent.removeAll();
        pnlContent.add(panel, BorderLayout.CENTER);
        pnlContent.revalidate();
        pnlContent.repaint();
        lblBreadcrumb.setText("Thư viện  /  " + title);
    }

    private void showHome() {
        JPanel home = new JPanel(new BorderLayout(0, 16));
        home.setOpaque(false);

        JPanel hero = Theme.card();
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        hero.add(Theme.label("Xin chào, " + Session.getTenDangNhap() + " (" + Session.getVaiTro() + ")", 22, true, Theme.PRIMARY));
        hero.add(Box.createVerticalStrut(6));
        hero.add(Theme.label("Hệ thống quản lý thư viện LibHub — kết nối MySQL (XAMPP).", 13, false, Theme.MUTED));

        JPanel stats = new JPanel(new GridLayout(1, 3, 14, 0));
        stats.setOpaque(false);
        int dauSach = 0, banKhaDung = 0;
        try {
            SachDAO sdao = new SachDAO();
            dauSach = sdao.demDauSach();
            banKhaDung = sdao.demBanKhaDung();
        } catch (Exception ignored) {
        }
        stats.add(statCard("Đầu sách đang phục vụ", String.valueOf(dauSach)));
        stats.add(statCard("Tổng bản khả dụng", String.valueOf(banKhaDung)));
        stats.add(statCard("Quyền hạn", Session.coQuyenQuanLyTaiKhoan() ? "Toàn quyền" : "Nghiệp vụ thư viện"));

        home.add(hero, BorderLayout.NORTH);
        home.add(stats, BorderLayout.CENTER);
        showPanel("Trang chủ", home);
    }

    private JPanel statCard(String title, String value) {
        JPanel c = Theme.card();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.add(Theme.label(title, 12, false, Theme.MUTED));
        c.add(Box.createVerticalStrut(8));
        c.add(Theme.label(value, 24, true, Theme.PRIMARY));
        return c;
    }

    private void dangXuat() {
        NhatKyDAO.ghi("Đăng xuất", "TaiKhoan", Session.getMaTKOrNull(), Session.getTenDangNhap() + " đăng xuất");
        Session.dangXuat();
        dispose();
        new LoginFrame().setVisible(true);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlSidebar = new javax.swing.JPanel();
        pnlBrand = new javax.swing.JPanel();
        lblBrand = new javax.swing.JLabel();
        scrMenu = new javax.swing.JScrollPane();
        pnlMenu = new javax.swing.JPanel();
        btnHome = new javax.swing.JButton();
        btnKhoSach = new javax.swing.JButton();
        btnTheLoai = new javax.swing.JButton();
        btnTacGia = new javax.swing.JButton();
        btnNXB = new javax.swing.JButton();
        btnDocGia = new javax.swing.JButton();
        btnTaiKhoan = new javax.swing.JButton();
        btnPhieuMuon = new javax.swing.JButton();
        btnPhieuTra = new javax.swing.JButton();
        btnDatSach = new javax.swing.JButton();
        btnDeXuat = new javax.swing.JButton();
        btnViPham = new javax.swing.JButton();
        btnNhatKy = new javax.swing.JButton();
        pnlLogout = new javax.swing.JPanel();
        btnLogout = new javax.swing.JButton();
        pnlRight = new javax.swing.JPanel();
        pnlTop = new javax.swing.JPanel();
        lblBreadcrumb = new javax.swing.JLabel();
        lblUser = new javax.swing.JLabel();
        pnlContent = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("LibHub — Quản lý thư viện");
        setPreferredSize(new java.awt.Dimension(1240, 760));

        pnlSidebar.setBackground(new java.awt.Color(255, 255, 255));
        pnlSidebar.setPreferredSize(new java.awt.Dimension(220, 700));
        pnlSidebar.setLayout(new java.awt.BorderLayout());

        pnlBrand.setOpaque(false);
        pnlBrand.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 14, 14));

        lblBrand.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblBrand.setText("LibHub");
        pnlBrand.add(lblBrand);

        pnlSidebar.add(pnlBrand, java.awt.BorderLayout.NORTH);

        scrMenu.setBorder(null);

        pnlMenu.setBackground(new java.awt.Color(255, 255, 255));
        pnlMenu.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10));
        pnlMenu.setLayout(new java.awt.GridLayout(0, 1, 0, 4));

        btnHome.setText("Trang chủ");
        pnlMenu.add(btnHome);

        btnKhoSach.setText("Kho sách");
        pnlMenu.add(btnKhoSach);

        btnTheLoai.setText("Thể loại");
        pnlMenu.add(btnTheLoai);

        btnTacGia.setText("Tác giả");
        pnlMenu.add(btnTacGia);

        btnNXB.setText("Nhà xuất bản");
        pnlMenu.add(btnNXB);

        btnDocGia.setText("Độc giả");
        pnlMenu.add(btnDocGia);

        btnTaiKhoan.setText("Tài khoản");
        pnlMenu.add(btnTaiKhoan);

        btnPhieuMuon.setText("Phiếu mượn");
        pnlMenu.add(btnPhieuMuon);

        btnPhieuTra.setText("Phiếu trả");
        pnlMenu.add(btnPhieuTra);

        btnDatSach.setText("Đặt sách");
        pnlMenu.add(btnDatSach);

        btnDeXuat.setText("Đề xuất sách");
        pnlMenu.add(btnDeXuat);

        btnViPham.setText("Vi phạm");
        pnlMenu.add(btnViPham);

        btnNhatKy.setText("Nhật ký");
        pnlMenu.add(btnNhatKy);

        scrMenu.setViewportView(pnlMenu);

        pnlSidebar.add(scrMenu, java.awt.BorderLayout.CENTER);

        pnlLogout.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 12, 12, 12));
        pnlLogout.setOpaque(false);
        pnlLogout.setLayout(new java.awt.BorderLayout());

        btnLogout.setText("Đăng xuất");
        pnlLogout.add(btnLogout, java.awt.BorderLayout.CENTER);

        pnlSidebar.add(pnlLogout, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlSidebar, java.awt.BorderLayout.WEST);

        pnlRight.setLayout(new java.awt.BorderLayout());

        pnlTop.setBackground(new java.awt.Color(255, 255, 255));
        pnlTop.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 20, 12, 20));
        pnlTop.setLayout(new java.awt.BorderLayout());

        lblBreadcrumb.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblBreadcrumb.setText("Thư viện  /  Trang chủ");
        pnlTop.add(lblBreadcrumb, java.awt.BorderLayout.WEST);

        lblUser.setText("Người dùng");
        pnlTop.add(lblUser, java.awt.BorderLayout.EAST);

        pnlRight.add(pnlTop, java.awt.BorderLayout.NORTH);

        pnlContent.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        pnlContent.setLayout(new java.awt.BorderLayout());
        pnlRight.add(pnlContent, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlRight, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDatSach;
    private javax.swing.JButton btnDeXuat;
    private javax.swing.JButton btnDocGia;
    private javax.swing.JButton btnHome;
    private javax.swing.JButton btnKhoSach;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnNXB;
    private javax.swing.JButton btnNhatKy;
    private javax.swing.JButton btnPhieuMuon;
    private javax.swing.JButton btnPhieuTra;
    private javax.swing.JButton btnTacGia;
    private javax.swing.JButton btnTaiKhoan;
    private javax.swing.JButton btnTheLoai;
    private javax.swing.JButton btnViPham;
    private javax.swing.JLabel lblBrand;
    private javax.swing.JLabel lblBreadcrumb;
    private javax.swing.JLabel lblUser;
    private javax.swing.JPanel pnlBrand;
    private javax.swing.JPanel pnlContent;
    private javax.swing.JPanel pnlLogout;
    private javax.swing.JPanel pnlMenu;
    private javax.swing.JPanel pnlRight;
    private javax.swing.JPanel pnlSidebar;
    private javax.swing.JPanel pnlTop;
    private javax.swing.JScrollPane scrMenu;
    // End of variables declaration//GEN-END:variables
}
