package vue;

import controlleur.UtilisateurControlleur;
import modele.Utilisateur;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class PanelUtilisateur extends JPanel {

    private final UtilisateurControlleur ctrl = new UtilisateurControlleur();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Nom d'utilisateur", "Rôle"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private JLabel lblTotal;

    public PanelUtilisateur() {
        setLayout(new BorderLayout(0, 8));
        setBackground(MainFrame.BG_CONTENT);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel header = UIUtils.pageHeader("👤", "Utilisateurs", "Gérez les comptes utilisateurs", MainFrame.ACCENT_RED);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        toolbar.setOpaque(false);
        JButton btnAdd = UIUtils.button("➕ Ajouter",   MainFrame.ACCENT_GREEN);
        JButton btnEdt = UIUtils.button("✏️ Modifier",  MainFrame.ACCENT_TEAL);
        JButton btnDel = UIUtils.button("🗑 Supprimer", MainFrame.ACCENT_RED);
        toolbar.add(btnAdd);
        toolbar.add(btnEdt);
        toolbar.add(btnDel);

        UIUtils.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(55);
        table.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                String v = val == null ? "" : val.toString();
                if (!sel) {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF9, 0xF9, 0xF9));
                    if ("ADMIN".equalsIgnoreCase(v)) { setForeground(new Color(0xB7, 0x1C, 0x1C)); setFont(new Font("SansSerif", Font.BOLD, 12)); setText("🔑 Administrateur"); }
                    else                             { setForeground(MainFrame.PRIMARY_DARK);       setFont(MainFrame.FONT_BODY);                 setText("💊 Pharmacien"); }
                }
                return this;
            }
        });

        lblTotal = new JLabel("0 utilisateur(s)");
        lblTotal.setFont(MainFrame.FONT_SMALL);
        lblTotal.setForeground(MainFrame.TEXT_MUTED);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(header,  BorderLayout.NORTH);
        top.add(toolbar, BorderLayout.CENTER);

        add(top,                                BorderLayout.NORTH);
        add(UIUtils.styledScrollPane(table),    BorderLayout.CENTER);
        add(lblTotal,                           BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> {
            UtilisateurFormDialog d = new UtilisateurFormDialog(SwingUtilities.getWindowAncestor(this), ctrl, null);
            d.setVisible(true); if (d.isSaved()) refresh();
        });
        btnEdt.addActionListener(e -> {
            Utilisateur u = selected(); if (u == null) return;
            UtilisateurFormDialog d = new UtilisateurFormDialog(SwingUtilities.getWindowAncestor(this), ctrl, u);
            d.setVisible(true); if (d.isSaved()) refresh();
        });
        btnDel.addActionListener(e -> {
            Utilisateur u = selected(); if (u == null) return;
            if (JOptionPane.showConfirmDialog(this, "Supprimer « " + u.getNomUtilisateur() + " » ?",
                    "Confirmation", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
                { ctrl.supprimer(u.getIdUser()); refresh(); }
        });
    }

    public void refresh() {
        tableModel.setRowCount(0);
        List<Utilisateur> list = ctrl.getAll();
        for (Utilisateur u : list)
            tableModel.addRow(new Object[]{u.getIdUser(), u.getNomUtilisateur(), u.getRole()});
        lblTotal.setText(list.size() + " utilisateur(s)");
    }

    private Utilisateur selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un utilisateur.", "Attention", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        return ctrl.getAll().stream().filter(u -> u.getIdUser() == id).findFirst().orElse(null);
    }
}