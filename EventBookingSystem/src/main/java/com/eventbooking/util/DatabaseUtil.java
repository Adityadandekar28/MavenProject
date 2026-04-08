package com.eventbooking.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Utility class for managing H2 database connections and schema initialization.
 * Uses a file-based H2 database so data persists between runs.
 */
public class DatabaseUtil {

    // File-based H2 DB stored in user's home directory
    private static final String DB_URL  = "jdbc:h2:./eventbooking_db;DB_CLOSE_DELAY=-1";
    private static final String DB_USER = "sa";
    private static final String DB_PASS = "";

    private static Connection connection;

    /**
     * Returns a singleton Connection to the H2 database.
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
        }
        return connection;
    }

    /**
     * Initializes the database schema (tables) if they do not already exist.
     * Also seeds a default admin and sample events on first run.
     */
    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // ── USERS TABLE ──────────────────────────────────────────────
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS users (" +
                "  id       INT AUTO_INCREMENT PRIMARY KEY," +
                "  name     VARCHAR(100) NOT NULL," +
                "  email    VARCHAR(100) NOT NULL UNIQUE," +
                "  password VARCHAR(100) NOT NULL," +
                "  role     VARCHAR(10)  NOT NULL DEFAULT 'USER'" +
                ")"
            );

            // ── EVENTS TABLE ─────────────────────────────────────────────
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS events (" +
                "  id           INT AUTO_INCREMENT PRIMARY KEY," +
                "  name         VARCHAR(200) NOT NULL," +
                "  description  VARCHAR(500)," +
                "  venue        VARCHAR(200) NOT NULL," +
                "  event_date   TIMESTAMP    NOT NULL," +
                "  ticket_price DECIMAL(10,2) NOT NULL," +
                "  total_seats  INT NOT NULL," +
                "  booked_seats INT DEFAULT 0," +
                "  category     VARCHAR(50)" +
                ")"
            );

            // ── BOOKINGS TABLE ────────────────────────────────────────────
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS bookings (" +
                "  id               INT AUTO_INCREMENT PRIMARY KEY," +
                "  user_id          INT NOT NULL," +
                "  event_id         INT NOT NULL," +
                "  number_of_tickets INT NOT NULL," +
                "  total_amount     DECIMAL(10,2) NOT NULL," +
                "  booking_date     TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  status           VARCHAR(20) DEFAULT 'CONFIRMED'," +
                "  FOREIGN KEY (user_id)  REFERENCES users(id)," +
                "  FOREIGN KEY (event_id) REFERENCES events(id)" +
                ")"
            );

            // ── SEED DEFAULT ADMIN (only if table is empty) ───────────────
            var rs = stmt.executeQuery("SELECT COUNT(*) FROM users");
            rs.next();
            if (rs.getInt(1) == 0) {
                stmt.execute(
                    "INSERT INTO users (name, email, password, role) VALUES " +
                    "('Admin', 'admin@events.com', 'admin123', 'ADMIN')"
                );

                // ── SEED SAMPLE EVENTS ────────────────────────────────────
                stmt.execute(
                    "INSERT INTO events (name, description, venue, event_date, ticket_price, total_seats, category) VALUES " +
                    "('Tech Summit 2026', 'Annual technology conference with top speakers.', 'Convention Centre, Mumbai', '2026-05-15 09:00:00', 999.00, 200, 'CONFERENCE')," +
                    "('Coldplay Live Concert', 'Music of the Spheres World Tour - India.', 'DY Patil Stadium, Navi Mumbai', '2026-06-20 19:00:00', 4999.00, 5000, 'MUSIC')," +
                    "('IPL Final 2026', 'Indian Premier League Grand Final.', 'Wankhede Stadium, Mumbai', '2026-05-28 19:30:00', 2500.00, 33000, 'SPORTS')," +
                    "('Java Masterclass Workshop', 'Full-day hands-on Java 21 workshop for developers.', 'Nehru Science Centre, Pune', '2026-04-25 10:00:00', 499.00, 80, 'WORKSHOP')," +
                    "('Stand-Up Comedy Night', 'An evening of laughs with top comedians.', 'Canvas Laugh Club, Delhi', '2026-04-18 20:00:00', 799.00, 150, 'ENTERTAINMENT')"
                );

                System.out.println("  [DB] Database initialized with default admin and sample events.");
            }

        } catch (SQLException e) {
            System.err.println("  [DB ERROR] Failed to initialize database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Closes the database connection gracefully.
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("  [DB ERROR] Failed to close connection: " + e.getMessage());
        }
    }
}
