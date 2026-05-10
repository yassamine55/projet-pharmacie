package dao;
//acces à la base donnée : data acces objet 

import modele.Medicament;
import util.SingletonConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicamentDAO {

    private final Connection conn = SingletonConnection.getInstance();

    public List<Medicament> findAll() {
        List<Medicament> list = new ArrayList<>();

        String sql = "SELECT * FROM medicament ORDER BY nom";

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

    public Medicament findById(int id) {
        String sql = "SELECT * FROM medicament WHERE id_medicament=?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean insert(Medicament m) {
        String sql = "INSERT INTO medicament(nom, description, prix, stock, date_expiration) VALUES (?,?,?,?,?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, m.getNom());
            ps.setString(2, m.getDescription());
            ps.setDouble(3, m.getPrix());
            ps.setInt(4, m.getStock());
            if (m.getDateExpiration() != null) {
                ps.setDate(5, new java.sql.Date(m.getDateExpiration().getTime()));
            } else {
                ps.setDate(5, null);
            }

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(Medicament m) {
        String sql = "UPDATE medicament SET nom=?, description=?, prix=?, stock=?, date_expiration=? WHERE id_medicament=?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, m.getNom());
            ps.setString(2, m.getDescription());
            ps.setDouble(3, m.getPrix());
            ps.setInt(4, m.getStock());
            
            if (m.getDateExpiration() != null) {
                ps.setDate(5, new java.sql.Date(m.getDateExpiration().getTime()));
            } else {
                ps.setDate(5, null);
            }

            ps.setInt(6, m.getIdMedicament());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM medicament WHERE id_medicament=?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    private Medicament map(ResultSet rs) throws SQLException {
        return new Medicament(
                rs.getInt("id_medicament"),
                rs.getString("nom"),
                rs.getString("description"),
                rs.getDouble("prix"),
                rs.getInt("stock"),
                rs.getDate("date_expiration")
        );
    }
    public boolean updateStock(int id, int newStock) {
        String sql = "UPDATE medicament SET stock=? WHERE id_medicament=?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newStock);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}