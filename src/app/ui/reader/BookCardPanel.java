package app.ui.reader;

import app.model.Sach;
import app.ui.Theme;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class BookCardPanel extends javax.swing.JPanel {
    private final Sach sach;

    public BookCardPanel(Sach sach, int soTrongGio, Runnable onView, Runnable onAdd) {
        this.sach = sach;
        initComponents();
        setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Theme.BORDER, 1, true),
                new EmptyBorder(12, 12, 12, 12)));
        pnlCover.setBorder(new LineBorder(Theme.ACCENT, 1, true));
        pnlCover.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblTen.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblTen.setForeground(Theme.INK);
        lblTacGia.setForeground(Theme.MUTED);

        lblTen.setText("<html>" + sach.getTenSach() + "</html>");
        lblTacGia.setText(sach.coTheMuon() ? sach.getTenTG() : sach.getTinhTrangHienThi());
        lblStock.setText(sach.getTinhTrangHienThi());
        lblStock.setForeground(sach.coTheMuon() ? new Color(28, 120, 60) : Theme.DANGER);

        btnAdd.setEnabled(sach.coTheMuon());
        if (!sach.coTheMuon()) btnAdd.setText("×");
        capNhatGio(soTrongGio);

        MouseAdapter clickView = new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { onView.run(); }
        };
        pnlCover.addMouseListener(clickView);
        lblTen.addMouseListener(clickView);
        btnAdd.addActionListener(e -> onAdd.run());
    }

    public void capNhatGio(int soLuong) {
        if (!sach.coTheMuon()) return;
        btnAdd.setText(soLuong > 0 ? "✓ (" + soLuong + ")" : "+");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlCover = new javax.swing.JPanel();
        lblIcon = new javax.swing.JLabel();
        pnlInfo = new javax.swing.JPanel();
        lblTen = new javax.swing.JLabel();
        lblTacGia = new javax.swing.JLabel();
        pnlBottom = new javax.swing.JPanel();
        lblStock = new javax.swing.JLabel();
        btnAdd = new javax.swing.JButton();

        setBackground(new java.awt.Color(255, 255, 255));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setPreferredSize(new java.awt.Dimension(215, 220));
        setLayout(new java.awt.BorderLayout(0, 8));

        pnlCover.setBackground(new java.awt.Color(239, 237, 248));
        pnlCover.setPreferredSize(new java.awt.Dimension(190, 96));
        pnlCover.setLayout(new java.awt.BorderLayout());

        lblIcon.setFont(new java.awt.Font("Segoe UI", 0, 32)); // NOI18N
        lblIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIcon.setText("📘");
        pnlCover.add(lblIcon, java.awt.BorderLayout.CENTER);

        add(pnlCover, java.awt.BorderLayout.NORTH);

        pnlInfo.setOpaque(false);
        pnlInfo.setLayout(new java.awt.GridLayout(2, 1));

        lblTen.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTen.setText("Tên sách");
        pnlInfo.add(lblTen);

        lblTacGia.setText("Tác giả");
        pnlInfo.add(lblTacGia);

        add(pnlInfo, java.awt.BorderLayout.CENTER);

        pnlBottom.setOpaque(false);
        pnlBottom.setLayout(new java.awt.BorderLayout(6, 0));

        lblStock.setText("Còn sách");
        pnlBottom.add(lblStock, java.awt.BorderLayout.WEST);

        btnAdd.setText("+");
        pnlBottom.add(btnAdd, java.awt.BorderLayout.EAST);

        add(pnlBottom, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JLabel lblIcon;
    private javax.swing.JLabel lblStock;
    private javax.swing.JLabel lblTacGia;
    private javax.swing.JLabel lblTen;
    private javax.swing.JPanel pnlBottom;
    private javax.swing.JPanel pnlCover;
    private javax.swing.JPanel pnlInfo;
    // End of variables declaration//GEN-END:variables
}
