package models;

public class Produit {
    private int id;
    private String nom;
    private String description;
    private double prix;
    private int stock;
    private String marque;
    private String imageUrl;
    private double noteMoyenne;
    private int nbAvis;
    private boolean isVegan;
    private boolean isActive;
    private int categorieId;

    // Constructeur complet
    public Produit(int id, String nom, String description, double prix, int stock,
                   String marque, String imageUrl, double noteMoyenne, int nbAvis,
                   boolean isVegan, boolean isActive, int categorieId) {
        this.id           = id;
        this.nom          = nom;
        this.description  = description;
        this.prix         = prix;
        this.stock        = stock;
        this.marque       = marque;
        this.imageUrl     = imageUrl;
        this.noteMoyenne  = noteMoyenne;
        this.nbAvis       = nbAvis;
        this.isVegan      = isVegan;
        this.isActive     = isActive;
        this.categorieId  = categorieId;
    }

    // Constructeur vide
    public Produit() {}

    // Getters
    public int getId()              { return id; }
    public String getNom()          { return nom; }
    public String getDescription()  { return description; }
    public double getPrix()         { return prix; }
    public int getStock()           { return stock; }
    public String getMarque()       { return marque; }
    public String getImageUrl()     { return imageUrl; }
    public double getNoteMoyenne()  { return noteMoyenne; }
    public int getNbAvis()          { return nbAvis; }
    public boolean isVegan()        { return isVegan; }
    public boolean isActive()       { return isActive; }
    public int getCategorieId()     { return categorieId; }

    // Setters
    public void setId(int id)                    { this.id = id; }
    public void setNom(String nom)               { this.nom = nom; }
    public void setDescription(String desc)      { this.description = desc; }
    public void setPrix(double prix)             { this.prix = prix; }
    public void setStock(int stock)              { this.stock = stock; }
    public void setMarque(String marque)         { this.marque = marque; }
    public void setImageUrl(String imageUrl)     { this.imageUrl = imageUrl; }
    public void setVegan(boolean isVegan)        { this.isVegan = isVegan; }
    public void setActive(boolean isActive)      { this.isActive = isActive; }
    public void setCategorieId(int categorieId)  { this.categorieId = categorieId; }

    @Override
    public String toString() { return nom + " — " + marque + " (" + prix + "€)"; }
}