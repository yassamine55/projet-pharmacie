package vue;

import controlleur.MedicamentControlleur;
import modele.Medicament;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.text.*;
import java.util.*;
import java.util.List;

public class PanelMedicaments extends JPanel {

    private final MedicamentControlleur ctrl = new MedicamentControlleur();
    private final boolean isAdmin;

    private static final int SEUIL_STOCK = 5;
    private static final int SEUIL_JOURS = 30;

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Nom", "Description", "Prix (DT)", "Stock", "Expiration"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };

    private final JTable table = new JTable(model) {
        @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
            Component c = super.prepareRenderer(r, row, col);
            if (!isRowSelected(row)) {
                try {
                    int stock = Integer.parseInt(model.getValueAt(row, 4).toString());
                    c.setBackground(stock <= SEUIL_STOCK
                            ? new Color(0xFF, 0xEB, 0xEB)
                            : row % 2 == 0 ? Color.WHITE : new Color(0xF9, 0xF9, 0xF9));
                } catch (Exception ignored) {}
            }
            return c;
        }
    };

    private final JTextField txtSearch = UIUtils.searchField("Rechercher un médicament...");
    private JLabel lblTotal;
    private JTabbedPane tabs;
    private final DefaultTableModel modelExpires = new DefaultTableModel(
            new String[]{"ID", "Nom", "Prix (DT)", "Stock", "Expiration"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel modelEpuises = new DefaultTableModel(
            new String[]{"ID", "Nom", "Prix (DT)", "Stock", "Expiration"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tableExpires = new JTable(modelExpires);
    private final JTable tableEpuises = new JTable(modelEpuises);
    private JLabel detNom, detDesc, detPrix, detStock, detExp, detStatut;

    public PanelMedicaments(boolean isAdmin) {
        this.isAdmin = isAdmin;
        setLayout(new BorderLayout(0, 8));
        setBackground(MainFrame.BG_CONTENT);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel header = UIUtils.pageHeader("💊", "Médicaments",
                isAdmin ? "Gérez votre catalogue de médicaments"
                        : "Consultez les médicaments disponibles",
                MainFrame.ACCENT_AMBER);
        add(header, BorderLayout.NORTH);

        if (isAdmin) buildAdminView();
        else         buildPharmacistView();

        refresh();
    }
    private void buildAdminView() {
        tabs = new JTabbedPane();
        tabs.setFont(MainFrame.FONT_BODY);
        JPanel listPanel = new JPanel(new BorderLayout(0, 8));
        listPanel.setOpaque(false);
        listPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        toolbar.setOpaque(false);
        toolbar.add(new JLabel("Recherche :"));
        toolbar.add(txtSearch);
        toolbar.add(Box.createHorizontalStrut(10));
        JButton btnAdd  = UIUtils.button("➕ Ajouter",   MainFrame.ACCENT_GREEN);
        JButton btnEdit = UIUtils.button("✏️ Modifier",  MainFrame.ACCENT_TEAL);
        JButton btnDel  = UIUtils.button("🗑 Supprimer", MainFrame.ACCENT_RED);
        toolbar.add(btnAdd);
        toolbar.add(btnEdit);
        toolbar.add(btnDel);

        btnAdd.addActionListener(e -> {
            String[] f = form(null); if (f == null) return;
            try { ctrl.ajouter(f[0], f[1], Double.parseDouble(f[2]), Integer.parseInt(f[3]), parseDate(f[4])); refresh(); }
            catch (Exception ex) { error("Valeurs invalides."); }
        });
        btnEdit.addActionListener(e -> {
            Medicament m = selected(); if (m == null) return;
            String[] f = form(m); if (f == null) return;
            try { ctrl.modifier(m.getIdMedicament(), f[0], f[1], Double.parseDouble(f[2]), Integer.parseInt(f[3]), parseDate(f[4])); refresh(); }
            catch (Exception ex) { error("Valeurs invalides."); }
        });
        btnDel.addActionListener(e -> {
            Medicament m = selected(); if (m == null) return;
            if (JOptionPane.showConfirmDialog(this, "Supprimer « " + m.getNom() + " » ?",
                    "Confirmation", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
                { ctrl.supprimer(m.getIdMedicament()); refresh(); }
        });

        UIUtils.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(55);

        lblTotal = new JLabel("0 médicament(s)");
        lblTotal.setFont(MainFrame.FONT_SMALL);
        lblTotal.setForeground(MainFrame.TEXT_MUTED);

        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { populate(ctrl.search(txtSearch.getText())); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { populate(ctrl.search(txtSearch.getText())); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) {}
        });

        listPanel.add(toolbar, BorderLayout.NORTH);
        listPanel.add(UIUtils.styledScrollPane(table), BorderLayout.CENTER);
        listPanel.add(lblTotal, BorderLayout.SOUTH);

        // Onglet alertes
        UIUtils.styleTable(tableExpires);
        UIUtils.styleTable(tableEpuises);

        JPanel alertPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        alertPanel.setOpaque(false);
        alertPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        alertPanel.add(alertSection("⏰ Expirant bientôt (≤ " + SEUIL_JOURS + " jours)", tableExpires));
        alertPanel.add(alertSection("⚠️ Stock critique (≤ " + SEUIL_STOCK + " unités)",  tableEpuises));

        tabs.addTab("📋 Liste", listPanel);
        tabs.addTab("🚨 Alertes", alertPanel);
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel alertSection(String title, JTable t) {
        JPanel p = new JPanel(new BorderLayout());
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(MainFrame.TEXT_PRIMARY);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        p.setOpaque(false);
        p.add(lbl, BorderLayout.NORTH);
        p.add(UIUtils.styledScrollPane(t), BorderLayout.CENTER);
        return p;
    }
    private void buildPharmacistView() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        toolbar.setOpaque(false);
        toolbar.add(new JLabel("Recherche :"));
        toolbar.add(txtSearch);
        JButton btnReset = UIUtils.ghostButton("↺ Réinitialiser", MainFrame.TEXT_MUTED, 12);
        toolbar.add(btnReset);

        lblTotal = new JLabel("0 médicament(s)");
        lblTotal.setFont(MainFrame.FONT_SMALL);
        lblTotal.setForeground(MainFrame.TEXT_MUTED);
        toolbar.add(lblTotal);

        UIUtils.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(55);
        JPanel detailPanel = buildDetailPanel();
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                UIUtils.styledScrollPane(table), detailPanel);
        split.setDividerLocation(520);
        split.setDividerSize(5);
        split.setOpaque(false);

        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { doSearch(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { doSearch(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) {}
        });
        btnReset.addActionListener(e -> { txtSearch.setText(""); refresh(); });
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = table.getSelectedRow();
            if (row < 0) { clearDetail(); return; }
            Medicament m = ctrl.getById(Integer.parseInt(model.getValueAt(row, 0).toString()));
            if (m != null) showDetail(m); else clearDetail();
        });

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(split,   BorderLayout.CENTER);
        add(panel, BorderLayout.CENTER);
    }

    private JPanel buildDetailPanel() {
        JPanel card = UIUtils.card();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JLabel title = new JLabel("📄 Fiche médicament");
        title.setFont(new Font("SansSerif", Font.BOLD, 13));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        card.add(title, gbc);
        gbc.gridwidth = 1;

        detNom    = detRow(card, gbc, 1, "Nom");
        detDesc   = detRow(card, gbc, 2, "Description");
        detPrix   = detRow(card, gbc, 3, "Prix");
        detStock  = detRow(card, gbc, 4, "Stock");
        detExp    = detRow(card, gbc, 5, "Expiration");
        detStatut = detRow(card, gbc, 6, "Statut");
        gbc.gridy = 7; gbc.gridx = 0; gbc.gridwidth = 2; gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        card.add(Box.createVerticalGlue(), gbc);
        return card;
    }

    private JLabel detRow(JPanel p, GridBagConstraints gbc, int row, String lbl) {
        gbc.gridy = row; gbc.gridx = 0; gbc.weightx = 0.4; gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel l = new JLabel(lbl);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        l.setForeground(MainFrame.TEXT_MUTED);
        p.add(l, gbc);
        gbc.gridx = 1; gbc.weightx = 0.6;
        JLabel v = new JLabel("—");
        v.setFont(MainFrame.FONT_BODY);
        p.add(v, gbc);
        return v;
    }

    private void showDetail(Medicament m) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        detNom.setText(m.getNom());
        detDesc.setText(m.getDescription());
        detPrix.setText(String.format("%.2f DT", m.getPrix()));
        detStock.setText(m.getStock() + " unités");
        detExp.setText(m.getDateExpiration() != null ? sdf.format(m.getDateExpiration()) : "—");
        if (m.getStock() == 0)          { detStatut.setText("🔴 Épuisé");      detStatut.setForeground(MainFrame.ACCENT_RED); }
        else if (m.getStock() <= 5)     { detStatut.setText("🟡 Stock faible"); detStatut.setForeground(MainFrame.ACCENT_AMBER); }
        else                            { detStatut.setText("🟢 Disponible");   detStatut.setForeground(MainFrame.ACCENT_GREEN); }
    }

    private void clearDetail() {
        if (detNom == null) return;
        detNom.setText("—"); detDesc.setText("—"); detPrix.setText("—");
        detStock.setText("—"); detExp.setText("—"); detStatut.setText("—");
        detStatut.setForeground(MainFrame.TEXT_MUTED);
    }

    private void doSearch() {
        String kw = txtSearch.getText().trim();
        populate(kw.isEmpty() ? ctrl.getAll() : ctrl.search(kw));
    }

    public void refresh() {
        populate(ctrl.getAll());
        if (isAdmin) refreshAlertes();
    }

    private void refreshAlertes() {
        fillAlertTable(modelExpires, ctrl.getExpiresBientot(SEUIL_JOURS));
        fillAlertTable(modelEpuises, ctrl.getStockFaible(SEUIL_STOCK));
        if (tabs != null) {
            int total = modelExpires.getRowCount() + modelEpuises.getRowCount();
            tabs.setTitleAt(1, total > 0 ? "🚨 Alertes (" + total + ")" : "🚨 Alertes");
        }
    }

    private void populate(List<Medicament> list) {
        model.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (Medicament m : list)
            model.addRow(new Object[]{
                m.getIdMedicament(), m.getNom(), m.getDescription(),
                String.format("%.2f", m.getPrix()), m.getStock(),
                m.getDateExpiration() != null ? sdf.format(m.getDateExpiration()) : "—"});
        if (lblTotal != null) lblTotal.setText(list.size() + " médicament(s)");
    }

    private void fillAlertTable(DefaultTableModel m, List<Medicament> list) {
        m.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (Medicament med : list)
            m.addRow(new Object[]{
                med.getIdMedicament(), med.getNom(),
                String.format("%.2f", med.getPrix()), med.getStock(),
                med.getDateExpiration() != null ? sdf.format(med.getDateExpiration()) : "—"});
    }

    private String[] form(Medicament m) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        JTextField nom   = new JTextField(m != null ? m.getNom()         : "", 22);
        JTextField desc  = new JTextField(m != null ? m.getDescription() : "", 22);
        JTextField prix  = new JTextField(m != null ? String.valueOf(m.getPrix())  : "0", 22);
        JTextField stock = new JTextField(m != null ? String.valueOf(m.getStock()) : "0", 22);
        JTextField exp   = new JTextField(m != null && m.getDateExpiration() != null
                ? sdf.format(m.getDateExpiration()) : "", 22);
        JPanel p = new JPanel(new GridLayout(10, 1, 4, 5));
        p.add(new JLabel("Nom *"));                   p.add(nom);
        p.add(new JLabel("Description"));             p.add(desc);
        p.add(new JLabel("Prix (DT) *"));             p.add(prix);
        p.add(new JLabel("Stock *"));                 p.add(stock);
        p.add(new JLabel("Expiration (yyyy-MM-dd)")); p.add(exp);
        int r = JOptionPane.showConfirmDialog(this, p,
                m == null ? "Ajouter un médicament" : "Modifier le médicament",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return null;
        return new String[]{nom.getText().trim(), desc.getText().trim(),
                prix.getText().trim(), stock.getText().trim(), exp.getText().trim()};
    }

    private Date parseDate(String s) {
        if (s == null || s.isEmpty()) return null;
        try { return new SimpleDateFormat("yyyy-MM-dd").parse(s); }
        catch (ParseException e) { return null; }
    }

    private Medicament selected() {
        int row = table.getSelectedRow();
        if (row < 0) { error("Sélectionnez un médicament."); return null; }
        return ctrl.getById((int) model.getValueAt(row, 0));
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}