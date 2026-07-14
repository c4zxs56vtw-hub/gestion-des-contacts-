package com.gestioncontacts;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {

    private static final String URL =
            "jdbc:sqlite:contacts.db";

    public static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(URL);
    }

    public static void creerTable() {

        String sql = """
                CREATE TABLE IF NOT EXISTS contacts (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nom TEXT NOT NULL,
                    telephone TEXT NOT NULL UNIQUE,
                    email TEXT NOT NULL,
                    adresse TEXT
                )
                """;

        try (
                Connection connexion = getConnection();
                Statement statement = connexion.createStatement()
        ) {
            statement.execute(sql);

            System.out.println(
                    "La base de données est prête."
            );

        } catch (SQLException e) {
            System.out.println(
                    "Erreur de base de données : "
                            + e.getMessage()
            );
        }
    }
}