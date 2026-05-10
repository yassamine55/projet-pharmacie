package dao;

import modele.Client;
import util.SingletonConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {
    private Connection conn = SingletonConnection.getInstance();
    public List<Client> findAll() {
        List<Client> list = new ArrayList<>();
        String sql = "SELECT * FROM client ORDER BY nom_complet";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(map(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public Client findById(int id) {
        String sql = "SELECT * FROM client WHERE id_client=?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean insert(Client c) {
        String sql = "INSERT INTO client(nom_complet, adresse, credit) VALUES (?,?,?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNomComplet());
            ps.setString(2, c.getAdresse());
            ps.setDouble(3, c.getCredit());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(Client c) {
        String sql = "UPDATE client SET nom_complet=?, adresse=?, credit=? WHERE id_client=?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNomComplet());
            ps.setString(2, c.getAdresse());
            ps.setDouble(3, c.getCredit());
            ps.setInt(4, c.getIdClient());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int id) {
        // Suppression en cascade dans une transaction :
        // 1) lignes_ordonnance  2) ordonnances  3) client
        try {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE lo FROM ligne_ordonnance lo " +
                    "JOIN ordonnance o ON lo.id_ordonnance = o.id_ordonnance " +
                    "WHERE o.id_client = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM ordonnance WHERE id_client = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }

            int rows;
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM client WHERE id_client = ?")) {
                ps.setInt(1, id);
                rows = ps.executeUpdate();
            }

            conn.commit();
            return rows > 0;

        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return false;
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
        }
    }
    private Client map(ResultSet rs) throws SQLException {
        return new Client(
                rs.getInt("id_client"),
                rs.getString("nom_complet"),
                rs.getString("adresse"),
                rs.getDouble("credit")
        );
    }
}