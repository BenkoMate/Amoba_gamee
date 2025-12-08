package org.example.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.h2.tools.Server;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DatabaseManager {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseManager.class);
    private static final String DB_URL = "jdbc:h2:./amoba_highscore_db;AUTO_SERVER=TRUE";
    private static final String USER = "Mate";
    private static final String PASS = "";

    private Server webServer;

    public DatabaseManager() {
        try {
            webServer = Server.createWebServer("-web", "-webAllowOthers", "-webPort", "8081").start();
            System.out.println("\n----------------------------------------------------------");
            System.out.println("H2 Adatbázis Web Konzol elérhető itt: " + webServer.getURL());
            System.out.println("User: " + USER);
            System.out.println("Password: (Nem kell jelszó!)");
            System.out.println("----------------------------------------------------------\n");

            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                 Statement stmt = conn.createStatement()) {
                String sql = "CREATE TABLE IF NOT EXISTS highscore " +
                        "(name VARCHAR(255) PRIMARY KEY, wins INT)";
                stmt.executeUpdate(sql);
            }
        } catch (SQLException e) {
            logger.error("Hiba az adatbázis létrehozásakor", e);
        }
    }

    public void stopServer() {
        if (webServer != null) {
            webServer.stop();
        }

    }

    public void saveWin(String playerName) {
        String mergeSql = "MERGE INTO highscore (name, wins) KEY (name) " +
                "VALUES (?, COALESCE((SELECT wins FROM highscore WHERE name = ?), 0) + 1)";
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(mergeSql)) {
            pstmt.setString(1, playerName);
            pstmt.setString(2, playerName);
            pstmt.executeUpdate();
            logger.info("Győzelem rögzítve: {}", playerName);
        } catch (SQLException e) {
            logger.error("Hiba a mentéskor", e);
        }
    }

    public void displayHighScores() {
        String sql = "SELECT * FROM highscore ORDER BY wins DESC LIMIT 10";
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n=== HIGH SCORE ===");
            while (rs.next()) {
                System.out.printf("%s: %d győzelem%n", rs.getString("name"), rs.getInt("wins"));
            }
            System.out.println("==================\n");

        } catch (SQLException e) {
            logger.error("Hiba a lekérdezéskor", e);
        }
    }
}