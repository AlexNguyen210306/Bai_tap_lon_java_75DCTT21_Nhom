package app.ui;

import app.dao.GioSachDAO;
import app.dao.NhatKyDAO;
import app.model.Sach;
import app.ui.reader.*;
import app.util.Session;
import java.awt.BorderLayout;
import javax.swing.JPanel;

public class ReaderFrame extends javax.swing.JFrame {
    private final GioSachDAO gioDAO = new GioSachDAO();

    public ReaderFrame() {
        initComponents();
        getContentPane().setBackground(Theme.CANVAS);
        pnlRight.setBackground(Theme.CANVAS);
        pnlContent.setBackground(Theme.CANVAS);
        lblBrand.setForeground(Theme.PRIMARY);
        lblUser.setForeground(Theme.MUTED);
        lblFeedback.setForeground(Theme.MUTED);

        btnHome.addActionListener(e -> navigate("home"));
        btnSearch.addActionListener(e -> navigate("search"));
        btnCart.addActionListener(e -> navigate("cart"));
        btnProposal.addActionListener(e -> navigate("proposal"));
        btnProfile.addActionListener(e -> navigate("profile"));
        btnLogout.addActionListener(e -> dangXuat());

        navigate("home");
    }

    public void navigate(String view) {
        String title;
        JPanel page;
        switch (view) {
            case "search" -> { title = "Tra cứu sách"; page = new ReaderTraCuuPanel(this); }
            case "cart" -> { title = "Giỏ sách"; page = new ReaderGioSachPanel(this); }
            case "proposal" -> { title = "Đề xuất bổ sung sách"; page = new ReaderDeXuatPanel(this); }
            case "profile" -> { title = "Thông tin cá nhân"; page = new ReaderThongTinPanel(this); }
            default -> { title = "Trang chủ"; page = new ReaderHomePanel(this); }
        }
        pnlContent.removeAll();
        pnlContent.add(page, BorderLayout.CENTER);
        pnlContent.revalidate();
        pnlContent.repaint();
        lblBreadcrumb.setText("Thư viện  /  " + title);
        refreshUserHeader();
        capNhatGio();
    }

    public void openBook(Sach sach) {
        ThongTinSachDialog dlg = new ThongTinSachDialog(this, sach);
        dlg.setVisible(true);
        capNhatGio();
        if (dlg.isOpenCart()) navigate("cart");
    }

    public void showFeedback(String msg) {
        lblFeedback.setText(msg);
        capNhatGio();
    }

    public void capNhatGio() {
        try {
            int maDG = Session.getMaDG() == null ? 0 : Session.getMaDG();
            int tong = gioDAO.tongSoBan(maDG);
            btnCart.setText(tong > 0 ? "Giỏ sách (" + tong + ")" : "Giỏ sách");
        } catch (Exception ignored) {
        }
    }

    public void refreshUserHeader() {
        lblUser.setText(Session.getHoTen() + " · Độc giả");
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
        pnlMenu = new javax.swing.JPanel();
        btnHome = new javax.swing.JButton();
        btnSearch = new javax.swing.JButton();
        btnCart = new javax.swing.JButton();
        btnProposal = new javax.swing.JButton();
        btnProfile = new javax.swing.JButton();
        pnlLogout = new javax.swing.JPanel();
        btnLogout = new javax.swing.JButton();
        pnlRight = new javax.swing.JPanel();
        pnlTop = new javax.swing.JPanel();
        lblBreadcrumb = new javax.swing.JLabel();
        lblUser = new javax.swing.JLabel();
        pnlContent = new javax.swing.JPanel();
        pnlFooter = new javax.swing.JPanel();
        lblFeedback = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("LibHub — Cổng độc giả");
        setPreferredSize(new java.awt.Dimension(1200, 740));

        pnlSidebar.setBackground(new java.awt.Color(255, 255, 255));
        pnlSidebar.setPreferredSize(new java.awt.Dimension(220, 700));
        pnlSidebar.setLayout(new java.awt.BorderLayout());

        pnlBrand.setOpaque(false);
        pnlBrand.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 14, 14));

        lblBrand.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblBrand.setText("LibHub");
        pnlBrand.add(lblBrand);

        pnlSidebar.add(pnlBrand, java.awt.BorderLayout.NORTH);

        pnlMenu.setBackground(new java.awt.Color(255, 255, 255));
        pnlMenu.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10));
        pnlMenu.setLayout(new java.awt.GridLayout(0, 1, 0, 4));

        btnHome.setText("Trang chủ");
        pnlMenu.add(btnHome);

        btnSearch.setText("Tra cứu sách");
        pnlMenu.add(btnSearch);

        btnCart.setText("Giỏ sách");
        pnlMenu.add(btnCart);

        btnProposal.setText("Đề xuất bổ sung");
        pnlMenu.add(btnProposal);

        btnProfile.setText("Thông tin cá nhân");
        pnlMenu.add(btnProfile);

        pnlSidebar.add(pnlMenu, java.awt.BorderLayout.CENTER);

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

        lblUser.setText("Độc giả");
        pnlTop.add(lblUser, java.awt.BorderLayout.EAST);

        pnlRight.add(pnlTop, java.awt.BorderLayout.NORTH);

        pnlContent.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 8, 20));
        pnlContent.setLayout(new java.awt.BorderLayout());
        pnlRight.add(pnlContent, java.awt.BorderLayout.CENTER);

        pnlFooter.setBackground(new java.awt.Color(255, 255, 255));
        pnlFooter.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 20, 8, 20));
        pnlFooter.setLayout(new java.awt.BorderLayout());

        lblFeedback.setText(" ");
        pnlFooter.add(lblFeedback, java.awt.BorderLayout.WEST);

        pnlRight.add(pnlFooter, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlRight, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCart;
    private javax.swing.JButton btnHome;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnProfile;
    private javax.swing.JButton btnProposal;
    private javax.swing.JButton btnSearch;
    private javax.swing.JLabel lblBrand;
    private javax.swing.JLabel lblBreadcrumb;
    private javax.swing.JLabel lblFeedback;
    private javax.swing.JLabel lblUser;
    private javax.swing.JPanel pnlBrand;
    private javax.swing.JPanel pnlContent;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlLogout;
    private javax.swing.JPanel pnlMenu;
    private javax.swing.JPanel pnlRight;
    private javax.swing.JPanel pnlSidebar;
    private javax.swing.JPanel pnlTop;
    // End of variables declaration//GEN-END:variables
}
