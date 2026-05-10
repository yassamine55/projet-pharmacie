package vue;

import controlleur.ClientControlleur;
import modele.Client;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PanelClients extends JPanel {

    private final ClientControlleur ctrl = new ClientControlleur();
    private final boolean isAdmin;

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Nom complet", "Adresse", "Crédit (DT)"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField txtSearch = UIUtils.searchField("🔍  Rechercher un client...");
    private JLabel lblTotal;

    public PanelClients(boolean isAdmin) {
        this.isAdmin = isAdmin;
        setLayout(new BorderLayout());
        setBackground(MainFrame.BG_CONTENT);
        setBorder(BorderFactory.createEmptyBorder(32, 36, 32, 36));
        JPanel header = UIUtils.pageHeader("👥", "Clients",
                isAdmin ? "Gérez vos clients et leurs crédits"
                        : "Consultez les clients et leurs crédits",
                MainFrame.ACCENT_GREEN);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        toolbar.setOpaque(false);
        toolbar.add(txtSearch);

        if (isAdmin) {
            JButton btnAdd    = UIUtils.iconButton("➕", "Ajouter",   new Color(0x22, 0xc5, 0x5e), Color.WHITE, 12);
            JButton btnEdit   = UIUtils.iconButton("✏️",  "Modifier",  new Color(0x14, 0xb8, 0xa6), Color.WHITE, 12);
            JButton btnDel    = UIUtils.iconButton("🗑️", "Supprimer", new Color(0xef, 0x44, 0x44), Color.WHITE, 12);
            JButton btnCredit = UIUtils.iconButton("💳", "Crédit",    new Color(0xf5, 0x9e, 0x0b), Color.WHITE, 12);
            toolbar.add(btnAdd);
            toolbar.add(btnEdit);
            toolbar.add(btnDel);
            toolbar.add(btnCredit);

            btnAdd.addActionListener(e -> {
                String[] f = simpleForm(null);
                if (f == null) return;
                if (f[0].isEmpty()) { showError("Le nom complet est obligatoire."); return; }
                try {
                    boolean ok = ctrl.ajouter(f[0], f[1], Double.parseDouble(f[2]));
                    if (ok) refresh(); else showError("Echec de l'ajout (erreur base de donnees).");
                } catch (NumberFormatException ex) { showError("Credit invalide."); }
            });
            btnEdit.addActionListener(e -> {
                Client c = selected(); if (c == null) return;
                String[] f = simpleForm(c); if (f == null) return;
                if (f[0].isEmpty()) { showError("Le nom complet est obligatoire."); return; }
                try {
                    boolean ok = ctrl.modifier(c.getIdClient(), f[0], f[1], Double.parseDouble(f[2]));
                    if (ok) refresh(); else showError("Echec de la modification (erreur base de donnees).");
                } catch (NumberFormatException ex) { showError("Credit invalide."); }
            });
            btnDel.addActionListener(e -> {
                Client c = selected(); if (c == null) return;
                if (confirm("Supprimer le client \u00ab " + c.getNomComplet() + " \u00bb ?\n\nAttention : toutes ses ordonnances seront egalement supprimees.")) {
                    boolean ok = ctrl.supprimer(c.getIdClient());
                    if (ok) refresh(); else showError("Echec de la suppression (erreur base de donnees).");
                }
            });
            btnCredit.addActionListener(e -> {
                Client c = selected(); if (c == null) return;
                String s = JOptionPane.showInputDialog(this, "Montant a ajouter (DT) :",
                        "Ajouter credit", JOptionPane.PLAIN_MESSAGE);
                if (s != null) {
                    try {
                        boolean ok = ctrl.ajouterCredit(c.getIdClient(), Double.parseDouble(s));
                        if (ok) refresh(); else showError("Operation refusee (montant negatif ou erreur DB).");
                    } catch (NumberFormatException ex) { showError("Montant invalide."); }
                }
            });
        }

        header.add(toolbar, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
        UIUtils.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(55);
        table.getColumnModel().getColumn(3).setPreferredWidth(130);

        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { doSearch(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { doSearch(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) {}
        });

        JPanel foot = new JPanel(new BorderLayout());
        foot.setOpaque(false);
        foot.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        lblTotal = new JLabel("0 client(s)");
        lblTotal.setFont(MainFrame.FONT_SMALL);
        lblTotal.setForeground(MainFrame.TEXT_MUTED);
        foot.add(lblTotal, BorderLayout.WEST);
        if (!isAdmin) {
            foot.add(UIUtils.badge("Mode lecture seule",
                    MainFrame.PRIMARY_PALE, MainFrame.PRIMARY_DARK), BorderLayout.EAST);
        }

        add(UIUtils.styledScrollPane(table), BorderLayout.CENTER);
        add(foot, BorderLayout.SOUTH);
    }

    private void doSearch() {
        String kw = txtSearch.getText().trim();
        populate(kw.isEmpty() ? ctrl.getAll() : ctrl.search(kw));
    }

    private String[] simpleForm(Client c) {
        JTextField nom     = new JTextField(c != null ? c.getNomComplet() : "", 20);
        JTextField adresse = new JTextField(c != null ? c.getAdresse()    : "", 20);
        JTextField credit  = new JTextField(c != null ? String.valueOf(c.getCredit()) : "0", 20);
        JPanel p = new JPanel(new GridLayout(6, 1, 4, 6));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        p.add(new JLabel("Nom complet *")); p.add(nom);
        p.add(new JLabel("Adresse"));       p.add(adresse);
        p.add(new JLabel("Crédit (DT)"));   p.add(credit);
        int r = JOptionPane.showConfirmDialog(this, p,
                c == null ? "Ajouter un client" : "Modifier le client",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return null;
        return new String[]{nom.getText().trim(), adresse.getText().trim(), credit.getText().trim()};
    }

    public void refresh() { populate(ctrl.getAll()); }

    private void populate(List<Client> list) {
        model.setRowCount(0);
        for (Client c : list)
            model.addRow(new Object[]{
                c.getIdClient(),
                c.getNomComplet() != null ? c.getNomComplet() : "—",
                c.getAdresse()    != null ? c.getAdresse()    : "—",
                String.format("%.2f DT", c.getCredit())
            });
        if (lblTotal != null) lblTotal.setText(list.size() + " client(s) trouvé(s)");
    }

    private Client selected() {
        int row = table.getSelectedRow();
        if (row < 0) { showError("Veuillez sélectionner un client."); return null; }
        return ctrl.getById((int) model.getValueAt(row, 0));
    }

    private boolean confirm(String msg) {
        return JOptionPane.showConfirmDialog(this, msg, "Confirmation",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}