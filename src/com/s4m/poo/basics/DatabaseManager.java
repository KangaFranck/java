package com.s4m.poo.basics;

import java.sql.*;

public class DatabaseManager {
    private static final String URL_BASE = "jdbc:mysql://localhost:3306/";
    private static final String URL = "jdbc:mysql://localhost:3306/gestion_etudiants";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    private static final String DB_NAME = "gestion_etudiants";
    private static Connection connection = null;
    
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return connection;
    }
    
    public static void initDatabase() throws SQLException {
        try (Connection tempConn = DriverManager.getConnection(URL_BASE, USER, PASSWORD);
             Statement stmt = tempConn.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
        }
        
        Connection conn = getConnection();
        String tableEtudiants = "CREATE TABLE IF NOT EXISTS etudiants (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "nom VARCHAR(100) NOT NULL, " +
                "moyenne DOUBLE DEFAULT 0.0, " +
                "avis VARCHAR(50) DEFAULT '', " +
                "UNIQUE KEY unique_nom (nom))";
        
        String tableNotations = "CREATE TABLE IF NOT EXISTS notations (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "etudiant_id INT NOT NULL, " +
                "note DOUBLE NOT NULL, " +
                "coef DOUBLE NOT NULL, " +
                "FOREIGN KEY (etudiant_id) REFERENCES etudiants(id) ON DELETE CASCADE)";
        
        Statement stmt = conn.createStatement();
        stmt.executeUpdate(tableEtudiants);
        stmt.executeUpdate(tableNotations);
        stmt.close();
        System.out.println("✓ Base de données initialisée avec succès");
    }
    
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✓ Connexion fermée");
            }
        } catch (SQLException e) {
            System.err.println("Erreur: " + e.getMessage());
        }
    }
    
    public static void supprimerToutesLesDonnees() throws SQLException {
        Connection conn = getConnection();
        Statement stmt = conn.createStatement();
        stmt.executeUpdate("DELETE FROM notations");
        stmt.executeUpdate("DELETE FROM etudiants");
        stmt.close();
        System.out.println("✓ Données supprimées");
    }
    
    public static ResultSet executeQuery(String query, Object... params) throws SQLException {
        PreparedStatement pstmt = getConnection().prepareStatement(query);
        setParameters(pstmt, params);
        return pstmt.executeQuery();
    }
    
    public static int executeUpdate(String query, Object... params) throws SQLException {
        PreparedStatement pstmt = getConnection().prepareStatement(query);
        setParameters(pstmt, params);
        int result = pstmt.executeUpdate();
        pstmt.close();
        return result;
    }
    
    public static int executeInsert(String query, Object... params) throws SQLException {
        PreparedStatement pstmt = getConnection().prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
        setParameters(pstmt, params);
        pstmt.executeUpdate();
        ResultSet rs = pstmt.getGeneratedKeys();
        int id = rs.next() ? rs.getInt(1) : -1;
        rs.close();
        pstmt.close();
        return id;
    }
    
    private static void setParameters(PreparedStatement pstmt, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object param = params[i];
            if (param instanceof String) {
                pstmt.setString(i + 1, (String) param);
            } else if (param instanceof Integer) {
                pstmt.setInt(i + 1, (Integer) param);
            } else if (param instanceof Double) {
                pstmt.setDouble(i + 1, (Double) param);
            } else {
                pstmt.setObject(i + 1, param);
            }
        }
    }
}

