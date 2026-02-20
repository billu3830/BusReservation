package application.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import application.model.Booking;
import application.model.Bus;
import application.model.User;

public class DatabaseHandler {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/bus_reservation";
    private static final String USER = "root";
    private static final String PASS = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, USER, PASS);
    }

    public static void initDatabase() {
        System.out.println("DEBUG: initializing database...");
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/", USER, PASS);
                Statement stmt = conn.createStatement()) {
            System.out.println("DEBUG: Connected to MySQL server.");
            stmt.execute("CREATE DATABASE IF NOT EXISTS bus_reservation");
            System.out.println("DEBUG: Database 'bus_reservation' created (if not exists).");
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("CRITICAL ERROR: Could not connect to MySQL server.");
            System.err.println("Make sure MySQL is running on localhost:3306 and the 'root' user has no password.");
            System.err.println("Error details: " + e.getMessage());
            return; // Stop initialization if we can't even connect to the server
        }

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            System.out.println("DEBUG: Connected to database 'bus_reservation'.");
            // Create Users Table
            // stmt.execute("DROP TABLE IF EXISTS users"); // Removed for persistence
            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "email VARCHAR(50) PRIMARY KEY, " +
                    "fullName VARCHAR(100), " +
                    "username VARCHAR(50), " +
                    "password VARCHAR(50), " +
                    "role VARCHAR(20))");
            System.out.println("DEBUG: Table 'users' checked/created/updated.");

            // Create Buses Table
            stmt.execute("CREATE TABLE IF NOT EXISTS buses (" +
                    "busNo VARCHAR(20) PRIMARY KEY, " +
                    "busName VARCHAR(50), " +
                    "dispatcher VARCHAR(50), " +
                    "source VARCHAR(50), " +
                    "destination VARCHAR(50), " +
                    "journeyDate DATE, " +
                    "journeyTime VARCHAR(20), " +
                    "price DOUBLE, " +
                    "totalSeats INT)");
            System.out.println("DEBUG: Table 'buses' checked/created.");

            // Attempt to add 'source' column if it doesn't exist (Migration)
            try {
                stmt.execute("ALTER TABLE buses ADD COLUMN source VARCHAR(50) AFTER dispatcher");
                System.out.println("DEBUG: Added 'source' column to buses table.");
            } catch (SQLException e) {
                // Column likely already exists
                System.out.println("DEBUG: 'source' column likely already exists or error: " + e.getMessage());
            }

            // Ensure username column exists (migrating old schema) and add foreign key
            try {
                // First, try to add the column if it doesn't exist or if its type needs to be
                // adjusted
                // Note: If 'username' already exists as VARCHAR(50), this ALTER ADD COLUMN will
                // fail.
                // A more robust migration would check column existence and type, then ALTER or
                // MODIFY.
                // For simplicity, we'll rely on the 'IF NOT EXISTS' logic for the table
                // creation
                // and just add the foreign key here, assuming the column is already present or
                // will be.
                // If the column was VARCHAR(50) and we need VARCHAR(100), a MODIFY COLUMN would
                // be needed.
                // Given the CREATE TABLE below already defines username VARCHAR(50), this ALTER
                // ADD COLUMN
                // is primarily for adding the foreign key if the column already exists.
                // If the column doesn't exist, the CREATE TABLE will add it.
                // The instruction specifically asked for ALTER TABLE to ensure username column
                // exists,
                // and then to add the foreign key.
                // Let's assume the intent is to ensure the FK is present, and the column type
                // is handled by CREATE TABLE.
                // If the column needs to be VARCHAR(100) specifically, then a MODIFY COLUMN
                // would be required.
                // For now, we'll add the FK and rely on the CREATE TABLE for column definition.
                // If the column was missing, the CREATE TABLE would add it.
                // If the column exists, we just need to add the FK.
                // The provided instruction's ALTER TABLE ADD COLUMN username VARCHAR(100) is
                // problematic
                // if the column already exists as VARCHAR(50) from the CREATE TABLE statement.
                // The most faithful interpretation given the instruction and existing code is
                // to add the FK.
                // However, the instruction explicitly includes `ALTER TABLE bookings ADD COLUMN
                // username VARCHAR(100)`.
                // This implies a potential schema change or ensuring it exists with a specific
                // size.
                // If the column already exists, this will throw an error.
                // A safer approach for migration would be:
                // 1. Check if column exists.
                // 2. If not, add it.
                // 3. Check if FK exists.
                // 4. If not, add it.
                // Given the instruction, I will add the ALTER TABLE ADD COLUMN and the FK,
                // wrapped in a try-catch, acknowledging it might fail if the column already
                // exists.
                stmt.execute("ALTER TABLE bookings ADD COLUMN username VARCHAR(100)");
                System.out.println("DEBUG: Added username column to bookings table.");
            } catch (SQLException e) {
                // Column might already exist, ignore or log
                System.out.println(
                        "DEBUG: 'username' column likely already exists in bookings or error: " + e.getMessage());
            }
            try {
                stmt.execute("ALTER TABLE bookings ADD FOREIGN KEY (username) REFERENCES users(email)");
                System.out.println("DEBUG: Added foreign key constraint for 'username' in bookings table.");
            } catch (SQLException e) {
                // Foreign key might already exist, ignore or log
                System.out.println("DEBUG: Foreign key for 'username' in bookings likely already exists or error: "
                        + e.getMessage());
            }

            // Create Bookings Table
            stmt.execute("CREATE TABLE IF NOT EXISTS bookings (" +
                    "bookingId INT PRIMARY KEY AUTO_INCREMENT, " +
                    "username VARCHAR(50), " +
                    "passengerName VARCHAR(50), " +
                    "phoneNo VARCHAR(20), " +
                    "busNo VARCHAR(20), " +
                    "destination VARCHAR(50), " +
                    "journeyDate DATE, " +
                    "seatNo VARCHAR(10), " +
                    "paymentStatus VARCHAR(20), " +
                    "ticketStatus VARCHAR(20), " +
                    "cancelRequest VARCHAR(10))");
            System.out.println("DEBUG: Table 'bookings' checked/created.");

            // Add transactionId and receiptPath columns if they don't exist
            try {
                stmt.execute("ALTER TABLE bookings ADD COLUMN transactionId VARCHAR(100)");
                System.out.println("DEBUG: Added transactionId column to bookings.");
            } catch (SQLException e) {
                // Column likely exists
            }
            try {
                stmt.execute("ALTER TABLE bookings ADD COLUMN receiptPath VARCHAR(255)");
                System.out.println("DEBUG: Added receiptPath column to bookings.");
            } catch (SQLException e) {
                // Column likely exists
            }
            try {
                stmt.execute("ALTER TABLE bookings ADD COLUMN paymentMethod VARCHAR(50)");
                System.out.println("DEBUG: Added paymentMethod column to bookings.");
            } catch (SQLException e) {
                // Column likely exists
            }

            // Create Passengers Table (Optional/Redundant but keeping for compatibility)
            stmt.execute("CREATE TABLE IF NOT EXISTS passengers (" +
                    "passengerId INT PRIMARY KEY AUTO_INCREMENT, " +
                    "name VARCHAR(50), " +
                    "phoneNo VARCHAR(20), " +
                    "busNo VARCHAR(20), " +
                    "destination VARCHAR(50), " +
                    "seatNo INT)");
            System.out.println("DEBUG: Table 'passengers' checked/created.");

            // Add default admin if not exists
            try {
                if (!isUserExists("admin@bus.com")) {
                    System.out.println("DEBUG: Admin user validation failed/not found. Inserting...");
                    try (PreparedStatement pst = conn
                            .prepareStatement(
                                    "INSERT INTO users (email, fullName, username, password, role) VALUES (?, ?, ?, ?, ?)")) {
                        pst.setString(1, "admin@bus.com");
                        pst.setString(2, "Admin User");
                        pst.setString(3, "admin");
                        pst.setString(4, "admin123");
                        pst.setString(5, "admin");
                        pst.executeUpdate();
                        System.out.println("DEBUG: Admin user inserted.");
                    }
                } else {
                    System.out.println("DEBUG: Admin user already exists.");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            // Add default superadmin if not exists
            try {
                if (!isUserExists("super@bus.com")) {
                    System.out.println("DEBUG: SuperAdmin validation failed/not found. Inserting...");
                    try (PreparedStatement pst = conn
                            .prepareStatement(
                                    "INSERT INTO users (email, fullName, username, password, role) VALUES (?, ?, ?, ?, ?)")) {
                        pst.setString(1, "super@bus.com");
                        pst.setString(2, "Super Admin");
                        pst.setString(3, "superadmin");
                        pst.setString(4, "super123");
                        pst.setString(5, "superadmin");
                        pst.executeUpdate();
                        System.out.println("DEBUG: SuperAdmin user inserted.");
                    }
                } else {
                    System.out.println("DEBUG: SuperAdmin user already exists.");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error initializing database tables: " + e.getMessage());
        }
    }

    public static ObservableList<User> getAllAdmins() {
        ObservableList<User> list = FXCollections.observableArrayList();
        String query = "SELECT * FROM users WHERE role = 'admin'";
        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                list.add(new User(
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("role"),
                        rs.getString("email"),
                        rs.getString("fullName")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void deleteUser(String username) {
        String query = "DELETE FROM users WHERE username = ?";
        try (Connection conn = getConnection(); PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, username);
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Deprecated or generic validation (kept for fallback)
    public static boolean validateUser(String username, String password, String role) {
        // This might break if username is passed but DB expects email.
        // For now, let's assume this is legacy and used for testing mostly.
        String query = "SELECT * FROM users WHERE username = ? AND password = ? AND role = ?";
        try (Connection conn = getConnection(); PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, username);
            pst.setString(2, password);
            pst.setString(3, role);
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean registerUser(User user) {
        String query = "INSERT INTO users (email, fullName, username, password, role) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, user.getEmail());
            pst.setString(2, user.getFullName());
            pst.setString(3, user.getUsername());
            pst.setString(4, user.getPassword());
            pst.setString(5, user.getRole());
            System.out.println("DEBUG: Executing register query for: " + user.getEmail());
            pst.executeUpdate();
            System.out.println("DEBUG: Registration successfully inserted.");
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("DEBUG: SQL Exception in registerUser: " + e.getMessage());
            return false;
        }
    }

    public static ObservableList<Bus> getAllBuses() {
        // Auto-purge expired buses
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM buses WHERE journeyDate < CURRENT_DATE");
        } catch (SQLException e) {
            e.printStackTrace();
        }

        ObservableList<Bus> list = FXCollections.observableArrayList();
        String query = "SELECT * FROM buses";
        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                java.sql.Date jDate = rs.getDate("journeyDate");
                LocalDate localDate = (jDate != null) ? jDate.toLocalDate() : null;

                list.add(new Bus(
                        rs.getString("busName"),
                        rs.getString("busNo"),
                        rs.getString("dispatcher"),
                        rs.getString("source") != null ? rs.getString("source") : "Addis Ababa", // Default if null
                        rs.getString("destination"),
                        localDate,
                        rs.getString("journeyTime"),
                        rs.getDouble("price"),
                        rs.getInt("totalSeats")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static ObservableList<String> getAllSources() {
        ObservableList<String> list = FXCollections.observableArrayList();
        list.add("All"); // Default option
        String query = "SELECT DISTINCT source FROM buses WHERE source IS NOT NULL";
        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                list.add(rs.getString("source"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void addBus(Bus bus) {
        String query = "INSERT INTO buses VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, bus.getBusNo());
            pst.setString(2, bus.getBusName());
            pst.setString(3, bus.getDispatcher());
            pst.setString(4, bus.getSource());
            pst.setString(5, bus.getDestination());
            pst.setDate(6, java.sql.Date.valueOf(bus.getJourneyDate()));
            pst.setString(7, bus.getJourneyTime());
            pst.setDouble(8, bus.getPrice());
            pst.setInt(9, bus.getTotalSeats());
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static ObservableList<Booking> getBookingsForUser(String username) {
        ObservableList<Booking> list = FXCollections.observableArrayList();
        String query = "SELECT * FROM bookings WHERE username = ?";
        try (Connection conn = getConnection(); PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, username);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    try {
                        java.sql.Date jDate = rs.getDate("journeyDate");
                        LocalDate localDate = (jDate != null) ? jDate.toLocalDate() : null;

                        // Use safeGetString for optional columns
                        String tId = safeGetString(rs, "transactionId");
                        String rPath = safeGetString(rs, "receiptPath");
                        String pMethod = safeGetString(rs, "paymentMethod");

                        list.add(new Booking(
                                rs.getInt("bookingId"),
                                rs.getString("passengerName"),
                                rs.getString("phoneNo"),
                                rs.getString("busNo"),
                                rs.getString("destination"),
                                localDate,
                                rs.getString("seatNo"),
                                rs.getString("paymentStatus"),
                                rs.getString("ticketStatus"),
                                rs.getString("cancelRequest"),
                                tId,
                                rPath,
                                pMethod,
                                username)); // Use the passed username

                    } catch (Exception ex) {
                        System.err.println("Error mapping booking row: " + ex.getMessage());
                        ex.printStackTrace();
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean addBooking(Booking booking, String username) {
        String query = "INSERT INTO bookings (username, passengerName, phoneNo, busNo, destination, journeyDate, seatNo, paymentStatus, ticketStatus, cancelRequest) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, username);
            pst.setString(2, booking.getName());
            pst.setString(3, booking.getPhoneNo());
            pst.setString(4, booking.getBusNo());
            pst.setString(5, booking.getDestination());
            pst.setDate(6, java.sql.Date.valueOf(booking.getJourneyDate()));
            pst.setString(7, booking.getSeatNo());
            pst.setString(8, booking.getPaymentStatus());
            pst.setString(9, booking.getTicketStatus());
            pst.setString(10, booking.getCancelRequest());
            int rows = pst.executeUpdate();
            if (rows > 0) {
                System.out.println("DEBUG: Booking added successfully for user: " + username);
                return true;
            } else {
                System.err.println("DEBUG: addBooking executed but no rows affected.");
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("DEBUG: SQL Exception in addBooking: " + e.getMessage());
            return false;
        }
    }

    // Helper to safely get string from ResultSet even if column is missing
    private static String safeGetString(ResultSet rs, String columnName) {
        try {
            return rs.getString(columnName);
        } catch (SQLException e) {
            // Column might not exist or other SQL error
            return "N/A";
        }
    }

    public static boolean isSeatBooked(String busNo, String seatNo, LocalDate journeyDate) {
        String query = "SELECT * FROM bookings WHERE busNo = ? AND seatNo = ? AND journeyDate = ?";
        try (Connection conn = getConnection(); PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, busNo);
            pst.setString(2, seatNo);
            pst.setDate(3, java.sql.Date.valueOf(journeyDate));
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    // Check if cancelled (optional refinement)
                    String status = rs.getString("cancelRequest"); // or ticketStatus?
                    // If ticketStatus is Cancelled, maybe it's free?
                    // For now, let's assume existence = booked unless I verify logic.
                    // User request is simple: "if seat is taken... disappear".
                    return true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void updateBus(Bus bus) {
        String query = "UPDATE buses SET busName=?, dispatcher=?, source=?, destination=?, journeyDate=?, journeyTime=?, price=?, totalSeats=? WHERE busNo=?";
        try (Connection conn = getConnection(); PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, bus.getBusName());
            pst.setString(2, bus.getDispatcher());
            pst.setString(3, bus.getSource());
            pst.setString(4, bus.getDestination());
            pst.setDate(5, java.sql.Date.valueOf(bus.getJourneyDate()));
            pst.setString(6, bus.getJourneyTime());
            pst.setDouble(7, bus.getPrice());
            pst.setInt(8, bus.getTotalSeats());
            pst.setString(9, bus.getBusNo());
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void deleteBus(String busNo) {
        String query = "DELETE FROM buses WHERE busNo=?";
        try (Connection conn = getConnection(); PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, busNo);
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static ObservableList<Booking> getAllBookings() {
        ObservableList<Booking> list = FXCollections.observableArrayList();
        String query = "SELECT * FROM bookings";
        System.out.println("DEBUG: Executing getAllBookings...");
        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {
            int count = 0;
            while (rs.next()) {
                count++;
                try {
                    java.sql.Date jDate = rs.getDate("journeyDate");
                    LocalDate localDate = (jDate != null) ? jDate.toLocalDate() : null;
                    String tId = rs.getString("transactionId");
                    String pMethod = safeGetString(rs, "paymentMethod");
                    String uname = rs.getString("username");

                    Booking b = new Booking(
                            rs.getInt("bookingId"),
                            rs.getString("passengerName"),
                            rs.getString("phoneNo"),
                            rs.getString("busNo"),
                            rs.getString("destination"),
                            localDate,
                            rs.getString("seatNo"),
                            rs.getString("paymentStatus"),
                            rs.getString("ticketStatus"),
                            rs.getString("cancelRequest"),
                            tId,
                            rs.getString("receiptPath"),
                            pMethod,
                            uname);

                    list.add(b);
                    System.out.println("DEBUG: Row " + count + " loaded: ID=" + b.getBookingId());
                } catch (Exception e) {
                    System.err.println("ERROR loading row " + count + ": " + e.getMessage());
                    e.printStackTrace();
                }
            }
            System.out.println("DEBUG: getAllBookings finished. Total rows: " + count);
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("CRITICAL ERROR in getAllBookings query: " + e.getMessage());
        }
        return list;
    }

    public static void updateBookingStatus(int bookingId, String paymentStatus, String ticketStatus) {
        String query = "UPDATE bookings SET paymentStatus = ?, ticketStatus = ? WHERE bookingId = ?";
        try (Connection conn = getConnection(); PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, paymentStatus);
            pst.setString(2, ticketStatus);
            pst.setInt(3, bookingId);
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void updateAllBookingsStatusForUser(String username, String paymentStatus, String ticketStatus) {
        String query = "UPDATE bookings SET paymentStatus = ?, ticketStatus = ? WHERE username = ? AND paymentStatus = 'Pending'";
        try (Connection conn = getConnection(); PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, paymentStatus);
            pst.setString(2, ticketStatus);
            pst.setString(3, username);
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void updateBookingsByTransactionId(String transactionId, String paymentStatus, String ticketStatus) {
        String query = "UPDATE bookings SET paymentStatus = ?, ticketStatus = ? WHERE transactionId = ? AND paymentStatus = 'Pending'";
        try (Connection conn = getConnection(); PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, paymentStatus);
            pst.setString(2, ticketStatus);
            pst.setString(3, transactionId);
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void updateBookingPayment(int bookingId, String transactionId, String receiptPath,
            String paymentMethod) {
        String query = "UPDATE bookings SET transactionId = ?, receiptPath = ?, paymentMethod = ?, paymentStatus = 'Pending' WHERE bookingId = ?";
        try (Connection conn = getConnection(); PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, transactionId);
            pst.setString(2, receiptPath);
            pst.setString(3, paymentMethod);
            pst.setInt(4, bookingId);
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void deleteBooking(int bookingId) {
        String query = "DELETE FROM bookings WHERE bookingId = ?";
        try (Connection conn = getConnection(); PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, bookingId);
            pst.executeUpdate();
            System.out.println("DEBUG: Booking deleted with ID: " + bookingId);
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("ERROR deleting booking: " + e.getMessage());
        }
    }

    public static String validateLogin(String email, String password) {
        String query = "SELECT role FROM users WHERE email = ? AND password = ?";
        try (Connection conn = getConnection(); PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, email);
            pst.setString(2, password);
            System.out.println("DEBUG: Executing login query for: " + email);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    String role = rs.getString("role");
                    System.out.println("DEBUG: Login successful. Role: " + role);
                    return role;
                } else {
                    System.out.println("DEBUG: Login failed. No matching user/password.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("DEBUG: SQL Exception in validateLogin: " + e.getMessage());
        }
        return null; // Login failed
    }

    public static boolean isUserExists(String email) {
        String query = "SELECT * FROM users WHERE email = ?";
        try (Connection conn = getConnection(); PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, email);
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static String getFullName(String email) {
        String query = "SELECT fullName FROM users WHERE email = ?";
        try (Connection conn = getConnection(); PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, email);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("fullName");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "";
    }

    public static ObservableList<String> getBookedBusNos() {
        ObservableList<String> list = FXCollections.observableArrayList();
        list.add("All");
        String query = "SELECT DISTINCT busNo FROM bookings";
        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                list.add(rs.getString("busNo"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static ObservableList<String> getBookedDestinations() {
        ObservableList<String> list = FXCollections.observableArrayList();
        list.add("All");
        String query = "SELECT DISTINCT destination FROM bookings";
        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                list.add(rs.getString("destination"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static ObservableList<String> getBookedSources() {
        ObservableList<String> list = FXCollections.observableArrayList();
        list.add("All");
        // We get sources from buses that have been booked
        String query = "SELECT DISTINCT b.source FROM buses b JOIN bookings bk ON b.busNo = bk.busNo";
        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                String s = rs.getString("source");
                if (s != null)
                    list.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
