package models;

public class Commande {
    private int id;
    private int userId;
    private String statut;
    private double totalTtc;
    private String adresseLivraison;
    private String createdAt;
    private String prenomClient;
    private String nomClient;

    public Commande(int id, int userId, String statut, double totalTtc,
                    String adresseLivraison, String createdAt,
                    String prenomClient, String nomClient) {
        this.id                = id;
        this.userId            = userId;
        this.statut            = statut;
        this.totalTtc          = totalTtc;
        this.adresseLivraison  = adresseLivraison;
        this.createdAt         = createdAt;
        this.prenomClient      = prenomClient;
        this.nomClient         = nomClient;
    }

    public Commande() {}

    // Getters de base
    public int getId()                   { return id; }
    public int getUserId()               { return userId; }
    public String getStatut()            { return statut; }
    public double getTotalTtc()          { return totalTtc; }
    public String getAdresseLivraison()  { return adresseLivraison; }
    public String getCreatedAt()         { return createdAt; }
    public String getPrenomClient()      { return prenomClient; }
    public String getNomClient()         { return nomClient; }

    // Méthodes composées attendues par CommandePanel
    public String getClientNom() {
        return (prenomClient != null ? prenomClient : "") + " " +
               (nomClient != null ? nomClient : "");
    }

    public String getAdresseLivraisonResume() {
        if (adresseLivraison == null || adresseLivraison.isEmpty()) return "—";
        // adresse_livraison est stockée en JSON, on extrait ce qu'on peut afficher
        String clean = adresseLivraison.replaceAll("[{}\"]", "").replace(",", " |");
        return clean.length() > 40 ? clean.substring(0, 40) + "…" : clean;
    }

    public String getDateCommandeFormatee() {
        if (createdAt == null || createdAt.length() < 10) return "—";
        // Format BDD : "2024-05-12 14:30:00" → "12/05/2024 14:30"
        try {
            String date = createdAt.substring(0, 10);
            String[] parts = date.split("-");
            String heure = createdAt.length() >= 16 ? " " + createdAt.substring(11, 16) : "";
            return parts[2] + "/" + parts[1] + "/" + parts[0] + heure;
        } catch (Exception e) {
            return createdAt;
        }
    }

    // Setters
    public void setId(int id)                          { this.id = id; }
    public void setUserId(int userId)                  { this.userId = userId; }
    public void setStatut(String statut)               { this.statut = statut; }
    public void setTotalTtc(double totalTtc)           { this.totalTtc = totalTtc; }
    public void setAdresseLivraison(String adresse)    { this.adresseLivraison = adresse; }
    public void setCreatedAt(String createdAt)         { this.createdAt = createdAt; }
    public void setPrenomClient(String prenomClient)   { this.prenomClient = prenomClient; }
    public void setNomClient(String nomClient)         { this.nomClient = nomClient; }

    @Override
    public String toString() {
        return "#" + id + " — " + getClientNom() + " (" + totalTtc + "€) — " + statut;
    }
}
