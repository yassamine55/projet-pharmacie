package controlleur;

import dao.UtilisateurDAO;
import modele.Utilisateur;
import java.util.List;

public class UtilisateurControlleur {

    private final UtilisateurDAO dao = new UtilisateurDAO();
    private Utilisateur utilisateurConnecte;

    public Utilisateur authenticate(String nom, String mdp) {
        utilisateurConnecte = dao.authenticate(nom, mdp);
        return utilisateurConnecte;
    }

    public Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }

    public void deconnecter() {
        utilisateurConnecte = null;
    }

    public List<Utilisateur> getAll() {
        return dao.findAll();
    }

    public boolean ajouter(String nom, String mdp, String role) {
        if (nom == null || nom.trim().isEmpty()) return false;
        return dao.insert(new Utilisateur(0, nom.trim(), mdp, role));
    }

    public boolean modifier(int id, String nom, String mdp, String role) {
        return dao.update(new Utilisateur(id, nom.trim(), mdp, role));
    }

    public boolean supprimer(int id) {
        return dao.delete(id);
    }

    public boolean isAdmin() {
        return utilisateurConnecte != null &&
                "ADMIN".equalsIgnoreCase(utilisateurConnecte.getRole());
    }

    public boolean isPharmacien() {
        return utilisateurConnecte != null &&
                "PHARMACIEN".equalsIgnoreCase(utilisateurConnecte.getRole());
    }
}