package app.ui.reader;

import app.dao.GioSachDAO;
import app.dao.SachDAO;
import app.model.GioSach;
import app.model.Sach;
import app.ui.ReaderFrame;
import app.ui.Theme;
import app.util.Session;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReaderHomePanel extends javax.swing.JPanel {
    private final ReaderFrame parent;
    private final SachDAO sachDAO = new SachDAO();
    private final GioSachDAO gioDAO = new GioSachDAO();

    public ReaderHomePanel(ReaderFrame parent) {
        this.parent = parent;
        initComponents();
        lblTitle.setForeground(Theme.PRIMARY);
        lblSub.setForeground(Theme.MUTED);
        scrGrid.getViewport().setBackground(Theme.CANVAS);
        scrGrid.getVerticalScrollBar().setUnitIncrement(16);

        btnTraCuu.addActionListener(e -> parent.navigate("search"));
        btnGio.addActionListener(e -> parent.navigate("cart"));
        btnDX.addActionListener(e -> parent.navigate("proposal"));

        napSach();
    }

    private void napSach() {
        pnlGrid.removeAll();
        try {
            List<Sach> ds = sachDAO.sachNoiBat(12);
            Map<Integer, Integer> trongGio = new HashMap<>();
            for (GioSach g : gioDAO.cuaDocGia(Session.getMaDG(), "")) {
                trongGio.merge(g.getMaSach(), g.getSoLuong(), Integer::sum);
            }
            for (Sach s : ds) {
                final BookCardPanel[] holder = new BookCardPanel[1];
                holder[0] = new BookCardPanel(s, trongGio.getOrDefault(s.getMaSach(), 0),
                        () -> parent.openBook(s),
                        () -> themVaoGio(s, holder[0]));
                pnlGrid.add(holder[0]);
            }
            lblSub.setText("Dữ liệu trực tiếp từ MySQL · " + sachDAO.demDauSach()
                    + " đầu sách · " + sachDAO.demBanKhaDung() + " bản khả dụng");
        } catch (SQLException e) {
            lblSub.setText("Không tải được sách: " + e.getMessage());
        }
        pnlGrid.revalidate();
        pnlGrid.repaint();
    }

    private void themVaoGio(Sach s, BookCardPanel card) {
        String loi = gioDAO.them(Session.getMaDG(), s.getMaSach(), 1);
        if (loi != null) {
            parent.showFeedback(loi);
            return;
        }
        try {
            int sl = 0;
            for (GioSach g : gioDAO.cuaDocGia(Session.getMaDG(), "")) {
                if (g.getMaSach() == s.getMaSach()) sl += g.getSoLuong();
            }
            card.capNhatGio(sl);
            parent.showFeedback("Đã thêm \"" + s.getTenSach() + "\" vào giỏ (" + sl + " bản).");
        } catch (SQLException ignored) {
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTop = new javax.swing.JPanel();
        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSub = new javax.swing.JLabel();
        pnlQuick = new javax.swing.JPanel();
        btnTraCuu = new javax.swing.JButton();
        btnDX = new javax.swing.JButton();
        btnGio = new javax.swing.JButton();
        scrGrid = new javax.swing.JScrollPane();
        pnlGrid = new javax.swing.JPanel();

        setOpaque(false);
        setLayout(new java.awt.BorderLayout(0, 12));

        pnlTop.setOpaque(false);
        pnlTop.setLayout(new java.awt.BorderLayout());

        pnlHeader.setOpaque(false);
        pnlHeader.setLayout(new java.awt.GridLayout(2, 1));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTitle.setText("Sách hiện có tại thư viện");
        pnlHeader.add(lblTitle);

        lblSub.setText(" ");
        pnlHeader.add(lblSub);

        pnlTop.add(pnlHeader, java.awt.BorderLayout.WEST);

        pnlQuick.setOpaque(false);
        pnlQuick.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 6));

        btnTraCuu.setText("Tra cứu sách");
        pnlQuick.add(btnTraCuu);

        btnDX.setText("Đề xuất sách");
        pnlQuick.add(btnDX);

        btnGio.setText("Mở giỏ sách");
        pnlQuick.add(btnGio);

        pnlTop.add(pnlQuick, java.awt.BorderLayout.EAST);

        add(pnlTop, java.awt.BorderLayout.NORTH);

        scrGrid.setBorder(null);

        pnlGrid.setOpaque(false);
        pnlGrid.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 16, 16));
        scrGrid.setViewportView(pnlGrid);

        add(scrGrid, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDX;
    private javax.swing.JButton btnGio;
    private javax.swing.JButton btnTraCuu;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlGrid;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlQuick;
    private javax.swing.JPanel pnlTop;
    private javax.swing.JScrollPane scrGrid;
    // End of variables declaration//GEN-END:variables
}
