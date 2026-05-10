package vue;

import controlleur.MedicamentControlleur;
import modele.Medicament;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class PanelStocks extends JPanel {

    private final MedicamentControlleur ctrl = new MedicamentControlleur();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Médicament", "Stock", "Statut"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };

    private final JTable table = new JTable(model) {
        @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
            Component c = super.prepareRenderer(r, row, col);
            if (!isRowSelected(row)) {
                try {
                    int s = Integer.parseInt(model.getValueAt(row, 2).toString());
                    c.setBackground(s == 0 ? new Color(0xFF, 0xEB, 0xEB)
                                  : s <= 5 ? new Color(0xFF, 0xF8, 0xE1)
                                  : row % 2 == 0 ? Color.WHITE : new Color(0xF9, 0xF9, 0xF9));
                } catch (Exception ignored) {}
            }
            return c;
        }
    };

    private JLabel lblTotal;

    public PanelStocks() {
        setLayout(new BorderLayout(0, 8));
        setBackground(MainFrame.BG_CONTENT);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel header = UIUtils.pageHeader("📦", "Gestion des Stocks", "Ajustez les stocks", MainFrame.PRIMARY);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        toolbar.setOpaque(false);
        JButton btnAdd  = UIUtils.button("➕ Ajouter",        MainFrame.ACCENT_GREEN);
        JButton btnSub  = UIUtils.button("➖ Retirer",        MainFrame.ACCENT_RED);
        JButton btnSet  = UIUtils.button("✏️ Définir",        MainFrame.ACCENT_TEAL);
        JButton btnRefr = UIUtils.button("🔄 Actualiser",     MainFrame.PRIMARY);
        toolbar.add(btnAdd);
        toolbar.add(btnSub);
        toolbar.add(btnSet);
        toolbar.add(btnRefr);

        UIUtils.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(55);

        // Rendu statut
        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                String v = val == null ? "" : val.toString();
                if (!sel) {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF9, 0xF9, 0xF9));
                    if (v.contains("Épuisé"))    { setForeground(MainFrame.ACCENT_RED);   setText("🔴 Épuisé");   setFont(new Font("SansSerif", Font.BOLD, 12)); }
                    else if (v.contains("Crit")) { setForeground(MainFrame.ACCENT_AMBER); setText("🟡 Critique"); setFont(new Font("SansSerif", Font.BOLD, 12)); }
                    else                         { setForeground(MainFrame.ACCENT_GREEN); setText("🟢 Normal");   setFont(MainFrame.FONT_BODY); }
                }
                return this;
            }
        });

        lblTotal = new JLabel("0 médicament(s)");
        lblTotal.setFont(MainFrame.FONT_SMALL);
        lblTotal.setForeground(MainFrame.TEXT_MUTED);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(header,  BorderLayout.NORTH);
        top.add(toolbar, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(UIUtils.styledScrollPane(table), BorderLayout.CENTER);
        add(lblTotal, BorderLayout.SOUTH);

        btnAdd.addActionListener(e  -> adjustStock(true));
        btnSub.addActionListener(e  -> adjustStock(false));
        btnSet.addActionListener(e  -> setStock());
        btnRefr.addActionListener(e -> refresh());
    }

    private void adjustStock(boolean add) {
        int row = table.getSelectedRow();
        if (row < 0) { error("Sélectionnez un médicament."); return; }
        int id  = (int) model.getValueAt(row, 0);
        int cur = Integer.parseInt(model.getValueAt(row, 2).toString());
        String s = JOptionPane.showInputDialog(this,
                (add ? "Quantité à ajouter" : "Quantité à retirer") + "\nStock actuel : " + cur);
        if (s == null) return;
        try {
            int qty = Integer.parseInt(s.trim());
            if (qty <= 0)        { error("Quantité positive requise."); return; }
            if (!add && qty>cur) { error("Stock insuffisant ! Actuel : " + cur); return; }
            ctrl.ajusterStock(id, add ? qty : -qty);
            refresh();
        } catch (NumberFormatException ex) { error("Quantité invalide."); }
    }

    private void setStock() {
        int row = table.getSelectedRow();
        if (row < 0) { error("Sélectionnez un médicament."); return; }
        int id  = (int) model.getValueAt(row, 0);
        int cur = Integer.parseInt(model.getValueAt(row, 2).toString());
        String s = JOptionPane.showInputDialog(this, "Nouveau stock (actuel : " + cur + ")");
        if (s == null) return;
        try {
            int n = Integer.parseInt(s.trim());
            if (n < 0) { error("Stock négatif impossible."); return; }
            ctrl.updateStock(id, n);
            refresh();
        } catch (NumberFormatException ex) { error("Valeur invalide."); }
    }

    public void refresh() {
        model.setRowCount(0);
        List<Medicament> list = ctrl.getAll();
        int ep = 0, cr = 0;
        for (Medicament m : list) {
            String st = m.getStock() == 0 ? "Épuisé" : m.getStock() <= 5 ? "Critique" : "Normal";
            if (m.getStock() == 0) ep++; else if (m.getStock() <= 5) cr++;
            model.addRow(new Object[]{m.getIdMedicament(), m.getNom(), m.getStock(), st});
        }
        lblTotal.setText(list.size() + " médicament(s)  ·  " + ep + " épuisé(s)  ·  " + cr + " critique(s)");
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}