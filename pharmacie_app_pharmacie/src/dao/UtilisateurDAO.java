package dao;

import modele.Utilisateur;
import util.SingletonConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAO {

    private Connection conn = SingletonConnection.getInstance();

    public Utilisateur authenticate(String nom, String mdp) {
        String sql = "SELECT * FROM utilisateur WHERE nom_utilisateur=? AND mot_de_passe=?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nom);
            ps.setString(2, mdp);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<Utilisateur> findAll() {
        List<Utilisateur> list = new ArrayList<>();

        String sql = "SELECT * FROM utilisateur ORDER BY nom_utilisateur";

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) list.add(map(rs));

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean insert(Utilisateur u) {
        String sql = "INSERT INTO utilisateur(nom_utilisateur, mot_de_passe, role) VALUES (?,?,?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getNomUtilisateur());
            ps.setString(2, u.getMotDePasse());
            ps.setString(3, u.getRole());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(Utilisateur u) {
        String sql = "UPDATE utilisateur SET nom_utilisateur=?, mot_de_passe=?, role=? WHERE id_user=?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getNomUtilisateur());
            ps.setString(2, u.getMotDePasse());
            ps.setString(3, u.getRole());
            ps.setInt(4, u.getIdUser());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM utilisateur WHERE id_user=?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Utilisateur map(ResultSet rs) throws SQLException {
        return new Utilisateur(
                rs.getInt("id_user"),
                rs.getString("nom_utilisateur"),
                rs.getString("mot_de_passe"),
                rs.getString("role")
        );
    }
}