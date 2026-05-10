package modele;

public class Client {
    private int idClient;
    private String nomComplet;
    private String adresse;
    private double credit;

    public Client(int idClient, String nomComplet, String adresse, double credit) {
        this.idClient = idClient;
        this.nomComplet = nomComplet;
        this.adresse = adresse;
        this.credit = credit;
    }
    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }

    public String getNomComplet() { return nomComplet; }
    public void setNomComplet(String nomComplet) { this.nomComplet = nomComplet; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public double getCredit() { return credit; }
    public void setCredit(double credit) { this.credit = credit; }
}