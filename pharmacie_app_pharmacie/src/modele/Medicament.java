package modele;

import java.util.Date;

public class Medicament {
    private int idMedicament;
    private String nom;
    private String description;
    private double prix;
    private int stock;
    private Date dateExpiration;


    public Medicament(int idMedicament, String nom, String description, double prix, int stock, Date dateExpiration) {
        this.idMedicament = idMedicament;
        this.nom = nom;
        this.description = description;
        this.prix = prix;
        this.stock = stock;
        this.dateExpiration = dateExpiration;
    }

    public int getIdMedicament() { return idMedicament; }
    public void setIdMedicament(int idMedicament) { this.idMedicament = idMedicament; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public Date getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(Date dateExpiration) { this.dateExpiration = dateExpiration; }
}