package yeu_cau_cua_doc_gia;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

public class YeuCauCuaDocGia {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame cuaSo = new JFrame("Yêu cầu của độc giả");
            JTabbedPane tab = new JTabbedPane();
            tab.addTab("Giỏ sách", new GioSachPanel());
            tab.addTab("Đặt sách", new DatSachPanel());
            tab.addTab("Đề xuất sách", new DeXuatPanel());
            cuaSo.setContentPane(tab);
            cuaSo.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            cuaSo.setSize(900, 550);
            cuaSo.setLocationRelativeTo(null);
            cuaSo.setVisible(true);
        });
    }
}
