package app.ui.reader;

import app.dao.DeXuatDAO;
import app.model.DeXuat;
import app.ui.PhanTrangPanel;
import app.ui.ReaderFrame;
import app.ui.Theme;
import app.util.Session;
import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

public class ReaderDeXuatPanel extends javax.swing.JPanel {
    private final ReaderFrame parent;
    private final DeXuatDAO dao = new DeXuatDAO();
    private final PhanTrangPanel<DeXuat> pager;
    private Integer maDangSua;

    public ReaderDeXuatPanel(ReaderFrame parent) {
        this.parent = parent;
        initComponents();
        lblTitle.setForeground(Theme.PRIMARY);
        lblSub.setForeground(Theme.MUTED);
        Theme.styleTable(table);

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        pager = new PhanTrangPanel<>(table, model, (d, stt) -> new Object[]{
                stt, "#" + d.getMaDX(), d.getTenSachDX(), d.getTacGiaSach(),
                d.getLyDoDX(), d.getTrangThai(), d.getLyDoTuChoi()});
        pnlTableCard.add(pager, BorderLayout.SOUTH);

        btnMoi.addActionListener(e -> taoMoi());
        btnGui.addActionListener(e -> luu());
        btnRut.addActionListener(e -> rut());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) chonDong();
        });
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) rut();
            }
        });

        napDanhSach();
    }

    private void napDanhSach() {
        try {
            var ds = dao.cuaDocGia(Session.getMaDG());
            pager.setData(ds);
            lblSub.setText(ds.isEmpty()
                    ? "Chưa có đề xuất nào. Nhập tên sách rồi bấm Gửi đề xuất."
                    : "Tổng " + ds.size() + " đề xuất · Nhấn đúp hoặc bấm Rút đề xuất với dòng Chờ xử lý.");
        } catch (SQLException e) {
            Theme.msgError(this, e.getMessage());
        }
    }

    private void taoMoi() {
        maDangSua = null;
        txtTen.setText("");
        txtTacGia.setText("");
        txtLyDo.setText("");
        txtTen.setEditable(true);
        txtTacGia.setEditable(true);
        txtLyDo.setEditable(true);
        btnGui.setText("Gửi đề xuất");
        btnGui.setEnabled(true);
        btnRut.setEnabled(false);
    }

    private void chonDong() {
        DeXuat d = pager.getSelectedItem();
        if (d == null) return;
        maDangSua = d.getMaDX();
        txtTen.setText(d.getTenSachDX());
        txtTacGia.setText(d.getTacGiaSach());
        txtLyDo.setText(d.getLyDoDX());
        boolean cho = "Chờ xử lý".equals(d.getTrangThai());
        txtTen.setEditable(cho);
        txtTacGia.setEditable(cho);
        txtLyDo.setEditable(cho);
        btnGui.setText(cho ? "Lưu thay đổi" : "Đã xử lý");
        btnGui.setEnabled(cho);
        btnRut.setEnabled(cho);
    }

    private void luu() {
        String loi = maDangSua == null
                ? dao.gui(Session.getMaDG(), txtTen.getText(), txtTacGia.getText(), txtLyDo.getText())
                : dao.sua(maDangSua, Session.getMaDG(), txtTen.getText(), txtTacGia.getText(), txtLyDo.getText());
        if (loi != null) { Theme.msgWarn(this, loi); return; }
        parent.showFeedback(maDangSua == null ? "Đã gửi đề xuất sách thành công." : "Đã cập nhật đề xuất.");
        taoMoi();
        napDanhSach();
    }

    private void rut() {
        DeXuat d = pager.getSelectedItem();
        if (d == null || !"Chờ xử lý".equals(d.getTrangThai())) return;
        if (!Theme.confirm(this, "Rút đề xuất \"" + d.getTenSachDX() + "\"?")) return;
        String loi = dao.rut(d.getMaDX(), Session.getMaDG());
        if (loi != null) { Theme.msgWarn(this, loi); return; }
        taoMoi();
        napDanhSach();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSub = new javax.swing.JLabel();
        pnlTableCard = new javax.swing.JPanel();
        scrTable = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        pnlForm = new javax.swing.JPanel();
        pnlFields = new javax.swing.JPanel();
        lblTen = new javax.swing.JLabel();
        txtTen = new javax.swing.JTextField();
        lblTacGia = new javax.swing.JLabel();
        txtTacGia = new javax.swing.JTextField();
        lblLyDo = new javax.swing.JLabel();
        txtLyDo = new javax.swing.JTextField();
        lblSpacer1 = new javax.swing.JLabel();
        lblSpacer2 = new javax.swing.JLabel();
        pnlBtns = new javax.swing.JPanel();
        btnMoi = new javax.swing.JButton();
        btnRut = new javax.swing.JButton();
        btnGui = new javax.swing.JButton();

        setOpaque(false);
        setLayout(new java.awt.BorderLayout(0, 10));

        pnlHeader.setOpaque(false);
        pnlHeader.setLayout(new java.awt.GridLayout(2, 1));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTitle.setText("Đề xuất bổ sung sách");
        pnlHeader.add(lblTitle);

        lblSub.setText("Đề xuất sách chưa có trong thư viện");
        pnlHeader.add(lblSub);

        add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlTableCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlTableCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        pnlTableCard.setLayout(new java.awt.BorderLayout());

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "STT", "Mã DX", "Tên sách đề xuất", "Tác giả", "Lý do đề xuất", "Trạng thái", "Lý do từ chối"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrTable.setViewportView(table);

        pnlTableCard.add(scrTable, java.awt.BorderLayout.CENTER);

        add(pnlTableCard, java.awt.BorderLayout.CENTER);

        pnlForm.setBackground(new java.awt.Color(255, 255, 255));
        pnlForm.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        pnlForm.setLayout(new java.awt.BorderLayout(0, 8));

        pnlFields.setOpaque(false);
        pnlFields.setLayout(new java.awt.GridLayout(2, 4, 8, 6));

        lblTen.setText("Tên sách đề xuất (*):");
        pnlFields.add(lblTen);
        pnlFields.add(txtTen);

        lblTacGia.setText("Tác giả:");
        pnlFields.add(lblTacGia);
        pnlFields.add(txtTacGia);

        lblLyDo.setText("Lý do đề xuất:");
        pnlFields.add(lblLyDo);
        pnlFields.add(txtLyDo);
        pnlFields.add(lblSpacer1);
        pnlFields.add(lblSpacer2);

        pnlForm.add(pnlFields, java.awt.BorderLayout.CENTER);

        pnlBtns.setOpaque(false);
        pnlBtns.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnMoi.setText("Tạo mới");
        pnlBtns.add(btnMoi);

        btnRut.setText("Rút đề xuất");
        pnlBtns.add(btnRut);

        btnGui.setText("Gửi đề xuất");
        pnlBtns.add(btnGui);

        pnlForm.add(pnlBtns, java.awt.BorderLayout.SOUTH);

        add(pnlForm, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnGui;
    private javax.swing.JButton btnMoi;
    private javax.swing.JButton btnRut;
    private javax.swing.JLabel lblLyDo;
    private javax.swing.JLabel lblSpacer1;
    private javax.swing.JLabel lblSpacer2;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTacGia;
    private javax.swing.JLabel lblTen;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlBtns;
    private javax.swing.JPanel pnlFields;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlTableCard;
    private javax.swing.JScrollPane scrTable;
    private javax.swing.JTable table;
    private javax.swing.JTextField txtLyDo;
    private javax.swing.JTextField txtTacGia;
    private javax.swing.JTextField txtTen;
    // End of variables declaration//GEN-END:variables
}
