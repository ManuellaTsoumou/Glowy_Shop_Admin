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

    // Constructeur complet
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

    // Constructeur vide
    public Commande() {}

    // Getters
    public int getId()                   { return id; }
    public int getUserId()               { return userId; }
    public String getStatut()            { return statut; }
    public double getTotalTtc()          { return totalTtc; }
    public String getAdresseLivraison()  { return adresseLivraison; }
    public String getCreatedAt()         { return createdAt; }
    public String getPrenomClient()      { return prenomClient; }
    public String getNomClient()         { return nomClient; }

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
        return "#" + id + " — " + prenomClient + " " + nomClient + " (" + totalTtc + "€) — " + statut;
    }
}