package app.mvc.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class DAOCoup {
    private final DatabaseConnection dbConnection; // Singleton

    public DAOCoup() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    public void insert(int idPartie, int idCoup, Coup c) { // CRUD - Create
        try {
            Connection conn = dbConnection.getConnection();
            if (conn != null && dbConnection.isConnected()) {
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO coup(idp, idc, coupj1, coupj2) VALUES(?, ?, ?, ?)");
                ps.setInt(1, idPartie);
                ps.setInt(2, idCoup);
                ps.setInt(3, c.getCoupJ1());
                ps.setInt(4, c.getCoupJ2());
                ps.executeUpdate();
                System.out.println("DAOCoup: coup insere");
            }
        } catch (SQLException e) {
            System.err.println("DAOCoup insert error: " + e.getMessage());
        }
    }
}