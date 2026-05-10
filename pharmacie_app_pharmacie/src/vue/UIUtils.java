package vue;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

public final class UIUtils {

    private UIUtils() {}

    public static JButton button(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(MainFrame.FONT_BODY);
        b.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        return b;
    }

    public static JButton ghostButton(String text, Color fg, int size) {
        JButton b = new JButton(text);
        b.setBackground(Color.WHITE);
        b.setForeground(fg);
        b.setFont(new Font("SansSerif", Font.PLAIN, size));
        b.setBorder(BorderFactory.createLineBorder(fg));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        return b;
    }

    public static JButton actionButton(String text, Color accent, int size) {
        return button(text, accent);
    }

    public static JButton iconButton(String icon, String label, Color bg, Color fg, int size) {
        return button(icon.isEmpty() ? label : icon + " " + label, bg);
    }

    public static JButton dangerButton(String text, int size) {
        return button("✕ " + text, MainFrame.ACCENT_RED);
    }

    public static JPanel toolbar(JButton... buttons) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        p.setOpaque(false);
        for (JButton b : buttons) p.add(b);
        return p;
    }

    public static JTextField searchField(String placeholder) {
        JTextField f = new JTextField(18);
        f.setFont(MainFrame.FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.BORDER_COLOR),
            BorderFactory.createEmptyBorder(5, 9, 5, 9)));
        f.setToolTipText(placeholder);
        return f;
    }

    public static void styleTable(JTable t) {
        t.setRowHeight(30);
        t.setGridColor(new Color(0xE0, 0xE0, 0xE0));
        t.setBackground(Color.WHITE);
        t.setForeground(MainFrame.TEXT_PRIMARY);
        t.setFont(MainFrame.FONT_BODY);
        t.setSelectionBackground(MainFrame.PRIMARY_PALE);
        t.setSelectionForeground(MainFrame.PRIMARY_DARK);
        t.setShowVerticalLines(false);
        t.setFillsViewportHeight(true);

        JTableHeader h = t.getTableHeader();
        h.setFont(new Font("SansSerif", Font.BOLD, 12));
        h.setBackground(MainFrame.PRIMARY);
        h.setForeground(Color.WHITE);
        h.setBorder(null);
        h.setPreferredSize(new Dimension(0, 34));
        h.setReorderingAllowed(false);

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(table, value, sel, focus, row, col);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (!sel) setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF9, 0xF9, 0xF9));
                return this;
            }
        });
    }

    public static JScrollPane styledScrollPane(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(MainFrame.BORDER_COLOR));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    public static JPanel pageHeader(String icon, String title, String subtitle, Color accent) {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 2));
        left.setOpaque(false);
        JLabel t = new JLabel(icon + "  " + title);
        t.setFont(new Font("SansSerif", Font.BOLD, 18));
        t.setForeground(MainFrame.TEXT_PRIMARY);
        JLabel s = new JLabel(subtitle);
        s.setFont(MainFrame.FONT_SMALL);
        s.setForeground(MainFrame.TEXT_MUTED);
        left.add(t); left.add(s);
        header.add(left, BorderLayout.WEST);
        return header;
    }

    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.BORDER_COLOR),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        return p;
    }

    public static JLabel badge(String text, Color bg, Color fg) {
        JLabel l = new JLabel(" " + text + " ");
        l.setFont(new Font("SansSerif", Font.BOLD, 10));
        l.setForeground(fg); l.setBackground(bg); l.setOpaque(true);
        return l;
    }
    public static String[] simpleForm(Component parent, String title,
                                      String[] labels, String[] defaults) {
        JTextField[] fields = new JTextField[labels.length];
        JPanel panel = new JPanel(new GridLayout(labels.length * 2, 1, 2, 4));
        panel.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        for (int i = 0; i < labels.length; i++) {
            fields[i] = new JTextField(defaults != null && defaults[i] != null ? defaults[i] : "", 22);
            fields[i].setFont(MainFrame.FONT_BODY);
            panel.add(new JLabel(labels[i]));
            panel.add(fields[i]);
        }
        int r = JOptionPane.showConfirmDialog(parent, panel, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return null;
        String[] result = new String[labels.length];
        for (int i = 0; i < labels.length; i++) result[i] = fields[i].getText().trim();
        return result;
    }
    public static String singleInput(Component parent, String title, String label) {
        JTextField field = new JTextField(12);
        field.setFont(MainFrame.FONT_BODY);
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.add(new JLabel(label), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        int r = JOptionPane.showConfirmDialog(parent, p, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return r == JOptionPane.OK_OPTION ? field.getText().trim() : null;
    }
}