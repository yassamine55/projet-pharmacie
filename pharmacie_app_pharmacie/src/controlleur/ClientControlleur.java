package controlleur;

import dao.ClientDAO;
import modele.Client;

import java.util.List;
import java.util.ArrayList;

public class ClientControlleur {

    private final ClientDAO dao = new ClientDAO();

    public List<Client> getAll() {
        return dao.findAll();
    }

    public List<Client> search(String kw) {
        List<Client> result = new ArrayList<>();
        if (kw == null) return getAll();
        String kwLower = kw.toLowerCase();
        for (Client c : dao.findAll()) {
            String nom     = c.getNomComplet() != null ? c.getNomComplet().toLowerCase() : "";
            String adresse = c.getAdresse()    != null ? c.getAdresse().toLowerCase()    : "";
            if (nom.contains(kwLower) || adresse.contains(kwLower)) result.add(c);
        }
        return result;
    }

    public Client getById(int id) {
        return dao.findById(id);
    }

    public boolean ajouter(String nom, String adresse, double credit) {
        if (nom == null || nom.trim().isEmpty()) return false;
        return dao.insert(new Client(0, nom.trim(), adresse, credit));
    }

    public boolean modifier(int id, String nom, String adresse, double credit) {
        if (nom == null || nom.trim().isEmpty()) return false;
        return dao.update(new Client(id, nom.trim(), adresse, credit));
    }

    public boolean supprimer(int id) {
        return dao.delete(id);
    }
    public boolean ajouterCredit(int id, double montant) {
        Client c = dao.findById(id);
        if (c == null) return false;

        double newCredit = c.getCredit() + montant;
        if (newCredit < 0) return false;

        c.setCredit(newCredit);
        return dao.update(c);
    }
}