package vue;

import controlleur.*;
import modele.*;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;

public class PanelOrdonnances extends JPanel {

    private final OrdonnanceControlleur ctrl       = new OrdonnanceControlleur();
    private final ClientControlleur     clientCtrl = new ClientControlleur();
    private final MedicamentControlleur medCtrl    = new MedicamentControlleur();
    private final Utilisateur           utilisateur;

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Date", "Client", "Notes"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel lignesModel = new DefaultTableModel(
            new String[]{"Médicament", "Qté", "Prix unit.", "Total"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };

    private final JTable table       = new JTable(model);
    private final JTable lignesTable = new JTable(lignesModel);
    private JLabel lblTotal, lblTotalOrd;

    public PanelOrdonnances(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
        setLayout(new BorderLayout());
        setBackground(MainFrame.BG_CONTENT);
        setBorder(BorderFactory.createEmptyBorder(32, 36, 32, 36));

        JPanel header = UIUtils.pageHeader("📋", "Ordonnances",
                "Gérez et consultez les ordonnances", MainFrame.ACCENT_VIOLET);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        toolbar.setOpaque(false);
        JButton btnNew = UIUtils.iconButton("➕", "Nouvelle ordonnance", new Color(0x8b, 0x5c, 0xf6), Color.WHITE, 12);
        JButton btnDel = UIUtils.iconButton("🗑️", "Supprimer",          new Color(0xef, 0x44, 0x44), Color.WHITE, 12);
        toolbar.add(btnNew);
        toolbar.add(btnDel);
        header.add(toolbar, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        UIUtils.styleTable(table);
        UIUtils.styleTable(lignesTable);
        table.getColumnModel().getColumn(0).setMaxWidth(55);
        JPanel detailCard = new JPanel(new BorderLayout(0, 4));
        detailCard.setOpaque(false);
        detailCard.setPreferredSize(new Dimension(0, 175));

        JPanel detailHeader = new JPanel(new BorderLayout());
        detailHeader.setBackground(new Color(MainFrame.ACCENT_VIOLET.getRed(),
                MainFrame.ACCENT_VIOLET.getGreen(), MainFrame.ACCENT_VIOLET.getBlue(), 25));
        detailHeader.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        JLabel detailTitle = new JLabel("📄  Lignes de l'ordonnance sélectionnée");
        detailTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        detailTitle.setForeground(MainFrame.ACCENT_VIOLET);
       lblTotalOrd = new JLabel("");
        lblTotalOrd.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblTotalOrd.setForeground(MainFrame.ACCENT_GREEN);
        detailHeader.add(detailTitle, BorderLayout.WEST);
        detailHeader.add(lblTotalOrd, BorderLayout.EAST);
        detailCard.add(detailHeader, BorderLayout.NORTH);
        detailCard.add(UIUtils.styledScrollPane(lignesTable), BorderLayout.CENTER);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                UIUtils.styledScrollPane(table), detailCard);
        split.setDividerLocation(320);
        split.setDividerSize(6);
        split.setOpaque(false);
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.LEFT));
        foot.setOpaque(false);
        foot.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        lblTotal = new JLabel("0 ordonnance(s)");
        lblTotal.setFont(MainFrame.FONT_SMALL);
        lblTotal.setForeground(MainFrame.TEXT_MUTED);
        foot.add(lblTotal);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(split, BorderLayout.CENTER);
        center.add(foot, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            lignesModel.setRowCount(0);
            lblTotalOrd.setText("");
            int row = table.getSelectedRow();
            if (row < 0) return;
            int id = (int) model.getValueAt(row, 0);
            Ordonnance o = ctrl.getById(id);
            if (o == null || o.getLignes() == null) return;
            double totalOrd = 0;
            for (LigneOrdonnance l : o.getLignes()) {
                double total = l.getMedicament().getPrix() * l.getQuantite();
                totalOrd += total;
                lignesModel.addRow(new Object[]{
                    l.getMedicament().getNom(), l.getQuantite(),
                    String.format("%.2f DT", l.getMedicament().getPrix()),
                    String.format("%.2f DT", total)});
            }
            lblTotalOrd.setText("💰  Total : " + String.format("%.2f DT  ", totalOrd));
        });

        btnNew.addActionListener(e -> nouvelleOrdonnance());
        btnDel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showError("Sélectionnez une ordonnance."); return; }
            int id = (int) model.getValueAt(row, 0);
            if (JOptionPane.showConfirmDialog(this, "Supprimer l'ordonnance #" + id + " ?",
                    "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE)
                    == JOptionPane.YES_OPTION) {
                ctrl.supprimer(id); refresh();
            }
        });
    }
    private void nouvelleOrdonnance() {
        List<Client>     clients = clientCtrl.getAll();
        List<Medicament> meds    = medCtrl.getAll();
        if (clients.isEmpty()) { showError("Aucun client disponible."); return; }
        if (meds.isEmpty())    { showError("Aucun médicament disponible."); return; }
        String[] clientNames = clients.stream()
                .map(c -> c.getIdClient() + " — " + c.getNomComplet())
                .toArray(String[]::new);
        JComboBox<String> cmbClient = new JComboBox<>(clientNames);
        cmbClient.setFont(MainFrame.FONT_BODY);
        JTextField txtNotes = new JTextField(20);

        JPanel step1 = new JPanel(new GridLayout(4, 1, 4, 6));
        step1.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        step1.add(new JLabel("Client *")); step1.add(cmbClient);
        step1.add(new JLabel("Notes"));   step1.add(txtNotes);

        if (JOptionPane.showConfirmDialog(this, step1,
                "➕  Nouvelle ordonnance — Étape 1/2",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE)
                != JOptionPane.OK_OPTION) return;

        Client clientChoisi = clients.get(cmbClient.getSelectedIndex());
        List<LigneOrdonnance> lignes = new ArrayList<>();
        String[] medNames = meds.stream()
                .map(m -> m.getIdMedicament() + " — " + m.getNom() + " (stock: " + m.getStock() + ")")
                .toArray(String[]::new);
        DefaultTableModel tmpModel = new DefaultTableModel(new String[]{"Médicament", "Qté"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tmpTable = new JTable(tmpModel);
        UIUtils.styleTable(tmpTable);  

        JComboBox<String> cmbMed = new JComboBox<>(medNames);
        cmbMed.setFont(MainFrame.FONT_BODY);
        JSpinner spinQty = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
        spinQty.setPreferredSize(new Dimension(70, 30));


        JButton btnAjouter   = UIUtils.iconButton("➕", "Ajouter",   new Color(0x22, 0xc5, 0x5e), Color.WHITE, 12);
        JButton btnSupprimer = UIUtils.iconButton("🗑️", "Supprimer", new Color(0xef, 0x44, 0x44), Color.WHITE, 12);
        JPanel selRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        selRow.setBackground(new Color(0xf4, 0xfb, 0xf6));
        selRow.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(0, 0, 1, 0, MainFrame.BORDER_COLOR),
            BorderFactory.createEmptyBorder(4, 6, 4, 6)));
        selRow.add(new JLabel("Médicament :"));
        selRow.add(cmbMed);
        selRow.add(new JLabel("Qté :"));
        selRow.add(spinQty);
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnRow.setOpaque(false);
        btnRow.add(btnAjouter);
        btnRow.add(btnSupprimer);

        JPanel topPanel = new JPanel(new BorderLayout(0, 4));
        topPanel.setOpaque(false);
        topPanel.add(selRow, BorderLayout.NORTH);
        topPanel.add(btnRow, BorderLayout.CENTER);
        btnAjouter.addActionListener(e2 -> {
            Medicament m = meds.get(cmbMed.getSelectedIndex());
            int qty = (int) spinQty.getValue();
            lignes.add(new LigneOrdonnance(null, m, qty));
            tmpModel.addRow(new Object[]{m.getNom(), qty});
        });
        btnSupprimer.addActionListener(e2 -> {
            int row = tmpTable.getSelectedRow();
            if (row >= 0) {
                lignes.remove(row);
                tmpModel.removeRow(row);
            } else {
                JOptionPane.showMessageDialog(null,
                    "Sélectionnez une ligne à supprimer.", "Attention",
                    JOptionPane.WARNING_MESSAGE);
            }
        });

        JPanel step2 = new JPanel(new BorderLayout(0, 6));
        step2.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        step2.setPreferredSize(new Dimension(520, 340));
        step2.add(topPanel, BorderLayout.NORTH);
        step2.add(UIUtils.styledScrollPane(tmpTable), BorderLayout.CENTER);

        if (JOptionPane.showConfirmDialog(this, step2,
                "➕  Nouvelle ordonnance — Étape 2/2 : Médicaments",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE)
                != JOptionPane.OK_OPTION) return;

        if (lignes.isEmpty()) { showError("Ajoutez au moins un médicament."); return; }

        int id = ctrl.creer(clientChoisi, utilisateur, txtNotes.getText(), lignes);
        if (id > 0) {
            JOptionPane.showMessageDialog(this,
                    "✅  Ordonnance #" + id + " créée avec succès.", "Succès",
                    JOptionPane.INFORMATION_MESSAGE);
            refresh();
        } else {
            showError("Erreur lors de la création de l'ordonnance.");
        }
    }

    public void refresh() {
        model.setRowCount(0);
        List<Ordonnance> list = ctrl.getAll();
        for (Ordonnance o : list) {
            String clientNom = "—";
            if (o.getClient() != null) {
                Client full = clientCtrl.getAll().stream()
                        .filter(c -> c.getIdClient() == o.getClient().getIdClient())
                        .findFirst().orElse(null);
                if (full != null && full.getNomComplet() != null)
                    clientNom = full.getNomComplet();
                else if (o.getClient().getNomComplet() != null)
                    clientNom = o.getClient().getNomComplet();
            }
            model.addRow(new Object[]{
                o.getIdOrdonnance(),
                o.getDate() != null ? o.getDate().toString() : "—",
                clientNom,
                o.getNotes() != null ? o.getNotes() : ""
            });
        }
        if (lblTotal != null) lblTotal.setText(list.size() + " ordonnance(s)");
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}