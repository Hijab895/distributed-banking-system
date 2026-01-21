package com.distributedbank.common;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:bank_system.db";
    private static final String SCHEMA_FILE = "db/schema.sql";
    
    private static Connection instance = null;

    private DatabaseManager() {}

    public static synchronized Connection getConnection() throws SQLException {
        if (instance == null || instance.isClosed()) {
            try {
                Class.forName("org.sqlite.JDBC");
                instance = DriverManager.getConnection(DB_URL);
                instance.createStatement().execute("PRAGMA foreign_keys = ON;");
                
                initializeDatabase(instance);
                
                System.out.println("Database connected: " + DB_URL);
            } catch (ClassNotFoundException e) {
                throw new SQLException("SQLite Driver not found.", e);
            }
        }
        return instance;
    }

    private static void initializeDatabase(Connection conn) {
        try (Statement stmt = conn.createStatement()) {
            if (Files.exists(Paths.get(SCHEMA_FILE))) {
                String sql = new String(Files.readAllBytes(Paths.get(SCHEMA_FILE)));
                stmt.execute(sql);
            } else {
                System.out.println("Schema file not found at " + SCHEMA_FILE + " - Skipping auto-init.");
            }
        } catch (IOException | SQLException e) {
            System.out.println("Database check: Tables already exist or schema error.");
        }
    }
}
// Manages connection the SQLite database (bank_system.db). It automatically initializes the database schema from db/schema.sql on startup and enforces strict Foreign Key constraints to ensure data integrity.
//Used By: It is used exclusively by the Data Access Layer: BankDAO,BranchDAO,AccountDAO,TransactionDAO,AuditDAO.
