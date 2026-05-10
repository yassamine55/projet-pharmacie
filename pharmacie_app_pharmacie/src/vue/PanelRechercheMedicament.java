package vue;

import controlleur.MedicamentControlleur;
import modele.Medicament;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class PanelRechercheMedicament extends JPanel {
	
    private final MedicamentControlleur ctrl = new MedicamentControlleur();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "💊 Nom", "📝 Description", "💰 Prix (DT)", "📦 Stock", "⏰ Expiration"}, 0
    ) {
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JTextField txtSearch = UIUtils.searchField("🔍  Tapez le nom ou la description...");
    private JLabel detNom, detDesc, detPrix, detStock, detExp, detStatut;
    private JLabel lblResults;
    public PanelRechercheMedicament() {
        setLayout(new BorderLayout());
        setBackground(MainFrame.BG_CONTENT);
        setBorder(BorderFactory.createEmptyBorder(30, 32, 30, 32));

        buildUI();
        refresh();
    }
    private void buildUI() {
        JPanel header = UIUtils.pageHeader(
                "🔍",
                "Recherche de Médicaments",
                "Trouvez rapidement un médicament",
                MainFrame.ACCENT_TEAL
        );

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        toolbar.setOpaque(false);

        JButton btnSearch = UIUtils.actionButton("Rechercher", MainFrame.ACCENT_TEAL, 12);
        JButton btnReset = UIUtils.ghostButton("↺ Réinitialiser", new Color(100, 116, 139), 12);

        toolbar.add(txtSearch);
        toolbar.add(btnSearch);
        toolbar.add(btnReset);

        header.add(toolbar, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
        lblResults = new JLabel("Tous les médicaments");
        lblResults.setFont(MainFrame.FONT_SMALL);
        lblResults.setForeground(MainFrame.TEXT_MUTED);
        UIUtils.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;

            int row = table.getSelectedRow();
            if (row < 0) {
                clearDetail();
                return;
            }

            int id = Integer.parseInt(model.getValueAt(row, 0).toString());
            Medicament m = ctrl.getById(id);

            if (m != null) showDetail(m);
        });
        JPanel detailPanel = buildDetailPanel();

        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                UIUtils.styledScrollPane(table),
                detailPanel
        );

        split.setDividerLocation(520);
        split.setDividerSize(8);
        split.setOpaque(false);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(lblResults, BorderLayout.NORTH);
        center.add(split, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);
        btnSearch.addActionListener(e -> doSearch());
        txtSearch.addActionListener(e -> doSearch());

        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { doSearch(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { doSearch(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) {}
        });

        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            refresh();
        });
    }
    private void doSearch() {
        String kw = txtSearch.getText().trim();

        List<Medicament> list = kw.isEmpty()
                ? ctrl.getAll()
                : ctrl.search(kw);

        populate(list);

        lblResults.setText(
                kw.isEmpty()
                        ? list.size() + " médicament(s) au total"
                        : list.size() + " résultat(s) pour « " + kw + " »"
        );
    }
    private void populate(List<Medicament> list) {
        model.setRowCount(0);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        for (Medicament m : list) {
            model.addRow(new Object[]{
                    m.getIdMedicament(),
                    m.getNom(),
                    m.getDescription(),
                    String.format("%.2f", m.getPrix()),
                    m.getStock(),
                    m.getDateExpiration() != null ? sdf.format(m.getDateExpiration()) : "—"
            });
        }
    }
    private JPanel buildDetailPanel() {

        JPanel card = UIUtils.card();
        card.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JLabel title = new JLabel("ℹ Détails médicament");
        title.setFont(new Font("SansSerif", Font.BOLD, 14));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        card.add(title, gbc);

        gbc.gridwidth = 1;
        detNom = addRow(card, gbc, 1, "Nom");
        detDesc = addRow(card, gbc, 2, "Description");
        detPrix = addRow(card, gbc, 3, "Prix");
        detStock = addRow(card, gbc, 4, "Stock");
        detExp = addRow(card, gbc, 5, "Expiration");
        detStatut = addRow(card, gbc, 6, "Statut");

        return card;
    }

    private JLabel addRow(JPanel card, GridBagConstraints gbc, int row, String label) {

        gbc.gridy = row;
        gbc.gridx = 0;

        JLabel l = new JLabel(label);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        l.setForeground(Color.GRAY);

        card.add(l, gbc);

        gbc.gridx = 1;

        JLabel v = new JLabel("—");
        card.add(v, gbc);

        return v;
    }
    private void showDetail(Medicament m) {

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

        detNom.setText(m.getNom());
        detDesc.setText(m.getDescription());
        detPrix.setText(String.format("%.2f DT", m.getPrix()));
        detStock.setText(m.getStock() + " unités");

        if (m.getStock() == 0) {
            detStatut.setText("🔴 Épuisé");
        } else if (m.getStock() <= 5) {
            detStatut.setText("🟡 Stock faible");
        } else {
            detStatut.setText("🟢 Disponible");
        }

        detExp.setText(
                m.getDateExpiration() != null
                        ? sdf.format(m.getDateExpiration())
                        : "—"
        );
    }
    private void clearDetail() {
        detNom.setText("—");
        detDesc.setText("—");
        detPrix.setText("—");
        detStock.setText("—");
        detExp.setText("—");
        detStatut.setText("—");
    }
    public void refresh() {
        List<Medicament> list = ctrl.getAll();
        populate(list);
        clearDetail();
        lblResults.setText(list.size() + " médicament(s) au total");
    }
}