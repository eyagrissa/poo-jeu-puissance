package app.mvc.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DAOPartie {
    private final DatabaseConnection dbConnection; // Singleton

    public DAOPartie() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    public void insert(Partie p) { // CRUD - Create
        try {
            Connection conn = dbConnection.getConnection();
            if (conn != null && dbConnection.isConnected()) {
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO partie(j1, j2, scorej1, scorej2, date) VALUES(?, ?, ?, ?, ?)",
                        PreparedStatement.RETURN_GENERATED_KEYS);
                ps.setInt(1, p.getJ1().getId());
                ps.setInt(2, p.getJ2().getId());
                ps.setInt(3, p.getScoreJ1());
                ps.setInt(4, p.getScoreJ2());
                ps.setString(5, p.getDate().toString());
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    p.setId(rs.getInt(1));
                }
                System.out.println("DAOPartie: partie inseree");
            }
        } catch (SQLException e) {
            System.err.println("DAOPartie insert error: " + e.getMessage());
        }
    }

    public void update(Partie p) {
        // pas utilise
    }

    public List<Partie> findAll() { // CRUD - Read
        List<Partie> liste = new ArrayList<>();
        try {
            Connection conn = dbConnection.getConnection();
            if (conn != null && dbConnection.isConnected()) {
                PreparedStatement ps = conn.prepareStatement("SELECT * FROM partie");
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    Joueur j1 = new Joueur(rs.getInt("j1"), "", rs.getInt("scorej1"));
                    Joueur j2 = new Joueur(rs.getInt("j2"), "", rs.getInt("scorej2"));
                    Partie p = new Partie(j1, j2);
                    p.setId(rs.getInt("id"));
                    liste.add(p);
                }
            }
        } catch (SQLException e) {
            System.err.println("DAOPartie findAll error: " + e.getMessage());
        }
        return liste;
    }
}