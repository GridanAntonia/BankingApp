package repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfiguration {
    private static Connection connection = null;

    private DatabaseConfiguration() {}

    public static Connection getConnection() {
        if (connection == null) {
            try {
                String url = "jdbc:postgresql://localhost:5432/bankingapp";
                String user = "postgres";
                String password = "postgres";
                connection = DriverManager.getConnection(url, user, password);
            } catch (SQLException e) {
                System.err.println("Eroare DB: " + e.getMessage());
            }
        }
        return connection;
    }
}