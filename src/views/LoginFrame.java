package views;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class LoginFrame extends JFrame {

    private JTextField     txtEmail;
    private JPasswordField txtPassword;
    private JLabel         lblErreur;
    private JButton        btnConnexion;

    public LoginFrame() {
        setTitle("🌸 Glowy_Shop Admin — Connexion");
        setSize(420, 520);
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        build();
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(MainFrame.BLANC);

        // ── Bandeau haut (même style que la navbar du site) ──
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(MainFrame.BLANC);
        header.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(0, 0, 2, 0, MainFrame.ROSE_PALE),
            new EmptyBorder(20, 30, 20, 30)));

        JLabel logo = new JLabel("🌸 Glowy_Shop");
        logo.setFont(new Font("Georgia", Font.BOLD, 22));
        logo.setForeground(MainFrame.ROSE_PROFOND);
        logo.setHorizontalAlignment(SwingConstants.CENTER);
        header.add(logo, BorderLayout.CENTER);

        // ── Formulaire (comme .auth-container du site) ────────
        JPanel form = new JPanel();
        form.setBackground(MainFrame.BLANC);
        form.setBorder(new EmptyBorder(30, 40, 30, 40));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        // Titre
        JLabel titre = new JLabel("Connexion administrateur");
        titre.setFont(new Font("Georgia", Font.BOLD, 18));
        titre.setForeground(MainFrame.ROSE_PROFOND);
        titre.setAlignmentX(CENTER_ALIGNMENT);

        JLabel sousTitre = new JLabel("Accès réservé au personnel autorisé");
        sousTitre.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sousTitre.setForeground(new Color(136, 136, 136));
        sousTitre.setAlignmentX(CENTER_ALIGNMENT);

        // Champ email
        JLabel lEmail = fieldLabel("Adresse email");
        txtEmail = new JTextField("lucie@glowshop.fr");
        styleField(txtEmail);

        // Champ mot de passe
        JLabel lPwd = fieldLabel("Mot de passe");
        txtPassword = new JPasswordField();
        styleField(txtPassword);

        // Message d'erreur
        lblErreur = new JLabel(" ");
        lblErreur.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblErreur.setForeground(MainFrame.ERREUR);
        lblErreur.setOpaque(true);
        lblErreur.setBackground(new Color(255, 235, 238));
        lblErreur.setBorder(new CompoundBorder(
            new MatteBorder(0, 4, 0, 0, MainFrame.ERREUR),
            new EmptyBorder(8, 12, 8, 12)));
        lblErreur.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        lblErreur.setAlignmentX(LEFT_ALIGNMENT);
        lblErreur.setVisible(false);

        // Bouton connexion
        btnConnexion = DashboardPanel.btnPrimary("Se connecter →");
        btnConnexion.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnConnexion.setAlignmentX(LEFT_ALIGNMENT);
        btnConnexion.addActionListener(e -> tenterConnexion());

        // Permettre Entrée pour soumettre
        txtPassword.addActionListener(e -> tenterConnexion());
        txtEmail.addActionListener(e -> txtPassword.requestFocus());

        // Note d'info
        JLabel note = new JLabel("Compte test : lucie@glowshop.fr / password");
        note.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        note.setForeground(new Color(170, 170, 170));
        note.setAlignmentX(CENTER_ALIGNMENT);
        note.setBorder(new EmptyBorder(10, 0, 0, 0));

        form.add(titre);
        form.add(Box.createVerticalStrut(4));
        form.add(sousTitre);
        form.add(Box.createVerticalStrut(28));
        form.add(lEmail);
        form.add(Box.createVerticalStrut(5));
        form.add(txtEmail);
        form.add(Box.createVerticalStrut(14));
        form.add(lPwd);
        form.add(Box.createVerticalStrut(5));
        form.add(txtPassword);
        form.add(Box.createVerticalStrut(16));
        form.add(lblErreur);
        form.add(Box.createVerticalStrut(16));
        form.add(btnConnexion);
        form.add(note);

        root.add(header, BorderLayout.NORTH);
        root.add(form,   BorderLayout.CENTER);
        setContentPane(root);
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(MainFrame.GRIS_SOMBRE);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private void styleField(JTextField tf) {
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(224, 224, 224), 2),
            new EmptyBorder(10, 12, 10, 12)));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        tf.setAlignmentX(LEFT_ALIGNMENT);
    }

    // ── Vérification via l'API PHP ───────────────────────────
    private void tenterConnexion() {
        String email = txtEmail.getText().trim();
        String mdp   = new String(txtPassword.getPassword()).trim();

        if (email.isEmpty() || mdp.isEmpty()) {
            afficherErreur("Veuillez remplir tous les champs.");
            return;
        }

        btnConnexion.setText("Connexion en cours…");
        btnConnexion.setEnabled(false);

        // Appel dans un thread séparé pour ne pas bloquer l'UI
        new Thread(() -> {
            try {
                String json     = "{\"email\":\"" + email + "\",\"mot_de_passe\":\"" + mdp + "\"}";
                URL    url      = new URL("http://localhost/glowy_shop/api/admin_login.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                conn.setRequestProperty("Content-Type", "application/json");

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(json.getBytes(StandardCharsets.UTF_8));
                }

                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                }

                String response = sb.toString();
                boolean success = response.contains("\"success\":true");
                String nom = "";
                if (success) {
                    int i = response.indexOf("\"nom\":\"");
                    if (i >= 0) nom = response.substring(i + 7, response.indexOf("\"", i + 7));
                }

                final boolean ok  = success;
                final String  nom2 = nom;

                SwingUtilities.invokeLater(() -> {
                    if (ok) {
                        dispose();
                        new MainFrame(nom2).setVisible(true);
                    } else {
                        String err = "Identifiants incorrects ou accès refusé.";
                        if (response.contains("\"error\":\""))
                            err = response.split("\"error\":\"")[1].split("\"")[0];
                        afficherErreur(err);
                        btnConnexion.setText("Se connecter →");
                        btnConnexion.setEnabled(true);
                    }
                });

            } catch (ConnectException ex) {
                SwingUtilities.invokeLater(() -> {
                    afficherErreur("Impossible de joindre le serveur. Vérifiez qu'Apache est démarré.");
                    btnConnexion.setText("Se connecter →");
                    btnConnexion.setEnabled(true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    afficherErreur("Erreur : " + ex.getMessage());
                    btnConnexion.setText("Se connecter →");
                    btnConnexion.setEnabled(true);
                });
            }
        }).start();
    }

    private void afficherErreur(String msg) {
        lblErreur.setText("  " + msg);
        lblErreur.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
