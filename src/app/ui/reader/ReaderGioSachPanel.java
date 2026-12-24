package app.ui.reader;

import app.dao.GioSachDAO;
import app.model.GioSach;
import app.ui.PhanTrangPanel;
import app.ui.ReaderFrame;
import app.ui.Theme;
import app.util.Session;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.sql.SQLException;
import java.util.List;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

public class ReaderGioSachPanel extends javax.swing.JPanel {
    private final ReaderFrame parent;
    private final GioSachDAO gioDAO = new GioSachDAO();
    private final PhanTrangPanel<GioSach> pager;

    public ReaderGioSachPanel(ReaderFrame parent) {
        this.parent = parent;
        initComponents();
        lblTitle.setForeground(Theme.PRIMARY);
        lblSub.setForeground(Theme.MUTED);
        lblTrangThai.setForeground(Theme.MUTED);
        spSL.setPreferredSize(new Dimension(70, 28));
        Theme.styleTable(table);

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        pager = new PhanTrangPanel<>(table, model, (g, stt) -> new Object[]{
                stt, g.getMaHienThi(), g.getTenSach(), g.getTacGia(), g.getSoLuong(), g.getKhaDung(),
                "Bị từ chối".equals(g.getTrangThai()) && !g.getLyDoTuChoi().isEmpty()
                        ? "Bị từ chối (" + g.getLyDoTuChoi() + ")" : g.getTrangThai()});
        pnlTableCard.add(pager, BorderLayout.SOUTH);

        btnTim.addActionListener(e -> napGio());
        txtTim.addActionListener(e -> napGio());
        btnTiepTuc.addActionListener(e -> parent.navigate("search"));
        btnLichSu.addActionListener(e -> new LichSuDatSachDialog(parent).setVisible(true));
        btnDat.addActionListener(e -> moDatSach());
        btnLuu.addActionListener(e -> luuSL());
        btnXoa.addActionListener(e -> xoa());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) chonDong();
        });

        napGio();
    }

    private void napGio() {
        try {
            List<GioSach> ds = gioDAO.cuaDocGia(Session.getMaDG(), txtTim.getText());
            pager.setData(ds);
            int tong = ds.stream().mapToInt(GioSach::getSoLuong).sum();
            lblSub.setText(ds.isEmpty()
                    ? "Giỏ sách đang trống. Hãy chọn thêm sách để đặt trước."
                    : "Đang có " + ds.size() + " đầu sách (" + tong + " bản) trong giỏ.");
            btnDat.setEnabled(!ds.isEmpty());
            parent.capNhatGio();
            chonDong();
        } catch (SQLException e) {
            Theme.msgError(this, e.getMessage());
        }
    }

    private void chonDong() {
        GioSach g = pager.getSelectedItem();
        if (g == null) {
            lblTrangThai.setText(" ");
            btnLuu.setEnabled(false);
            btnXoa.setEnabled(false);
            return;
        }
        int max = Math.max(1, g.getKhaDung());
        spSL.setModel(new SpinnerNumberModel(Math.min(g.getSoLuong(), max), 1, max, 1));
        btnLuu.setEnabled(g.getKhaDung() > 0);
        btnXoa.setEnabled(true);
        lblTrangThai.setText(g.getTrangThai()
                + (g.getLyDoTuChoi().isEmpty() ? "" : " (" + g.getLyDoTuChoi() + ")")
                + " · còn " + g.getKhaDung() + " bản khả dụng");
    }

    private void luuSL() {
        GioSach g = pager.getSelectedItem();
        if (g == null) return;
        String loi = gioDAO.sua(g.getMaGio(), (Integer) spSL.getValue());
        parent.showFeedback(loi == null ? "Đã cập nhật số lượng trong giỏ." : loi);
        napGio();
    }

    private void xoa() {
        GioSach g = pager.getSelectedItem();
        if (g == null) return;
        if (!Theme.confirm(this, "Bỏ \"" + g.getTenSach() + "\" khỏi giỏ sách?")) return;
        String loi = gioDAO.xoa(g.getMaGio());
        parent.showFeedback(loi == null ? "Đã xóa khỏi giỏ sách." : loi);
        napGio();
    }

    private void moDatSach() {
        try {
            List<GioSach> ds = gioDAO.cuaDocGia(Session.getMaDG(), "");
            if (ds.isEmpty()) { Theme.msgInfo(this, "Giỏ sách đang trống."); return; }
            DangKyDatSachDialog dlg = new DangKyDatSachDialog(parent, ds);
            dlg.setVisible(true);
            if (dlg.isConfirmed()) {
                napGio();
                parent.showFeedback("Đã gửi yêu cầu đặt sách thành công!");
            }
        } catch (SQLException e) {
            Theme.msgError(this, e.getMessage());
        }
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
        btnTiepTuc = new javax.swing.JButton();
        btnLichSu = new javax.swing.JButton();
        btnDat = new javax.swing.JButton();
        pnlTableCard = new javax.swing.JPanel();
        scrTable = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        pnlEdit = new javax.swing.JPanel();
        lblSL = new javax.swing.JLabel();
        spSL = new javax.swing.JSpinner();
        btnLuu = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        lblTrangThai = new javax.swing.JLabel();

        setOpaque(false);
        setLayout(new java.awt.BorderLayout(0, 10));

        pnlHeader.setOpaque(false);
        pnlHeader.setLayout(new java.awt.GridLayout(2, 1));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTitle.setText("Giỏ sách của bạn");
        pnlHeader.add(lblTitle);

        lblSub.setText(" ");
        pnlHeader.add(lblSub);

        add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlCenter.setOpaque(false);
        pnlCenter.setLayout(new java.awt.BorderLayout(0, 8));

        pnlToolbar.setOpaque(false);
        pnlToolbar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));

        txtTim.setColumns(18);
        pnlToolbar.add(txtTim);

        btnTim.setText("Tìm");
        pnlToolbar.add(btnTim);

        btnTiepTuc.setText("Tiếp tục chọn sách");
        pnlToolbar.add(btnTiepTuc);

        btnLichSu.setText("Đơn đã đặt");
        pnlToolbar.add(btnLichSu);

        btnDat.setText("Đăng ký đặt sách");
        pnlToolbar.add(btnDat);

        pnlCenter.add(pnlToolbar, java.awt.BorderLayout.NORTH);

        pnlTableCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlTableCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        pnlTableCard.setLayout(new java.awt.BorderLayout());

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "STT", "Mã giỏ", "Tên sách", "Tác giả", "Số lượng", "Khả dụng", "Trạng thái"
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

        pnlCenter.add(pnlTableCard, java.awt.BorderLayout.CENTER);

        add(pnlCenter, java.awt.BorderLayout.CENTER);

        pnlEdit.setBackground(new java.awt.Color(255, 255, 255));
        pnlEdit.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        pnlEdit.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 5));

        lblSL.setText("Số lượng:");
        pnlEdit.add(lblSL);
        pnlEdit.add(spSL);

        btnLuu.setText("Cập nhật SL");
        pnlEdit.add(btnLuu);

        btnXoa.setText("Xóa khỏi giỏ");
        pnlEdit.add(btnXoa);

        lblTrangThai.setText(" ");
        pnlEdit.add(lblTrangThai);

        add(pnlEdit, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDat;
    private javax.swing.JButton btnLichSu;
    private javax.swing.JButton btnLuu;
    private javax.swing.JButton btnTiepTuc;
    private javax.swing.JButton btnTim;
    private javax.swing.JButton btnXoa;
    private javax.swing.JLabel lblSL;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JPanel pnlCenter;
    private javax.swing.JPanel pnlEdit;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlTableCard;
    private javax.swing.JPanel pnlToolbar;
    private javax.swing.JScrollPane scrTable;
    private javax.swing.JSpinner spSL;
    private javax.swing.JTable table;
    private javax.swing.JTextField txtTim;
    // End of variables declaration//GEN-END:variables
}
