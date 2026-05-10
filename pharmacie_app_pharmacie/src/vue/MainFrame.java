package vue;

import controlleur.UtilisateurControlleur;
import modele.Utilisateur;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {

    private final UtilisateurControlleur userCtrl = new UtilisateurControlleur();
    private Utilisateur utilisateurConnecte;
    private JPanel contentPanel;
    private String currentKey = "";
    private final List<JButton> navButtons = new ArrayList<>(); // ← clé du fix

    static final Color PRIMARY       = new Color(0x4C, 0xAF, 0x50);
    static final Color PRIMARY_DARK  = new Color(0x38, 0x8E, 0x3C);
    static final Color BG_SIDEBAR    = new Color(0x2E, 0x7D, 0x32);
    static final Color BG_CONTENT    = new Color(0xF5, 0xF5, 0xF5);
    static final Color ACCENT_GREEN  = new Color(0x43, 0xA0, 0x47);
    static final Color ACCENT_RED    = new Color(0xE5, 0x39, 0x35);
    static final Color ACCENT_AMBER  = new Color(0xF5, 0x7C, 0x00);
    static final Color ACCENT_VIOLET = new Color(0x6A, 0x1B, 0x9A);
    static final Color ACCENT_TEAL   = new Color(0x00, 0x89, 0x7B);
    static final Color TEXT_PRIMARY  = new Color(0x21, 0x21, 0x21);
    static final Color TEXT_MUTED    = new Color(0x75, 0x75, 0x75);
    static final Color BORDER_COLOR  = new Color(0xDD, 0xDD, 0xDD);
    static final Color PRIMARY_PALE  = new Color(0xE8, 0xF5, 0xE9);
    static final Color PRIMARY_LIGHT = new Color(0xA5, 0xD6, 0xA7);

    static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 13);
    static final Font FONT_BODY  = new Font("SansSerif", Font.PLAIN, 13);
    static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 11);

    public MainFrame() {
        if (!showLoginDialog()) System.exit(0);
        setTitle("PharmaCare");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 680);
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(null);
        buildUI();
        setVisible(true);
        navigate("dashboard");
    }

    private boolean showLoginDialog() {
        JDialog dlg = new JDialog((Frame) null, "Connexion — PharmaCare", true);
        dlg.setSize(360, 260);
        dlg.setLocationRelativeTo(null);
        dlg.setResizable(false);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.gridx = 0; g.weightx = 1;

        JLabel title = new JLabel("💊 PharmaCare", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(PRIMARY_DARK);
        g.gridy = 0; g.insets = new Insets(0, 0, 18, 0); root.add(title, g);

        JTextField txtUser = styledField();
        JPasswordField txtPass = new JPasswordField();
        txtPass.setBorder(txtUser.getBorder()); txtPass.setFont(FONT_BODY);

        g.insets = new Insets(4, 0, 2, 0);
        g.gridy = 1; root.add(new JLabel("Identifiant"), g);
        g.gridy = 2; root.add(txtUser, g);
        g.gridy = 3; root.add(new JLabel("Mot de passe"), g);
        g.gridy = 4; root.add(txtPass, g);

        JButton btnLogin = UIUtils.button("Se connecter", PRIMARY);
        JLabel lblErr = new JLabel(" ", SwingConstants.CENTER);
        lblErr.setForeground(ACCENT_RED); lblErr.setFont(FONT_SMALL);

        g.insets = new Insets(14, 0, 4, 0); g.gridy = 5; root.add(btnLogin, g);
        g.insets = new Insets(2, 0, 0, 0);  g.gridy = 6; root.add(lblErr, g);

        boolean[] ok = {false};
        Runnable doLogin = () -> {
            utilisateurConnecte = userCtrl.authenticate(
                txtUser.getText().trim(), new String(txtPass.getPassword()));
            if (utilisateurConnecte != null) { ok[0] = true; dlg.dispose(); }
            else { lblErr.setText("Identifiants incorrects."); txtPass.setText(""); }
        };
        btnLogin.addActionListener(e -> doLogin.run());
        txtPass.addActionListener(e -> doLogin.run());
        txtUser.addActionListener(e -> txtPass.requestFocus());

        dlg.setContentPane(root);
        dlg.getRootPane().setDefaultButton(btnLogin);
        dlg.setVisible(true);
        return ok[0];
    }

    private JTextField styledField() {
        JTextField f = new JTextField();
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        f.setFont(FONT_BODY);
        return f;
    }

    private void buildUI() {
        setLayout(new BorderLayout());
        boolean isAdmin = userCtrl.isAdmin();
        navButtons.clear();
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(200, 0));
        JLabel logo = new JLabel("+ PharmaCare");
        logo.setFont(new Font("SansSerif", Font.BOLD, 15));
        logo.setForeground(Color.WHITE);
        logo.setBorder(BorderFactory.createEmptyBorder(18, 16, 14, 14));
        logo.setAlignmentX(LEFT_ALIGNMENT);
        logo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        sidebar.add(logo);
        sidebar.add(divider());
        if (isAdmin) {
            sidebar.add(sectionLbl("GESTION"));
            navBtn(sidebar, "Tableau de bord", "dashboard");
            navBtn(sidebar, "Clients",          "clients");
            navBtn(sidebar, "Médicaments",      "meds");
            navBtn(sidebar, "Stocks",           "stocks");
            navBtn(sidebar, "Ordonnances",      "ords");
            sidebar.add(sectionLbl("ADMIN"));
            navBtn(sidebar, "Utilisateurs",     "users");
        } else {
            sidebar.add(sectionLbl("MON ESPACE"));
            navBtn(sidebar, "Tableau de bord", "dashboard");
            navBtn(sidebar, "Clients",          "clients");
            navBtn(sidebar, "Médicaments",      "meds");
            navBtn(sidebar, "Ordonnances",      "ords");
        }
         sidebar.add(Box.createVerticalGlue());
        sidebar.add(divider());
        JPanel userCard = new JPanel(new BorderLayout(8, 0));
        userCard.setOpaque(false);
        userCard.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));
        userCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        userCard.setAlignmentX(LEFT_ALIGNMENT);

        String initials = utilisateurConnecte.getNomUtilisateur().substring(0, 1).toUpperCase();
        JLabel avatar = new JLabel(initials, SwingConstants.CENTER);
        avatar.setFont(new Font("SansSerif", Font.BOLD, 11));
        avatar.setForeground(new Color(0x1B, 0x5E, 0x20));
        avatar.setBackground(PRIMARY_LIGHT);
        avatar.setOpaque(true);
        avatar.setPreferredSize(new Dimension(28, 28));

        JPanel uInfo = new JPanel(new GridLayout(2, 1, 0, 1));
        uInfo.setOpaque(false);
        JLabel uName = new JLabel(utilisateurConnecte.getNomUtilisateur());
        uName.setFont(new Font("SansSerif", Font.BOLD, 11));
        uName.setForeground(Color.WHITE);
        JLabel uRole = new JLabel(isAdmin ? "Administrateur" : "Pharmacien");
        uRole.setFont(FONT_SMALL);
        uRole.setForeground(PRIMARY_LIGHT);
        uInfo.add(uName); uInfo.add(uRole);

        JButton btnOut = new JButton("↩");
        btnOut.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnOut.setForeground(PRIMARY_LIGHT);
        btnOut.setContentAreaFilled(false);
        btnOut.setBorderPainted(false);
        btnOut.setFocusPainted(false);
        btnOut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnOut.setToolTipText("Déconnexion");
        btnOut.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Se déconnecter ?", "Déconnexion",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                dispose();
   
            }
        });

        userCard.add(avatar, BorderLayout.WEST);
        userCard.add(uInfo,  BorderLayout.CENTER);
        userCard.add(btnOut, BorderLayout.EAST);
        sidebar.add(userCard);
        contentPanel = new JPanel(new CardLayout());
        contentPanel.setBackground(BG_CONTENT);
        contentPanel.add(new PanelDashboard(),                      "dashboard");
        contentPanel.add(new PanelClients(isAdmin),                 "clients");
        contentPanel.add(new PanelMedicaments(isAdmin),             "meds");
        contentPanel.add(new PanelOrdonnances(utilisateurConnecte), "ords");
        if (isAdmin) {
            contentPanel.add(new PanelStocks(),      "stocks");
            contentPanel.add(new PanelUtilisateur(), "users");
        }

        add(sidebar,      BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }

    private JPanel divider() {
        JPanel d = new JPanel();
        d.setBackground(new Color(0x1B, 0x5E, 0x20));
        d.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        d.setAlignmentX(LEFT_ALIGNMENT);
        return d;
    }

    private JLabel sectionLbl(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 10));
        l.setForeground(PRIMARY_LIGHT);
        l.setBorder(BorderFactory.createEmptyBorder(14, 16, 4, 14));
        l.setAlignmentX(LEFT_ALIGNMENT);
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        return l;
    }

    private void navBtn(JPanel side, String label, String key) {
        JButton b = new JButton(label);
        b.setFont(FONT_BODY);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(true);
        b.setBackground(BG_SIDEBAR);
        b.setForeground(Color.WHITE);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        b.setAlignmentX(LEFT_ALIGNMENT);
        b.putClientProperty("navKey", key);
        b.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 12));
        b.addActionListener(e -> navigate(key));

        navButtons.add(b); 
        side.add(b);
    }

    void navigate(String key) {
        currentKey = key;
        updateSidebar();
        ((CardLayout) contentPanel.getLayout()).show(contentPanel, key);
        for (Component c : contentPanel.getComponents()) {
            if (!c.isVisible()) continue;
            if      (c instanceof PanelDashboard   p) p.refresh();
            else if (c instanceof PanelClients     p) p.refresh();
            else if (c instanceof PanelMedicaments p) p.refresh();
            else if (c instanceof PanelOrdonnances p) p.refresh();
            else if (c instanceof PanelUtilisateur p) p.refresh();
            else if (c instanceof PanelStocks      p) p.refresh();
        }
    }

    private void updateSidebar() {
        for (JButton b : navButtons) {
            boolean active = currentKey.equals(b.getClientProperty("navKey"));
            if (active) {
                b.setBackground(new Color(0x1B, 0x5E, 0x20));
                b.setFont(FONT_TITLE);
                b.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 3, 0, 0, PRIMARY_LIGHT),
                    BorderFactory.createEmptyBorder(0, 13, 0, 12)
                ));
            } else {
                b.setBackground(BG_SIDEBAR);
                b.setFont(FONT_BODY);
                b.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 12));
            }
        }
    }
}