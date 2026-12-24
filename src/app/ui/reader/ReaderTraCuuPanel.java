package app.ui.reader;

import app.dao.GioSachDAO;
import app.dao.SachDAO;
import app.model.Sach;
import app.ui.PhanTrangPanel;
import app.ui.ReaderFrame;
import app.ui.Theme;
import app.util.Session;
import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

public class ReaderTraCuuPanel extends javax.swing.JPanel {
    private final ReaderFrame parent;
    private final SachDAO sachDAO = new SachDAO();
    private final GioSachDAO gioDAO = new GioSachDAO();
    private final PhanTrangPanel<Sach> pager;

    public ReaderTraCuuPanel(ReaderFrame parent) {
        this.parent = parent;
        initComponents();
        lblTitle.setForeground(Theme.PRIMARY);
        lblSub.setForeground(Theme.MUTED);
        Theme.styleTable(table);

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        pager = new PhanTrangPanel<>(table, model, (s, stt) -> new Object[]{
                stt, s.getMaSach(), s.getTenSach(), s.getTenTL(), s.getTenTG(),
                s.getTenNXB(), s.getKhaDung(), s.getTinhTrangHienThi()});
        pnlTableCard.add(pager, BorderLayout.SOUTH);

        btnTim.addActionListener(e -> timKiem());
        txtTim.addActionListener(e -> timKiem());
        btnLamMoi.addActionListener(e -> { txtTim.setText(""); timKiem(); });
        btnChiTiet.addActionListener(e -> {
            Sach s = pager.getSelectedItem();
            if (s != null) parent.openBook(s);
        });
        btnThem.addActionListener(e -> themVaoGio());
        btnDX.addActionListener(e -> parent.navigate("proposal"));
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Sach s = pager.getSelectedItem();
                    if (s != null) parent.openBook(s);
                }
            }
        });

        timKiem();
    }

    private void timKiem() {
        try {
            var ds = sachDAO.timSachKhongDau(txtTim.getText());
            pager.setData(ds);
            lblSub.setText(ds.isEmpty()
                    ? "Không tìm thấy sách phù hợp. Hãy thử từ khóa khác hoặc gửi đề xuất."
                    : "Tìm thấy " + ds.size() + " sách đang phục vụ.");
        } catch (SQLException e) {
            Theme.msgError(this, e.getMessage());
        }
    }

    private void themVaoGio() {
        Sach s = pager.getSelectedItem();
        if (s == null) { Theme.msgInfo(this, "Chọn một cuốn sách."); return; }
        String loi = gioDAO.them(Session.getMaDG(), s.getMaSach(), 1);
        if (loi != null) parent.showFeedback(loi);
        else parent.showFeedback("Đã thêm \"" + s.getTenSach() + "\" vào giỏ sách.");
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
        btnChiTiet = new javax.swing.JButton();
        btnThem = new javax.swing.JButton();
        btnDX = new javax.swing.JButton();
        pnlTableCard = new javax.swing.JPanel();
        scrTable = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();

        setOpaque(false);
        setLayout(new java.awt.BorderLayout(0, 10));

        pnlHeader.setOpaque(false);
        pnlHeader.setLayout(new java.awt.GridLayout(2, 1));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTitle.setText("Tra cứu sách");
        pnlHeader.add(lblTitle);

        lblSub.setText("Tìm kiếm theo tên sách, thể loại, tác giả, NXB (không phân biệt dấu)");
        pnlHeader.add(lblSub);

        add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlCenter.setOpaque(false);
        pnlCenter.setLayout(new java.awt.BorderLayout(0, 8));

        pnlToolbar.setOpaque(false);
        pnlToolbar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));

        txtTim.setColumns(22);
        pnlToolbar.add(txtTim);

        btnTim.setText("Tìm kiếm");
        pnlToolbar.add(btnTim);

        btnLamMoi.setText("Làm mới");
        pnlToolbar.add(btnLamMoi);

        btnChiTiet.setText("Xem chi tiết");
        pnlToolbar.add(btnChiTiet);

        btnThem.setText("+ Thêm vào giỏ");
        pnlToolbar.add(btnThem);

        btnDX.setText("Đề xuất bổ sung");
        pnlToolbar.add(btnDX);

        pnlCenter.add(pnlToolbar, java.awt.BorderLayout.NORTH);

        pnlTableCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlTableCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        pnlTableCard.setLayout(new java.awt.BorderLayout());

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "STT", "Mã", "Tên sách", "Thể loại", "Tác giả", "NXB", "Khả dụng", "Tình trạng"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrTable.setViewportView(table);

        pnlTableCard.add(scrTable, java.awt.BorderLayout.CENTER);

        pnlCenter.add(pnlTableCard, java.awt.BorderLayout.CENTER);

        add(pnlCenter, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnChiTiet;
    private javax.swing.JButton btnDX;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTim;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlCenter;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlTableCard;
    private javax.swing.JPanel pnlToolbar;
    private javax.swing.JScrollPane scrTable;
    private javax.swing.JTable table;
    private javax.swing.JTextField txtTim;
    // End of variables declaration//GEN-END:variables
}
