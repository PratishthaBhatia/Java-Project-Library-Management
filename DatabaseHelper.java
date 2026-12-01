package com.library.repair;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Handles SQLite database connection, table creation, and SQL queries
public class DatabaseHelper {

    private static final String DB_FOLDER = "database";
    private static final String DB_URL = "jdbc:sqlite:database/library_repair.db";

    static {
        try {
            Class.forName("org.sqlite.JDBC");
            File folder = new File(DB_FOLDER);
            if (!folder.exists()) {
                folder.mkdirs();
            }
        } catch (ClassNotFoundException e) {
            System.out.println("SQLite driver not found! Check lib/sqlite-jdbc.jar");
        }
    }

    public Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);
        // Enable foreign keys in SQLite
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    // Create tables if they do not exist yet
    public void createTables() {
        String booksTable =
                "CREATE TABLE IF NOT EXISTS damaged_books (" +
                "accession_id VARCHAR(50) PRIMARY KEY, " +
                "title VARCHAR(255) NOT NULL, " +
                "author VARCHAR(255) NOT NULL, " +
                "damage_category VARCHAR(50) NOT NULL, " +
                "damage_description TEXT, " +
                "reported_date VARCHAR(20) NOT NULL" +
                ");";

        String requestsTable =
                "CREATE TABLE IF NOT EXISTS repair_requests (" +
                "request_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "accession_id VARCHAR(50) NOT NULL, " +
                "damage_severity VARCHAR(20) NOT NULL, " +
                "priority_level VARCHAR(20) NOT NULL, " +
                "estimated_cost REAL NOT NULL, " +
                "status VARCHAR(30) NOT NULL, " +
                "request_date VARCHAR(20) NOT NULL, " +
                "completion_date VARCHAR(20), " +
                "FOREIGN KEY (accession_id) REFERENCES damaged_books(accession_id) ON DELETE CASCADE" +
                ");";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(booksTable);
            stmt.execute(requestsTable);
        } catch (SQLException e) {
            System.out.println("Database setup error: " + e.getMessage());
        }
    }

    public boolean bookExists(String accessionId) {
        String sql = "SELECT 1 FROM damaged_books WHERE accession_id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accessionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("Error checking book: " + e.getMessage());
            return false;
        }
    }

    public boolean saveBook(DamagedBook book) {
        String sql = "INSERT INTO damaged_books " +
                     "(accession_id, title, author, damage_category, damage_description, reported_date) " +
                     "VALUES (?, ?, ?, ?, ?, ?);";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, book.getAccessionId());
            ps.setString(2, book.getTitle());
            ps.setString(3, book.getAuthor());
            ps.setString(4, book.getDamageCategory());
            ps.setString(5, book.getDamageDescription());
            ps.setString(6, book.getReportedDate().toString());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error saving book: " + e.getMessage());
            return false;
        }
    }

    public DamagedBook findBookById(String accessionId) {
        String sql = "SELECT * FROM damaged_books WHERE accession_id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accessionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToBook(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding book: " + e.getMessage());
        }
        return null;
    }

    public List<DamagedBook> getAllBooks() {
        List<DamagedBook> list = new ArrayList<>();
        String sql = "SELECT * FROM damaged_books ORDER BY reported_date DESC;";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToBook(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error loading books: " + e.getMessage());
        }
        return list;
    }

    public int saveRequest(RepairRequest req) {
        String sql = "INSERT INTO repair_requests " +
                     "(accession_id, damage_severity, priority_level, estimated_cost, status, request_date, completion_date) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?);";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, req.getAccessionId());
            ps.setString(2, req.getSeverity());
            ps.setString(3, req.getPriority());
            ps.setDouble(4, req.getEstimatedCost());
            ps.setString(5, req.getStatus());
            ps.setString(6, req.getRequestDate().toString());
            ps.setString(7, req.getCompletionDate() != null ? req.getCompletionDate().toString() : null);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int newId = keys.getInt(1);
                        req.setRequestId(newId);
                        return newId;
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error saving repair request: " + e.getMessage());
        }
        return -1;
    }

    public boolean updateRequestStatus(int requestId, String newStatus, LocalDate completionDate) {
        String sql = "UPDATE repair_requests SET status = ?, completion_date = ? WHERE request_id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setString(2, completionDate != null ? completionDate.toString() : null);
            ps.setInt(3, requestId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error updating status: " + e.getMessage());
            return false;
        }
    }

    public RepairRequest findRequestById(int requestId) {
        String sql = "SELECT * FROM repair_requests WHERE request_id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToRequest(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error finding request: " + e.getMessage());
        }
        return null;
    }

    public List<RepairRequest> getRequestsByStatus(String status) {
        List<RepairRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM repair_requests WHERE status = ?;";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToRequest(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error loading requests by status: " + e.getMessage());
        }
        return list;
    }

    public List<RepairRequest> getAllRequests() {
        List<RepairRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM repair_requests ORDER BY request_id DESC;";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToRequest(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error loading all requests: " + e.getMessage());
        }
        return list;
    }

    private DamagedBook mapRowToBook(ResultSet rs) throws SQLException {
        return new DamagedBook(
                rs.getString("accession_id"),
                rs.getString("title"),
                rs.getString("author"),
                rs.getString("damage_category"),
                rs.getString("damage_description"),
                LocalDate.parse(rs.getString("reported_date"))
        );
    }

    private RepairRequest mapRowToRequest(ResultSet rs) throws SQLException {
        String compDateText = rs.getString("completion_date");
        LocalDate compDate = (compDateText != null && !compDateText.trim().isEmpty())
                ? LocalDate.parse(compDateText)
                : null;

        return new RepairRequest(
                rs.getInt("request_id"),
                rs.getString("accession_id"),
                rs.getString("damage_severity"),
                rs.getString("priority_level"),
                rs.getDouble("estimated_cost"),
                rs.getString("status"),
                LocalDate.parse(rs.getString("request_date")),
                compDate
        );
    }
}
