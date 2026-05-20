package app.mvc.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAOJoueur - Data Access Object for Joueur
 * Uses a singleton database connection
 * Implements CRUD: Create, Read, Update
 */
public class DAOJoueur implements DAO<Joueur> {

    private DatabaseConnection dbConnection; // Uso del Singleton

    public DAOJoueur() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * CRUD - Read: Obtiene todos los jugadores
     */
    @Override
    public List<Joueur> findAll() {
        List<Joueur> liste = new ArrayList<>();
        try {
            Connection conn = dbConnection.getConnection();
            if (conn != null && dbConnection.isConnected()) {
                PreparedStatement ps = conn.prepareStatement("SELECT * FROM joueur");
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    liste.add(new Joueur(
                            rs.getInt("id"),
                            rs.getString("nom"),
                            rs.getInt("score")));
                }
                System.out.println("DAOJoueur: " + liste.size() + " joueurs lus");
            }
        } catch (SQLException e) {
            System.err.println("DAOJoueur findAll error: " + e.getMessage());
        }
        return liste;
    }

    /**
     * CRUD - Update: Update a player
     */
    @Override
    public void update(Joueur j) {
        try {
            Connection conn = dbConnection.getConnection();
            if (conn != null && dbConnection.isConnected()) {
                PreparedStatement ps = conn.prepareStatement("UPDATE joueur SET score=? WHERE id=?");
                ps.setInt(1, j.getScore());
                ps.setInt(2, j.getId());
                ps.executeUpdate();
                System.out.println("DAOJoueur: Joueur " + j.getId() + " mis a jour");
            }
        } catch (SQLException e) {
            System.err.println("DAOJoueur update error: " + e.getMessage());
        }
    }

    /**
     * CRUD - Create: Insert a new player
     */
    @Override
    public void insert(Joueur j) {
        try {
            Connection conn = dbConnection.getConnection();
            if (conn != null && dbConnection.isConnected()) {
                PreparedStatement ps = conn.prepareStatement("INSERT INTO joueur(nom, score) VALUES(?, ?)");
                ps.setString(1, j.getNom());
                ps.setInt(2, j.getScore());
                ps.executeUpdate();
                System.out.println("DAOJoueur: Joueur " + j.getNom() + " insere");
            }
        } catch (SQLException e) {
            System.err.println("DAOJoueur insert error: " + e.getMessage());
        }
    }
}