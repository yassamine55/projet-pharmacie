package vue;

import controlleur.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class PanelDashboard extends JPanel {

    private final ClientControlleur     clientCtrl = new ClientControlleur();
    private final MedicamentControlleur medCtrl    = new MedicamentControlleur();
    private final OrdonnanceControlleur ordCtrl    = new OrdonnanceControlleur();

    private JLabel lblClients, lblMeds, lblOrds, lblRevenu, lblStock, lblExp;

    public PanelDashboard() {
        setLayout(new BorderLayout());
        setBackground(MainFrame.BG_CONTENT);
        setBorder(BorderFactory.createEmptyBorder(32, 36, 32, 36));
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 28, 0));

        JPanel titleGroup = new JPanel(new GridLayout(2, 1, 0, 3));
        titleGroup.setOpaque(false);
        JLabel title = new JLabel("Tableau de bord");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(MainFrame.TEXT_PRIMARY);
        JLabel sub = new JLabel("Vue d'ensemble de votre pharmacie");
        sub.setFont(MainFrame.FONT_SMALL);
        sub.setForeground(MainFrame.TEXT_MUTED);
        titleGroup.add(title);
        titleGroup.add(sub);
        header.add(titleGroup, BorderLayout.WEST);

        JButton btnRefresh = UIUtils.iconButton("🔄", "Actualiser", MainFrame.PRIMARY, new Color(0x0f, 0x2b, 0x1a), 12);
        btnRefresh.addActionListener(e -> refresh());
        header.add(btnRefresh, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 3, 18, 18));
        grid.setOpaque(false);

        lblClients = statCard(grid,
                "👥",
                "Total Clients",
                MainFrame.PRIMARY_DARK,
                new Color(0xe8, 0xfb, 0xee),
                MainFrame.PRIMARY);

        lblMeds = statCard(grid,
                "💊",
                "Médicaments",
                new Color(0x92, 0x40, 0x0e),
                new Color(0xff, 0xf8, 0xe8),
                MainFrame.ACCENT_AMBER);

        lblOrds = statCard(grid,
                "📋",
                "Ordonnances (auj.)",
                new Color(0x5b, 0x21, 0xb6),
                new Color(0xf3, 0xee, 0xff),
                MainFrame.ACCENT_VIOLET);

        lblRevenu = statCard(grid,
                "💰",
                "Revenu du jour (DT)",
                new Color(0x06, 0x5f, 0x46),
                new Color(0xe6, 0xfb, 0xf4),
                MainFrame.ACCENT_GREEN);

        lblStock = statCard(grid,
                "⚠️",
                "Stock critique (≤ 5)",
                new Color(0x99, 0x1b, 0x1b),
                new Color(0xff, 0xee, 0xee),
                MainFrame.ACCENT_RED);

        lblExp = statCard(grid,"⏰","Expire dans 30 jours",new Color(0x92, 0x40, 0x0e),new Color(0xff, 0xf4, 0xea),new Color(0xea, 0x58, 0x0c));
        add(grid, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        JLabel hint = new JLabel("💡  Utilisez le menu de gauche pour naviguer entre les sections.");
        hint.setFont(MainFrame.FONT_SMALL);
        hint.setForeground(MainFrame.TEXT_MUTED);
        bottom.add(hint);
        add(bottom, BorderLayout.SOUTH);
        refresh();
    }
    private JLabel statCard(JPanel parent, String emoji, String label,
                             Color textColor, Color bgLight, Color accentBar) {

        JPanel card = new JPanel(new BorderLayout(0, 10)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0,0,0, 10));
                g2.fillRoundRect(3, 4, getWidth()-3, getHeight()-3, 16, 16);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth()-2, getHeight()-3, 16, 16);
                g2.setColor(accentBar);
                g2.fillRoundRect(0, 0, getWidth()-2, 5, 4, 4);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        JPanel iconWrapper = new JPanel(new BorderLayout());
        iconWrapper.setOpaque(false);

        JLabel iconBadge = new JLabel(emoji, SwingConstants.LEFT) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bgLight);
                g2.fillRoundRect(0, 0, 52, 52, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override public Dimension getPreferredSize() { return new Dimension(52, 52); }
        };
        iconBadge.setFont(new Font("SansSerif", Font.PLAIN, 26));
        iconBadge.setHorizontalAlignment(SwingConstants.CENTER);
        iconBadge.setVerticalAlignment(SwingConstants.CENTER);
        iconWrapper.add(iconBadge, BorderLayout.WEST);
        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 6));
        textPanel.setOpaque(false);

        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        labelLbl.setForeground(MainFrame.TEXT_MUTED);

        JLabel valLbl = new JLabel("—");
        valLbl.setFont(new Font("SansSerif", Font.BOLD, 36));
        valLbl.setForeground(textColor);

        textPanel.add(labelLbl);
        textPanel.add(valLbl);

        card.add(iconWrapper, BorderLayout.NORTH);
        card.add(textPanel, BorderLayout.CENTER);
        parent.add(card);
        return valLbl;
    }

    public void refresh() {
        lblClients.setText(String.valueOf(clientCtrl.getAll().size()));
        lblMeds.setText(String.valueOf(medCtrl.getAll().size()));
        lblOrds.setText(String.valueOf(ordCtrl.countToday()));
        lblRevenu.setText(String.format("%.2f", ordCtrl.revenueToday()));
        int stockAlert = medCtrl.getStockFaible(5).size();
        int expAlert   = medCtrl.getExpiresBientot(30).size();
        lblStock.setText(String.valueOf(stockAlert));
        lblExp.setText(String.valueOf(expAlert));
        if (stockAlert > 0) lblStock.setForeground(MainFrame.ACCENT_RED);
        if (expAlert   > 0) lblExp.setForeground(new Color(0xea, 0x58, 0x0c));
    }
}