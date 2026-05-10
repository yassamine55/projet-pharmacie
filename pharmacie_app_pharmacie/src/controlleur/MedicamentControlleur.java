package controlleur;

import dao.MedicamentDAO;
import modele.Medicament;

import java.util.List;
import java.util.ArrayList;
import java.util.Date;

public class MedicamentControlleur {

    private final MedicamentDAO dao = new MedicamentDAO();
    public List<Medicament> getAll() {
        return dao.findAll();
    }

    public Medicament getById(int id) {
        return dao.findById(id);
    }

    public List<Medicament> search(String kw) {
        List<Medicament> result = new ArrayList<>();
        if (kw == null || kw.trim().isEmpty()) return getAll();

        for (Medicament m : dao.findAll()) {
            if (m.getNom().toLowerCase().contains(kw.toLowerCase())
                    || m.getDescription().toLowerCase().contains(kw.toLowerCase())) {
                result.add(m);
            }
        }
        return result;
    }
    public List<Medicament> getStockFaible(int limite) {
        List<Medicament> alertes = new ArrayList<>();
        for (Medicament m : dao.findAll()) {
            if (m.getStock() <= limite) {
                alertes.add(m);
            }
        }
        return alertes;
    }


    public List<Medicament> getExpiresBientot(int jours) {
        List<Medicament> alertes = new ArrayList<>();
        Date aujourdhui = new Date();
        long joursEnMilli = (long) jours * 24 * 60 * 60 * 1000;
        Date dateLimite = new Date(aujourdhui.getTime() + joursEnMilli);

        for (Medicament m : dao.findAll()) {
            if (m.getDateExpiration() != null) {
                if (m.getDateExpiration().before(dateLimite)) {
                    alertes.add(m);
                }
            }
        }
        return alertes;
    }
    public boolean ajouter(String nom, String desc, double prix, int stock, Date exp) {
        if (nom == null || nom.trim().isEmpty() || prix < 0 || stock < 0) return false;
        return dao.insert(new Medicament(0, nom.trim(), desc, prix, stock, exp));
    }

    public boolean modifier(int id, String nom, String desc, double prix, int stock, Date exp) {
        if (nom == null || nom.trim().isEmpty()) return false;
        return dao.update(new Medicament(id, nom.trim(), desc, prix, stock, exp));
    }

    public boolean supprimer(int id) {
        return dao.delete(id);
    }

    public boolean updateStock(int idMedicament, int newStock) {
        Medicament m = dao.findById(idMedicament);
        if (m == null || newStock < 0) return false;

        m.setStock(newStock);
        return dao.update(m);
    }

    public void ajusterStock(int id, int delta) {
        Medicament m = dao.findById(id);
        if (m == null) return;

        int nouveauStock = m.getStock() + delta;
        if (nouveauStock < 0) nouveauStock = 0;
        
        m.setStock(nouveauStock);
        dao.update(m);
    }
}