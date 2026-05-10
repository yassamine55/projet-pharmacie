package controlleur;

import dao.OrdonnanceDAO;
import modele.Client;
import modele.LigneOrdonnance;
import modele.Ordonnance;
import modele.Utilisateur;

import java.util.Date;
import java.util.List;

public class OrdonnanceControlleur {

    private final OrdonnanceDAO dao = new OrdonnanceDAO();
    public List<Ordonnance> getAll() {
        return dao.findAll();
    }

    public Ordonnance getById(int id) {
        return dao.findById(id);
    }
    public int countToday() {
        return dao.countToday();
    }

    public double revenueToday() {
        return dao.revenueToday();
    }

    public List<Ordonnance> getTodayOrdonnances() {
        return dao.findToday();
    }

    public List<Ordonnance> getByClient(int idClient) {
        return dao.findByClient(idClient);
    }
    public int creer(Client client,
                     Utilisateur user,
                     String notes,
                     List<LigneOrdonnance> lignes) {

        if (client == null || user == null || lignes == null || lignes.isEmpty())
            return -1;

        Ordonnance o = new Ordonnance(0, new Date(), notes, client, user);
        o.setLignes(lignes);

        return dao.insert(o);
    }
    public boolean supprimer(int id) {
        return dao.delete(id);
    }
}