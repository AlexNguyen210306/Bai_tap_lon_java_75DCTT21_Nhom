package app.ui.reader;

import app.dao.GioSachDAO;
import app.model.Sach;
import app.ui.Theme;
import app.util.Session;
import java.awt.Color;
import java.awt.Frame;
import javax.swing.SpinnerNumberModel;

public class ThongTinSachDialog extends javax.swing.JDialog {
    private boolean openCart;

    public ThongTinSachDialog(Frame owner, Sach sach) {
        super(owner, true);
        initComponents();
        setLocationRelativeTo(owner);
        lblTitle.setForeground(Theme.PRIMARY);
        lblTitle.setText(sach.getTenSach());
        valMa.setText(String.valueOf(sach.getMaSach()));
        valTL.setText(sach.getTenTL());
        valTG.setText(sach.getTenTG());
        valNXB.setText(sach.getTenNXB());
        valNam.setText(sach.getNamXuatBan() == null ? "—" : String.valueOf(sach.getNamXuatBan()));
        valSL.setText(String.valueOf(sach.getKhaDung()));
        valTT.setText(sach.getTinhTrangHienThi());

        spSL.setModel(new SpinnerNumberModel(1, 1, Math.max(1, sach.getKhaDung()), 1));
        btnAdd.setEnabled(sach.coTheMuon());
        lblMsg.setForeground(Theme.MUTED);
        lblMsg.setText(sach.coTheMuon()
                ? "Thêm vào giỏ rồi mở Giỏ sách để xác nhận đặt."
                : "Sách hiện không có bản khả dụng.");

        btnAdd.addActionListener(e -> {
            String loi = new GioSachDAO().them(Session.getMaDG(), sach.getMaSach(), (Integer) spSL.getValue());
            lblMsg.setText(loi == null ? "Đã thêm " + spSL.getValue() + " bản vào giỏ sách." : loi);
            lblMsg.setForeground(loi == null ? new Color(28, 120, 60) : Theme.DANGER);
        });
        btnCart.addActionListener(e -> { openCart = true; dispose(); });
        btnClose.addActionListener(e -> dispose());
    }

    public boolean isOpenCart() { return openCart; }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlRoot = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        pnlInfo = new javax.swing.JPanel();
        lbl1 = new javax.swing.JLabel();
        valMa = new javax.swing.JLabel();
        lbl2 = new javax.swing.JLabel();
        valTL = new javax.swing.JLabel();
        lbl3 = new javax.swing.JLabel();
        valTG = new javax.swing.JLabel();
        lbl4 = new javax.swing.JLabel();
        valNXB = new javax.swing.JLabel();
        lbl5 = new javax.swing.JLabel();
        valNam = new javax.swing.JLabel();
        lbl6 = new javax.swing.JLabel();
        valSL = new javax.swing.JLabel();
        lbl7 = new javax.swing.JLabel();
        valTT = new javax.swing.JLabel();
        lbl8 = new javax.swing.JLabel();
        spSL = new javax.swing.JSpinner();
        pnlSouth = new javax.swing.JPanel();
        lblMsg = new javax.swing.JLabel();
        pnlBtns = new javax.swing.JPanel();
        btnAdd = new javax.swing.JButton();
        btnCart = new javax.swing.JButton();
        btnClose = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Thông tin sách");
        setModal(true);
        setResizable(false);

        pnlRoot.setBackground(new java.awt.Color(255, 255, 255));
        pnlRoot.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 22, 18, 22));
        pnlRoot.setLayout(new java.awt.BorderLayout(0, 12));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        lblTitle.setText("Tên sách");
        pnlRoot.add(lblTitle, java.awt.BorderLayout.NORTH);

        pnlInfo.setOpaque(false);
        pnlInfo.setLayout(new java.awt.GridLayout(8, 2, 10, 6));

        lbl1.setText("Mã sách:");
        pnlInfo.add(lbl1);

        valMa.setText("-");
        pnlInfo.add(valMa);

        lbl2.setText("Thể loại:");
        pnlInfo.add(lbl2);

        valTL.setText("-");
        pnlInfo.add(valTL);

        lbl3.setText("Tác giả:");
        pnlInfo.add(lbl3);

        valTG.setText("-");
        pnlInfo.add(valTG);

        lbl4.setText("Nhà xuất bản:");
        pnlInfo.add(lbl4);

        valNXB.setText("-");
        pnlInfo.add(valNXB);

        lbl5.setText("Năm xuất bản:");
        pnlInfo.add(lbl5);

        valNam.setText("-");
        pnlInfo.add(valNam);

        lbl6.setText("Số lượng khả dụng:");
        pnlInfo.add(lbl6);

        valSL.setText("-");
        pnlInfo.add(valSL);

        lbl7.setText("Tình trạng:");
        pnlInfo.add(lbl7);

        valTT.setText("-");
        pnlInfo.add(valTT);

        lbl8.setText("Số lượng muốn thêm:");
        pnlInfo.add(lbl8);
        pnlInfo.add(spSL);

        pnlRoot.add(pnlInfo, java.awt.BorderLayout.CENTER);

        pnlSouth.setOpaque(false);
        pnlSouth.setLayout(new java.awt.BorderLayout(0, 8));

        lblMsg.setText(" ");
        pnlSouth.add(lblMsg, java.awt.BorderLayout.NORTH);

        pnlBtns.setOpaque(false);
        pnlBtns.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnAdd.setText("Thêm vào giỏ");
        pnlBtns.add(btnAdd);

        btnCart.setText("Xem giỏ sách");
        pnlBtns.add(btnCart);

        btnClose.setText("Đóng");
        pnlBtns.add(btnClose);

        pnlSouth.add(pnlBtns, java.awt.BorderLayout.SOUTH);

        pnlRoot.add(pnlSouth, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlRoot, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnCart;
    private javax.swing.JButton btnClose;
    private javax.swing.JLabel lbl1;
    private javax.swing.JLabel lbl2;
    private javax.swing.JLabel lbl3;
    private javax.swing.JLabel lbl4;
    private javax.swing.JLabel lbl5;
    private javax.swing.JLabel lbl6;
    private javax.swing.JLabel lbl7;
    private javax.swing.JLabel lbl8;
    private javax.swing.JLabel lblMsg;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlBtns;
    private javax.swing.JPanel pnlInfo;
    private javax.swing.JPanel pnlRoot;
    private javax.swing.JPanel pnlSouth;
    private javax.swing.JSpinner spSL;
    private javax.swing.JLabel valMa;
    private javax.swing.JLabel valNXB;
    private javax.swing.JLabel valNam;
    private javax.swing.JLabel valSL;
    private javax.swing.JLabel valTG;
    private javax.swing.JLabel valTL;
    private javax.swing.JLabel valTT;
    // End of variables declaration//GEN-END:variables
}
