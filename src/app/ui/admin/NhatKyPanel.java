package app.ui.admin;

import app.dao.NhatKyDAO;
import app.model.NhatKy;
import app.ui.PhanTrangPanel;
import app.ui.Theme;
import java.awt.BorderLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.table.DefaultTableModel;

public class NhatKyPanel extends javax.swing.JPanel {
    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private final NhatKyDAO dao = new NhatKyDAO();
    private final PhanTrangPanel<NhatKy> pager;
    private List<NhatKy> currentData = new ArrayList<>();

    public NhatKyPanel() {
        initComponents();
        lblTitle.setForeground(Theme.PRIMARY);
        lblSub.setForeground(Theme.MUTED);
        Theme.styleTable(table);

        txtTu.setText(LocalDate.now().minusMonths(6).toString());
        txtDen.setText(LocalDate.now().toString());

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        pager = new PhanTrangPanel<>(table, model, (nk, stt) -> new Object[]{
                stt, nk.getMaNK(), nk.getThoiGian() == null ? "" : nk.getThoiGian().format(DT_FMT),
                nk.getTenDangNhap(), nk.getVaiTro(), nk.getHanhDong(), nk.getBangTacDong(),
                nk.getMaDoiTuong() == null ? "" : nk.getMaDoiTuong(), nk.getChiTiet()});
        pnlTableCard.add(pager, BorderLayout.SOUTH);

        btnLoc.addActionListener(e -> loadData());
        txtTim.addActionListener(e -> loadData());
        cboVaiTro.addActionListener(e -> loadData());
        cboBang.addActionListener(e -> loadData());
        btnLamMoi.addActionListener(e -> {
            txtTim.setText("");
            cboVaiTro.setSelectedIndex(0);
            cboBang.setSelectedIndex(0);
            txtTu.setText(LocalDate.now().minusMonths(6).toString());
            txtDen.setText(LocalDate.now().toString());
            loadData();
        });
        btnCopy.addActionListener(e -> saoChep());
        btnCsv.addActionListener(e -> xuatCsv());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                NhatKy nk = pager.getSelectedItem();
                if (nk != null) {
                    txtChiTiet.setText((nk.getThoiGian() == null ? "" : nk.getThoiGian().format(DT_FMT))
                            + " | " + nk.getTenDangNhap() + " (" + nk.getVaiTro() + ")"
                            + " | " + nk.getHanhDong() + " | " + nk.getBangTacDong()
                            + (nk.getMaDoiTuong() == null ? "" : " #" + nk.getMaDoiTuong())
                            + "\n" + nk.getChiTiet());
                }
            }
        });

        loadData();
    }

    public void loadData() {
        try {
            LocalDate tu = LocalDate.parse(txtTu.getText().trim());
            LocalDate den = LocalDate.parse(txtDen.getText().trim());
            if (den.isBefore(tu)) { Theme.msgWarn(this, "Ngày kết thúc phải sau ngày bắt đầu."); return; }
            currentData = dao.timKiem(tu, den, String.valueOf(cboVaiTro.getSelectedItem()),
                    String.valueOf(cboBang.getSelectedItem()), null, txtTim.getText());
            pager.setData(currentData);
            lblSub.setText("Tổng " + currentData.size() + " dòng nhật ký · Chỉ đọc, không sửa/xóa");
        } catch (SQLException e) {
            Theme.msgError(this, e.getMessage());
        } catch (Exception e) {
            Theme.msgWarn(this, "Định dạng ngày lọc: yyyy-MM-dd");
        }
    }

    private void saoChep() {
        String text = txtChiTiet.getText().trim();
        if (text.isEmpty()) { Theme.msgInfo(this, "Chọn một dòng nhật ký trước."); return; }
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
        Theme.msgInfo(this, "Đã sao chép vào clipboard.");
    }

    private void xuatCsv() {
        if (currentData.isEmpty()) { Theme.msgInfo(this, "Không có dữ liệu để xuất."); return; }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("NhatKy.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (OutputStreamWriter w = new OutputStreamWriter(new FileOutputStream(fc.getSelectedFile()), StandardCharsets.UTF_8)) {
            w.write('\uFEFF');
            w.write("STT,Mã NK,Thời gian,Tài khoản,Vai trò,Hành động,Bảng,Mã ĐT,Chi tiết\n");
            for (int i = 0; i < currentData.size(); i++) {
                NhatKy nk = currentData.get(i);
                w.write(csv(String.valueOf(i + 1)) + "," + csv(String.valueOf(nk.getMaNK())) + ","
                        + csv(nk.getThoiGian() == null ? "" : nk.getThoiGian().format(DT_FMT)) + ","
                        + csv(nk.getTenDangNhap()) + "," + csv(nk.getVaiTro()) + ","
                        + csv(nk.getHanhDong()) + "," + csv(nk.getBangTacDong()) + ","
                        + csv(nk.getMaDoiTuong() == null ? "" : String.valueOf(nk.getMaDoiTuong())) + ","
                        + csv(nk.getChiTiet()) + "\n");
            }
            Theme.msgInfo(this, "Đã xuất " + currentData.size() + " dòng nhật ký.");
        } catch (Exception e) {
            Theme.msgError(this, "Không lưu được file: " + e.getMessage());
        }
    }

    private String csv(String s) {
        String v = s == null ? "" : s;
        return "\"" + v.replace("\"", "\"\"") + "\"";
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
        cboVaiTro = new javax.swing.JComboBox<>();
        cboBang = new javax.swing.JComboBox<>();
        lblTu = new javax.swing.JLabel();
        txtTu = new javax.swing.JTextField();
        lblDen = new javax.swing.JLabel();
        txtDen = new javax.swing.JTextField();
        btnLoc = new javax.swing.JButton();
        btnCopy = new javax.swing.JButton();
        btnCsv = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        pnlTableCard = new javax.swing.JPanel();
        scrTable = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        pnlDetail = new javax.swing.JPanel();
        lblDetail = new javax.swing.JLabel();
        scrDetail = new javax.swing.JScrollPane();
        txtChiTiet = new javax.swing.JTextArea();

        setOpaque(false);
        setLayout(new java.awt.BorderLayout(0, 10));

        pnlHeader.setOpaque(false);
        pnlHeader.setLayout(new java.awt.GridLayout(2, 1));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTitle.setText("Nhật ký hoạt động");
        pnlHeader.add(lblTitle);

        lblSub.setText("Chỉ đọc — không sửa/xóa");
        pnlHeader.add(lblSub);

        add(pnlHeader, java.awt.BorderLayout.NORTH);

        pnlCenter.setOpaque(false);
        pnlCenter.setLayout(new java.awt.BorderLayout(0, 8));

        pnlToolbar.setOpaque(false);
        pnlToolbar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 0));

        txtTim.setColumns(12);
        pnlToolbar.add(txtTim);

        cboVaiTro.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả vai trò", "Quản trị viên", "Thủ thư", "Độc giả" }));
        pnlToolbar.add(cboVaiTro);

        cboBang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả bảng", "TaiKhoan", "DocGia", "TheLoai", "TacGia", "NhaXuatBan", "KhoSach", "PhieuMuon", "PhieuTra", "ViPham", "DeXuat", "GioSach", "DatSach" }));
        pnlToolbar.add(cboBang);

        lblTu.setText("Từ:");
        pnlToolbar.add(lblTu);

        txtTu.setColumns(8);
        pnlToolbar.add(txtTu);

        lblDen.setText("Đến:");
        pnlToolbar.add(lblDen);

        txtDen.setColumns(8);
        pnlToolbar.add(txtDen);

        btnLoc.setText("Lọc");
        pnlToolbar.add(btnLoc);

        btnCopy.setText("Sao chép");
        pnlToolbar.add(btnCopy);

        btnCsv.setText("Xuất CSV");
        pnlToolbar.add(btnCsv);

        btnLamMoi.setText("Làm mới");
        pnlToolbar.add(btnLamMoi);

        pnlCenter.add(pnlToolbar, java.awt.BorderLayout.NORTH);

        pnlTableCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlTableCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        pnlTableCard.setLayout(new java.awt.BorderLayout());

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "STT", "Mã NK", "Thời gian", "Tài khoản", "Vai trò", "Hành động", "Bảng", "Mã ĐT", "Nội dung"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrTable.setViewportView(table);

        pnlTableCard.add(scrTable, java.awt.BorderLayout.CENTER);

        pnlCenter.add(pnlTableCard, java.awt.BorderLayout.CENTER);

        add(pnlCenter, java.awt.BorderLayout.CENTER);

        pnlDetail.setBackground(new java.awt.Color(255, 255, 255));
        pnlDetail.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        pnlDetail.setLayout(new java.awt.BorderLayout(0, 6));

        lblDetail.setText("Chi tiết dòng đã chọn");
        pnlDetail.add(lblDetail, java.awt.BorderLayout.NORTH);

        txtChiTiet.setEditable(false);
        txtChiTiet.setColumns(40);
        txtChiTiet.setLineWrap(true);
        txtChiTiet.setRows(3);
        txtChiTiet.setWrapStyleWord(true);
        scrDetail.setViewportView(txtChiTiet);

        pnlDetail.add(scrDetail, java.awt.BorderLayout.CENTER);

        add(pnlDetail, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCopy;
    private javax.swing.JButton btnCsv;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnLoc;
    private javax.swing.JComboBox<String> cboBang;
    private javax.swing.JComboBox<String> cboVaiTro;
    private javax.swing.JLabel lblDen;
    private javax.swing.JLabel lblDetail;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTu;
    private javax.swing.JPanel pnlCenter;
    private javax.swing.JPanel pnlDetail;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlTableCard;
    private javax.swing.JPanel pnlToolbar;
    private javax.swing.JScrollPane scrDetail;
    private javax.swing.JScrollPane scrTable;
    private javax.swing.JTable table;
    private javax.swing.JTextArea txtChiTiet;
    private javax.swing.JTextField txtDen;
    private javax.swing.JTextField txtTim;
    private javax.swing.JTextField txtTu;
    // End of variables declaration//GEN-END:variables
}
