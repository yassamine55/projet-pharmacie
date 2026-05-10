package modele;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Ordonnance {

    private int idOrdonnance;
    private Date date;
    private String notes;

    private Client client;
    private Utilisateur utilisateur;

    private List<LigneOrdonnance> lignes = new ArrayList<>();

    public Ordonnance(int idOrdonnance, Date date, String notes, Client client, Utilisateur utilisateur) {
        this.idOrdonnance = idOrdonnance;
        this.date = date;
        this.notes = notes;
        this.client = client;
        this.utilisateur = utilisateur;
    }

    public double getTotal() {
        return lignes.stream()
                .mapToDouble(LigneOrdonnance::getTotal)
                .sum();
    }

    // getters & setters
    public int getIdOrdonnance() { return idOrdonnance; }
    public void setIdOrdonnance(int idOrdonnance) { this.idOrdonnance = idOrdonnance; }

    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }

    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }

    public List<LigneOrdonnance> getLignes() { return lignes; }
    public void setLignes(List<LigneOrdonnance> lignes) { this.lignes = lignes; }
}