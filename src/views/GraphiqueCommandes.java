package views;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.*;

public class GraphiqueCommandes extends JPanel {

    private Map<String, Integer> data = new LinkedHashMap<>();

    public GraphiqueCommandes() {
        setBackground(MainFrame.BLANC);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.ROSE_PALE, 2),
            new EmptyBorder(16, 20, 16, 20)));
        setPreferredSize(new Dimension(0, 220));
    }

    public void setData(Map<String, Integer> data) {
        this.data = data;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,    RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int W = getWidth();
        int H = getHeight();

        // ── Titre du graphique ────────────────────────────────
        g2.setFont(new Font("Georgia", Font.BOLD, 14));
        g2.setColor(MainFrame.ROSE_PROFOND);
        g2.drawString("Commandes — 14 derniers jours", 0, 18);

        if (data == null || data.isEmpty()) {
            g2.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            g2.setColor(new Color(170, 170, 170));
            g2.drawString("Aucune donnée disponible", W / 2 - 70, H / 2);
            g2.dispose();
            return;
        }

        // ── Zone de dessin ────────────────────────────────────
        int padL = 40, padR = 10, padT = 30, padB = 45;
        int chartW = W - padL - padR;
        int chartH = H - padT - padB;

        // Max valeur
        int maxVal = data.values().stream().mapToInt(Integer::intValue).max().orElse(1);
        if (maxVal == 0) maxVal = 1;

        // ── Grille horizontale ────────────────────────────────
        int nbLines = 4;
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        for (int i = 0; i <= nbLines; i++) {
            int y    = padT + chartH - (i * chartH / nbLines);
            int val  = i * maxVal / nbLines;
            g2.setColor(new Color(240, 240, 240));
            g2.drawLine(padL, y, padL + chartW, y);
            g2.setColor(new Color(150, 150, 150));
            g2.drawString(String.valueOf(val), 0, y + 4);
        }

        // ── Axe X et Y ───────────────────────────────────────
        g2.setColor(MainFrame.ROSE_PALE);
        g2.drawLine(padL, padT, padL, padT + chartH);
        g2.drawLine(padL, padT + chartH, padL + chartW, padT + chartH);

        // ── Barres ───────────────────────────────────────────
        String[] keys    = data.keySet().toArray(new String[0]);
        int[]    vals    = data.values().stream().mapToInt(Integer::intValue).toArray();
        int      n       = keys.length;
        int      barW    = Math.min(40, (chartW / Math.max(n, 1)) - 6);
        int      spacing = chartW / Math.max(n, 1);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));

        for (int i = 0; i < n; i++) {
            int barH   = (int) ((double) vals[i] / maxVal * chartH);
            int x      = padL + i * spacing + (spacing - barW) / 2;
            int y      = padT + chartH - barH;

            // Barre avec dégradé rose
            GradientPaint gp = new GradientPaint(
                x, y, MainFrame.ROSE_MEDIUM,
                x, y + barH, MainFrame.ROSE_PROFOND);
            g2.setPaint(gp);
            g2.fillRoundRect(x, y, barW, barH, 4, 4);

            // Valeur au-dessus de la barre
            if (vals[i] > 0) {
                g2.setColor(MainFrame.ROSE_PROFOND);
                String nb = String.valueOf(vals[i]);
                int tw = g2.getFontMetrics().stringWidth(nb);
                g2.drawString(nb, x + barW / 2 - tw / 2, y - 4);
            }

            // Date sous l'axe X (format court : JJ/MM)
            g2.setColor(new Color(120, 120, 120));
            String label = keys[i].length() >= 10
                ? keys[i].substring(8) + "/" + keys[i].substring(5, 7)
                : keys[i];
            int lw = g2.getFontMetrics().stringWidth(label);
            g2.drawString(label, x + barW / 2 - lw / 2, padT + chartH + 14);
        }

        g2.dispose();
    }
}
