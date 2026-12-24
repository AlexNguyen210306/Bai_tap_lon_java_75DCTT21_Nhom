package app.ui;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Bang mau, font va cac ham tao component theo giao dien LibHub.
 */
public class Theme {
    public static final Color CANVAS = Color.decode("#F7F7FC");
    public static final Color SURFACE = Color.WHITE;
    public static final Color INK = Color.decode("#26243F");
    public static final Color MUTED = Color.decode("#63607B");
    public static final Color PRIMARY = Color.decode("#231F5C");
    public static final Color PRIMARY_HOVER = Color.decode("#1A1648");
    public static final Color SOFT = Color.decode("#EFEDF8");
    public static final Color BORDER = Color.decode("#DEDCEB");
    public static final Color DANGER = Color.decode("#AB3535");
    public static final Color ACCENT = Color.decode("#D2CBF2");

    public static Font font(float size) {
        return new Font("Segoe UI", Font.PLAIN, Math.round(size));
    }

    public static Font fontBold(float size) {
        return new Font("Segoe UI", Font.BOLD, Math.round(size));
    }

    public static JButton primaryButton(String text) {
        JButton b = new RoundedButton(text, PRIMARY, Color.WHITE, PRIMARY, PRIMARY_HOVER);
        b.setFont(fontBold(13));
        return b;
    }

    public static JButton secondaryButton(String text) {
        JButton b = new RoundedButton(text, SURFACE, INK, BORDER, SOFT);
        b.setFont(font(13));
        return b;
    }

    public static JButton dangerButton(String text) {
        JButton b = new RoundedButton(text, SOFT, DANGER, BORDER, new Color(250, 232, 232));
        b.setFont(font(13));
        return b;
    }

    public static JButton navButton(String text) {
        NavButton b = new NavButton(text);
        return b;
    }

    public static JTextField textField() {
        JTextField tf = new JTextField();
        tf.setFont(font(13));
        tf.setForeground(INK);
        tf.setBackground(SURFACE);
        tf.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(6, 10, 6, 10)));
        tf.setPreferredSize(new Dimension(180, 34));
        return tf;
    }

    public static JPasswordField passwordField() {
        JPasswordField pf = new JPasswordField();
        pf.setFont(font(13));
        pf.setForeground(INK);
        pf.setBackground(SURFACE);
        pf.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(6, 10, 6, 10)));
        pf.setPreferredSize(new Dimension(180, 34));
        return pf;
    }

    public static JComboBox<Object> comboBox(Object... items) {
        JComboBox<Object> cb = new JComboBox<>(items);
        cb.setFont(font(13));
        cb.setBackground(SURFACE);
        cb.setForeground(INK);
        cb.setPreferredSize(new Dimension(180, 34));
        return cb;
    }

    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(SURFACE);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(14, 16, 14, 16)));
        return p;
    }

    public static JLabel label(String text, float size, boolean bold, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(bold ? fontBold(size) : font(size));
        l.setForeground(color);
        return l;
    }

    public static void styleTable(JTable table) {
        table.setFont(font(13));
        table.setForeground(INK);
        table.setBackground(SURFACE);
        table.setRowHeight(32);
        table.setGridColor(BORDER);
        table.setSelectionBackground(SOFT);
        table.setSelectionForeground(INK);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);

        JTableHeader header = table.getTableHeader();
        header.setFont(fontBold(13));
        header.setBackground(CANVAS);
        header.setForeground(INK);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        header.setBorder(new LineBorder(BORDER, 1));

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer();
        cellRenderer.setBorder(new EmptyBorder(0, 8, 0, 8));
        table.setDefaultRenderer(Object.class, (t, val, sel, focus, row, col) -> {
            Component c = cellRenderer.getTableCellRendererComponent(t, val, sel, focus, row, col);
            if (!sel) c.setBackground(row % 2 == 0 ? SURFACE : new Color(251, 251, 254));
            return c;
        });
    }

    public static JPanel pageHeader(String title, JLabel subtitleLabel) {
        JPanel p = new JPanel(new BorderLayout(8, 2));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 0, 10, 0));
        JLabel t = label(title, 20, true, PRIMARY);
        subtitleLabel.setFont(font(12));
        subtitleLabel.setForeground(MUTED);
        p.add(t, BorderLayout.NORTH);
        p.add(subtitleLabel, BorderLayout.SOUTH);
        return p;
    }

    public static void msgInfo(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void msgWarn(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Cảnh báo", JOptionPane.WARNING_MESSAGE);
    }

    public static void msgError(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String msg) {
        return JOptionPane.showConfirmDialog(parent, msg, "Xác nhận",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public static String input(Component parent, String msg, String defaultVal) {
        return JOptionPane.showInputDialog(parent, msg, defaultVal == null ? "" : defaultVal);
    }

    /** Nut bo goc giong LibHubButton. */
    private static class RoundedButton extends JButton {
        private final Color bg;
        private final Color fg;
        private final Color border;
        private final Color hover;
        private boolean isHover;

        RoundedButton(String text, Color bg, Color fg, Color border, Color hover) {
            super(text);
            this.bg = bg;
            this.fg = fg;
            this.border = border;
            this.hover = hover;
            setOpaque(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorder(new EmptyBorder(7, 14, 7, 14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setForeground(fg);
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e) { isHover = true; repaint(); }
                @Override public void mouseExited(java.awt.event.MouseEvent e) { isHover = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = !isEnabled() ? new Color(235, 235, 240) : (isHover ? hover : bg);
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 8, 8));
            if (border != null) {
                g2.setColor(border);
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2, getHeight() - 2, 8, 8));
            }
            setForeground(isEnabled() ? fg : MUTED);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Nut menu sidebar ho tro trang thai dang chon (Selected). */
    public static class NavButton extends JButton {
        private boolean selected;
        private boolean hovered;

        public NavButton(String text) {
            super(text);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(font(13));
            setOpaque(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorder(new EmptyBorder(9, 14, 9, 14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setPreferredSize(new Dimension(210, 38));
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(java.awt.event.MouseEvent e) { hovered = false; repaint(); }
            });
        }

        public void setSelectedNav(boolean selected) {
            this.selected = selected;
            setFont(selected ? fontBold(13) : font(13));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (selected) {
                g2.setColor(PRIMARY);
                g2.fill(new RoundRectangle2D.Float(4, 2, getWidth() - 8, getHeight() - 4, 8, 8));
                setForeground(Color.WHITE);
            } else if (hovered) {
                g2.setColor(SOFT);
                g2.fill(new RoundRectangle2D.Float(4, 2, getWidth() - 8, getHeight() - 4, 8, 8));
                setForeground(INK);
            } else {
                setForeground(INK);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
