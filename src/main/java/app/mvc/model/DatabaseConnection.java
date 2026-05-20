package app.mvc.model;

import java.sql.*;

/**
 * DatabaseConnection - Singleton Pattern
 * Gestiona la conexión única a la base de datos
 * Evita múltiples conexiones y centraliza la configuración
 * 
 * @author Patrón Singleton
 */
public class DatabaseConnection {

    // Instancia única del Singleton
    private static DatabaseConnection instance;

    // Conexión a la base de datos
    private Connection connection;

    // Configuración de la BD
    private static final String URL = "jdbc:mysql://localhost:3306/puissance4";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    private boolean isConnected = false;

    /**
     * Constructor privado - evita la instanciación directa
     */
    private DatabaseConnection() {
        connect();
    }

    /**
     * Obtiene la instancia única del Singleton
     * Double-checked locking para thread-safety
     * 
     * @return DatabaseConnection - Instancia única
     */
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }

    /**
     * Establece la conexión a la base de datos
     */
    private void connect() {
        try {
            // Cargar el driver MySQL
            Class.forName(DRIVER);

            // Establecer la conexión
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            isConnected = true;
            System.out.println("DatabaseConnection (Singleton): connexion reussie");

        } catch (ClassNotFoundException e) {
            isConnected = false;
            System.err.println("DatabaseConnection: Driver MySQL no encontrado - " + e.getMessage());
        } catch (SQLException e) {
            isConnected = false;
            System.err.println("DatabaseConnection: Error de conexión - " + e.getMessage());
        }
    }

    /**
     * Obtiene la conexión actual
     * Verifica si aún es válida y reconecta si es necesario
     * 
     * @return Connection - Conexión a la base de datos
     */
    public Connection getConnection() {
        try {
            // Verificar si la conexión sigue válida
            if (connection == null || connection.isClosed()) {
                connect();
            }
        } catch (SQLException e) {
            System.err.println("DatabaseConnection: Error verificando conexión - " + e.getMessage());
            connect();
        }
        return connection;
    }

    /**
     * Verifica si la conexión está activa
     * 
     * @return boolean - true si está conectado
     */
    public boolean isConnected() {
        try {
            if (connection != null && !connection.isClosed()) {
                return true;
            }
        } catch (SQLException e) {
            System.err.println("DatabaseConnection: Error verificando estado - " + e.getMessage());
        }
        return false;
    }

    /**
     * Cierra la conexión
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                isConnected = false;
                System.out.println("DatabaseConnection: Conexión cerrada");
            }
        } catch (SQLException e) {
            System.err.println("DatabaseConnection: Error cerrando conexión - " + e.getMessage());
        }
    }

    /**
     * Reinicia la conexión (cierra la actual y abre una nueva)
     */
    public void reconnect() {
        closeConnection();
        connect();
    }
}
