package app.ui.admin;

import app.dao.DanhMucDAO;
import app.model.NhaXuatBan;
import app.model.TacGia;
import app.model.TheLoai;
import app.ui.Theme;
import java.awt.Window;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.SpinnerNumberModel;

public class TaoSachDialog extends javax.swing.JDialog {
    private boolean confirmed;

    public TaoSachDialog(Window owner, String tenSach) {
        super(owner, DEFAULT_MODALITY_TYPE);
        initComponents();
        setLocationRelativeTo(owner);
        txtTen.setText(tenSach);
        int year = LocalDate.now().getYear();
        spNam.setModel(new SpinnerNumberModel(year, 1900, year + 1, 1));
        spSL.setModel(new SpinnerNumberModel(5, 1, 10000, 1));

        try {
            DanhMucDAO dao = new DanhMucDAO();
            for (TheLoai x : dao.layTheLoai("")) cboTL.addItem(x);
            for (TacGia x : dao.layTacGia("")) cboTG.addItem(x);
            for (NhaXuatBan x : dao.layNXB("")) cboNXB.addItem(x);
        } catch (SQLException e) {
            Theme.msgError(this, e.getMessage());
        }

        btnHuy.addActionListener(e -> dispose());
        btnTao.addActionListener(e -> { confirmed = true; dispose(); });
    }

    public boolean isConfirmed() { return confirmed; }
    public Integer getMaTL() { return cboTL.getSelectedItem() instanceof TheLoai x ? x.getMaTL() : null; }
    public Integer getMaTG() { return cboTG.getSelectedItem() instanceof TacGia x ? x.getMaTG() : null; }
    public Integer getMaNXB() { return cboNXB.getSelectedItem() instanceof NhaXuatBan x ? x.getMaNXB() : null; }
    public int getNamXB() { return (Integer) spNam.getValue(); }
    public int getSoLuong() { return (Integer) spSL.getValue(); }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlRoot = new javax.swing.JPanel();
        pnlForm = new javax.swing.JPanel();
        lblTen = new javax.swing.JLabel();
        txtTen = new javax.swing.JTextField();
        lblTL = new javax.swing.JLabel();
        cboTL = new javax.swing.JComboBox<>();
        lblTG = new javax.swing.JLabel();
        cboTG = new javax.swing.JComboBox<>();
        lblNXB = new javax.swing.JLabel();
        cboNXB = new javax.swing.JComboBox<>();
        lblNam = new javax.swing.JLabel();
        spNam = new javax.swing.JSpinner();
        lblSL = new javax.swing.JLabel();
        spSL = new javax.swing.JSpinner();
        pnlBtns = new javax.swing.JPanel();
        btnHuy = new javax.swing.JButton();
        btnTao = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Tạo đầu sách từ đề xuất");
        setModal(true);
        setResizable(false);

        pnlRoot.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        pnlRoot.setLayout(new java.awt.BorderLayout(0, 10));

        pnlForm.setLayout(new java.awt.GridLayout(6, 2, 8, 8));

        lblTen.setText("Tên sách:");
        pnlForm.add(lblTen);

        txtTen.setEditable(false);
        txtTen.setColumns(20);
        pnlForm.add(txtTen);

        lblTL.setText("Thể loại:");
        pnlForm.add(lblTL);
        pnlForm.add(cboTL);

        lblTG.setText("Tác giả:");
        pnlForm.add(lblTG);
        pnlForm.add(cboTG);

        lblNXB.setText("Nhà xuất bản:");
        pnlForm.add(lblNXB);
        pnlForm.add(cboNXB);

        lblNam.setText("Năm xuất bản:");
        pnlForm.add(lblNam);
        pnlForm.add(spNam);

        lblSL.setText("Số lượng:");
        pnlForm.add(lblSL);
        pnlForm.add(spSL);

        pnlRoot.add(pnlForm, java.awt.BorderLayout.CENTER);

        pnlBtns.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));

        btnHuy.setText("Hủy");
        pnlBtns.add(btnHuy);

        btnTao.setText("Tạo đầu sách");
        pnlBtns.add(btnTao);

        pnlRoot.add(pnlBtns, java.awt.BorderLayout.SOUTH);

        getContentPane().add(pnlRoot, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHuy;
    private javax.swing.JButton btnTao;
    private javax.swing.JComboBox<NhaXuatBan> cboNXB;
    private javax.swing.JComboBox<TacGia> cboTG;
    private javax.swing.JComboBox<TheLoai> cboTL;
    private javax.swing.JLabel lblNam;
    private javax.swing.JLabel lblNXB;
    private javax.swing.JLabel lblSL;
    private javax.swing.JLabel lblTG;
    private javax.swing.JLabel lblTL;
    private javax.swing.JLabel lblTen;
    private javax.swing.JPanel pnlBtns;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlRoot;
    private javax.swing.JSpinner spNam;
    private javax.swing.JSpinner spSL;
    private javax.swing.JTextField txtTen;
    // End of variables declaration//GEN-END:variables
}
