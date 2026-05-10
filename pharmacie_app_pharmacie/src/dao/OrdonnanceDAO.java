package dao;

import modele.*;
import util.SingletonConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrdonnanceDAO {

    private final Connection conn = SingletonConnection.getInstance();

    public List<Ordonnance> findAll() {

        List<Ordonnance> list = new ArrayList<>();

        String sql = "SELECT * FROM ordonnance ORDER BY date DESC";

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Ordonnance o = mapBase(rs);
                o.setLignes(findLignes(o.getIdOrdonnance()));
                list.add(o);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public Ordonnance findById(int id) {

        String sql = "SELECT * FROM ordonnance WHERE id_ordonnance=?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Ordonnance o = mapBase(rs);
                o.setLignes(findLignes(id));
                return o;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
    public List<LigneOrdonnance> findLignes(int idOrd) {

        List<LigneOrdonnance> list = new ArrayList<>();

        String sql = """
                SELECT lo.id_medicament, lo.quantite,
                       m.nom, m.description, m.prix, m.stock, m.date_expiration
                FROM ligne_ordonnance lo
                JOIN medicament m ON lo.id_medicament = m.id_medicament
                WHERE lo.id_ordonnance=?
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idOrd);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Medicament m = new Medicament(
                        rs.getInt("id_medicament"),
                        rs.getString("nom"),
                        rs.getString("description"),
                        rs.getDouble("prix"),
                        rs.getInt("stock"),
                        rs.getDate("date_expiration")
                );

                list.add(new LigneOrdonnance(null, m, rs.getInt("quantite")));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public List<Ordonnance> findToday() {

        List<Ordonnance> list = new ArrayList<>();

        String sql = "SELECT * FROM ordonnance WHERE DATE(date) = CURDATE()";

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Ordonnance o = mapBase(rs);
                o.setLignes(findLignes(o.getIdOrdonnance()));
                list.add(o);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
    public List<Ordonnance> findByClient(int idClient) {

        List<Ordonnance> list = new ArrayList<>();

        String sql = "SELECT * FROM ordonnance WHERE id_client=? ORDER BY date DESC";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idClient);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Ordonnance o = mapBase(rs);
                o.setLignes(findLignes(o.getIdOrdonnance()));
                list.add(o);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
    public int countToday() {

        String sql = "SELECT COUNT(*) FROM ordonnance WHERE DATE(date) = CURDATE()";

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
        	// retourner la premiere colonne du resultat (count ) 

            if (rs.next()) return rs.getInt(1);

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }
    public double revenueToday() {
        String sql = """
            SELECT SUM(lo.quantite * m.prix)
            FROM ligne_ordonnance lo
            JOIN ordonnance o ON lo.id_ordonnance = o.id_ordonnance
            JOIN medicament m ON lo.id_medicament = m.id_medicament
            WHERE DATE(o.date) = CURDATE()
        """;

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) return rs.getDouble(1);

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }
    public int insert(Ordonnance o) {

        String sql = "INSERT INTO ordonnance(date, notes, id_client, id_user) VALUES (?,?,?,?)";

        try {
        	// desactive l'enregistrement automatique 
            conn.setAutoCommit(false);

            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            ps.setDate(1, new java.sql.Date(o.getDate().getTime()));
            ps.setString(2, o.getNotes());
            ps.setInt(3, o.getClient().getIdClient());
            ps.setInt(4, o.getUtilisateur().getIdUser());
            // enregiste l'ordonnace dans la base 

            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();

            if (rs.next()) {

                int id = rs.getInt(1);

                for (LigneOrdonnance l : o.getLignes()) {
                    insertLigne(id, l);
                }

                conn.commit();
                return id;
            }

        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
        }

        return -1;
    }

    private void insertLigne(int idOrd, LigneOrdonnance l) throws SQLException {

        String sql = "INSERT INTO ligne_ordonnance(id_ordonnance, id_medicament, quantite) VALUES (?,?,?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idOrd);
            ps.setInt(2, l.getMedicament().getIdMedicament());
            ps.setInt(3, l.getQuantite());

            ps.executeUpdate();
        }
    }
    public boolean delete(int id) {

        try {
            conn.setAutoCommit(false);

            PreparedStatement ps1 = conn.prepareStatement(
                    "DELETE FROM ligne_ordonnance WHERE id_ordonnance=?"
            );
            ps1.setInt(1, id);
            ps1.executeUpdate();

            PreparedStatement ps2 = conn.prepareStatement(
                    "DELETE FROM ordonnance WHERE id_ordonnance=?"
            );
            ps2.setInt(1, id);

            int res = ps2.executeUpdate();

            conn.commit();
            return res > 0;

        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ex) {}
            e.printStackTrace();
        }

        return false;
    }

    private Ordonnance mapBase(ResultSet rs) throws SQLException {

        Client c = new Client(rs.getInt("id_client"), null, null, 0);
        Utilisateur u = new Utilisateur(rs.getInt("id_user"), null, null, null);

        return new Ordonnance(
                rs.getInt("id_ordonnance"),
                rs.getDate("date"),
                rs.getString("notes"),
                c,
                u
        );
    }
}