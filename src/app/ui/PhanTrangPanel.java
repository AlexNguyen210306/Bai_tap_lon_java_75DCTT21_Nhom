package app.ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Bo phan trang 10 dong/trang dung chung cho JTable (tuong duong BangPhanTrang ben C#).
 */
public class PhanTrangPanel<T> extends JPanel {
    private static final int PAGE_SIZE = 10;

    private final DefaultTableModel model;
    private final JTable table;
    private final RowMapper<T> mapper;
    private final JLabel lblInfo = Theme.label("Hiển thị 0 - 0 / 0 mục", 12, false, Theme.MUTED);
    private final JButton btnPrev = Theme.secondaryButton("‹ Trước");
    private final JButton btnPage = Theme.secondaryButton("1");
    private final JButton btnNext = Theme.secondaryButton("Sau ›");

    private List<T> data = new ArrayList<>();
    private int page = 0;

    public interface RowMapper<T> {
        Object[] toRow(T item, int stt);
    }

    public PhanTrangPanel(JTable table, DefaultTableModel model, RowMapper<T> mapper) {
        this.table = table;
        this.model = model;
        this.mapper = mapper;

        setLayout(new BorderLayout(8, 0));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setOpaque(false);
        right.add(btnPrev);
        right.add(btnPage);
        right.add(btnNext);

        add(lblInfo, BorderLayout.WEST);
        add(right, BorderLayout.EAST);

        btnPrev.addActionListener(e -> move(-1));
        btnNext.addActionListener(e -> move(1));
        btnPage.addActionListener(e -> jumpPrompt());
    }

    public void setData(List<T> items) {
        this.data = items == null ? new ArrayList<>() : new ArrayList<>(items);
        this.page = 0;
        render();
    }

    public T getSelectedItem() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return null;
        int idx = page * PAGE_SIZE + viewRow;
        return (idx >= 0 && idx < data.size()) ? data.get(idx) : null;
    }

    public List<T> getCurrentPageItems() {
        int start = page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, data.size());
        return data.subList(start, end);
    }

    private void move(int delta) {
        int totalPages = Math.max(1, (data.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        int next = Math.max(0, Math.min(totalPages - 1, page + delta));
        if (next != page) {
            page = next;
            render();
        }
    }

    private void jumpPrompt() {
        int totalPages = Math.max(1, (data.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        String s = Theme.input(this, "Nhập số trang (1 - " + totalPages + "):", String.valueOf(page + 1));
        if (s == null) return;
        try {
            int p = Integer.parseInt(s.trim());
            page = Math.max(0, Math.min(totalPages - 1, p - 1));
            render();
        } catch (NumberFormatException ignored) {
        }
    }

    private void render() {
        model.setRowCount(0);
        int start = page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, data.size());
        for (int i = start; i < end; i++) {
            model.addRow(mapper.toRow(data.get(i), i + 1));
        }
        int totalPages = Math.max(1, (data.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        lblInfo.setText("Hiển thị " + (data.isEmpty() ? 0 : start + 1) + " - " + end + " / " + data.size() + " mục");
        btnPage.setText(String.valueOf(page + 1));
        btnPrev.setEnabled(page > 0);
        btnNext.setEnabled(page < totalPages - 1);
    }
}
