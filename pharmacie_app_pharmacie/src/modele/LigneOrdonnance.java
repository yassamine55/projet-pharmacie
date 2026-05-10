package modele;

public class LigneOrdonnance {

    private Ordonnance ordonnance;
    private Medicament medicament;
    private int quantite;

    public LigneOrdonnance(Ordonnance ordonnance, Medicament medicament, int quantite) {
        this.ordonnance = ordonnance;
        this.medicament = medicament;
        this.quantite = quantite;
    }

    public double getTotal() {
        return medicament.getPrix() * quantite;
    }

    public Ordonnance getOrdonnance() { return ordonnance; }
    public void setOrdonnance(Ordonnance ordonnance) { this.ordonnance = ordonnance; }

    public Medicament getMedicament() { return medicament; }
    public void setMedicament(Medicament medicament) { this.medicament = medicament; }

    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
}