package vue;

import controlleur.UtilisateurControlleur;
import modele.Utilisateur;

import javax.swing.*;
import java.awt.*;

public class UtilisateurFormDialog extends JDialog {

    private boolean saved = false;

    public UtilisateurFormDialog(Window owner, UtilisateurControlleur ctrl, Utilisateur existing) {
        super(owner,
                existing == null ? "Ajouter un utilisateur" : "Modifier l'utilisateur",
                ModalityType.APPLICATION_MODAL);
        setSize(380, 260);
        setLocationRelativeTo(owner);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(20, 26, 18, 26));

        JLabel title = new JLabel(existing == null ? "Ajouter un utilisateur" : "Modifier l'utilisateur");
        title.setFont(new Font("SansSerif", Font.BOLD, 15));
        title.setForeground(MainFrame.TEXT_PRIMARY);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JTextField    txtNom = new JTextField(existing != null ? existing.getNomUtilisateur() : "", 20);
        JPasswordField txtMdp = new JPasswordField(20);
        JComboBox<String> cmbRole = new JComboBox<>(new String[]{"ADMIN", "PHARMACIEN"});
        if (existing != null && existing.getRole() != null)
            cmbRole.setSelectedItem(existing.getRole().toUpperCase());

        JPanel form = new JPanel(new GridLayout(6, 1, 4, 7));
        form.setOpaque(false);
        form.add(lbl("Nom d'utilisateur *"));
        form.add(txtNom);
        form.add(lbl("Mot de passe " + (existing != null ? "(vide = inchangé)" : "*")));
        form.add(txtMdp);
        form.add(lbl("Rôle *"));
        form.add(cmbRole);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        btns.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        JButton btnCancel = UIUtils.ghostButton("Annuler", MainFrame.TEXT_MUTED, 12);
        JButton btnSave   = UIUtils.button(existing == null ? "Créer" : "Enregistrer", MainFrame.PRIMARY);
        btns.add(btnCancel);
        btns.add(btnSave);

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> {
            String nom  = txtNom.getText().trim();
            String mdp  = new String(txtMdp.getPassword()).trim();
            String role = (String) cmbRole.getSelectedItem();
            if (nom.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Le nom est obligatoire.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (existing == null && mdp.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Le mot de passe est obligatoire.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            boolean ok;
            if (existing == null) {
                ok = ctrl.ajouter(nom, mdp, role);
            } else {
                String finalMdp = mdp.isEmpty() ? existing.getMotDePasse() : mdp;
                ok = ctrl.modifier(existing.getIdUser(), nom, finalMdp, role);
            }
            if (ok) { saved = true; dispose(); }
            else JOptionPane.showMessageDialog(this, "Erreur lors de l'enregistrement.", "Erreur", JOptionPane.ERROR_MESSAGE);
        });

        root.add(title, BorderLayout.NORTH);
        root.add(form,  BorderLayout.CENTER);
        root.add(btns,  BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(btnSave);
    }

    public boolean isSaved() { return saved; }

    private JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        l.setForeground(MainFrame.TEXT_MUTED);
        return l;
    }
}