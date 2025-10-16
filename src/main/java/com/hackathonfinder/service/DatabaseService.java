package com.hackathonfinder.service;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.hackathonfinder.model.Hackathon;
import com.hackathonfinder.model.HackathonResult;
import com.hackathonfinder.model.User;
import com.hackathonfinder.model.UserHackathon;

public class DatabaseService {
    private static final String DB_URL = "jdbc:sqlite:hackathon_finder.db";
    private Connection connection;
    
    public DatabaseService() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            initializeDatabase();
        } catch (SQLException e) {
            System.err.println("Failed to initialize database connection: " + e.getMessage());
            throw new RuntimeException("Database initialization failed", e);
        }
    }
    
    public void initializeDatabase() throws SQLException {
        createTables();
        insertSampleData();
    }
    
    private void createTables() throws SQLException {
        // Create users table
        String createUsersTable = """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                google_id TEXT UNIQUE,
                name TEXT NOT NULL,
                email TEXT UNIQUE NOT NULL,
                profile_picture_url TEXT,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                last_login TIMESTAMP
            )
        """;
        
        // Create hackathons table
        String createHackathonsTable = """
            CREATE TABLE IF NOT EXISTS hackathons (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                description TEXT,
                start_date DATE NOT NULL,
                end_date DATE NOT NULL,
                location TEXT,
                is_online BOOLEAN DEFAULT FALSE,
                is_student_only BOOLEAN DEFAULT FALSE,
                registration_url TEXT,
                prize_pool TEXT,
                max_participants INTEGER,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """;
        
        // Create user_hackathons table (for saved/registered/attended)
        String createUserHackathonsTable = """
            CREATE TABLE IF NOT EXISTS user_hackathons (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                hackathon_id INTEGER NOT NULL,
                status TEXT NOT NULL CHECK (status IN ('SAVED', 'REGISTERED', 'ATTENDED')),
                reminder_enabled BOOLEAN DEFAULT FALSE,
                reminder_time TIMESTAMP,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (user_id) REFERENCES users(id),
                FOREIGN KEY (hackathon_id) REFERENCES hackathons(id),
                UNIQUE(user_id, hackathon_id, status)
            )
        """;
        
        // Create hackathon_results table
        String createResultsTable = """
            CREATE TABLE IF NOT EXISTS hackathon_results (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                hackathon_id INTEGER NOT NULL,
                result TEXT NOT NULL CHECK (result IN ('WIN', 'LOSE', 'PARTICIPATED', 'DISQUALIFIED')),
                position INTEGER,
                team_name TEXT,
                project_name TEXT,
                project_description TEXT,
                prize_won TEXT,
                points_earned INTEGER DEFAULT 0,
                result_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (user_id) REFERENCES users(id),
                FOREIGN KEY (hackathon_id) REFERENCES hackathons(id)
            )
        """;
        
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createUsersTable);
            stmt.execute(createHackathonsTable);
            stmt.execute(createUserHackathonsTable);
            stmt.execute(createResultsTable);
        }
    }
    
    private void insertSampleData() throws SQLException {
        // Check if sample data already exists
        String checkSql = "SELECT COUNT(*) FROM hackathons";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(checkSql)) {
            if (rs.next() && rs.getInt(1) > 0) {
                return; // Sample data already exists
            }
        }
        
        // Insert sample hackathons
        String insertHackathon = """
            INSERT INTO hackathons (name, description, start_date, end_date, location, is_online, is_student_only, registration_url, prize_pool, max_participants)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        
        try (PreparedStatement stmt = connection.prepareStatement(insertHackathon)) {
            // Sample hackathon 1
            stmt.setString(1, "TechCrunch Disrupt Hackathon");
            stmt.setString(2, "Build the next big thing in 48 hours! Join developers, designers, and entrepreneurs.");
            stmt.setDate(3, Date.valueOf("2024-03-15"));
            stmt.setDate(4, Date.valueOf("2024-03-17"));
            stmt.setString(5, "San Francisco, CA");
            stmt.setBoolean(6, false);
            stmt.setBoolean(7, false);
            stmt.setString(8, "https://techcrunch.com/hackathon");
            stmt.setString(9, "$50,000");
            stmt.setInt(10, 500);
            stmt.executeUpdate();
            
            // Sample hackathon 2
            stmt.setString(1, "Global AI Challenge");
            stmt.setString(2, "Create AI solutions for real-world problems. Open to students and professionals.");
            stmt.setDate(3, Date.valueOf("2024-04-01"));
            stmt.setDate(4, Date.valueOf("2024-04-03"));
            stmt.setString(5, "Virtual");
            stmt.setBoolean(6, true);
            stmt.setBoolean(7, false);
            stmt.setString(8, "https://ai-challenge.com");
            stmt.setString(9, "$25,000");
            stmt.setInt(10, 1000);
            stmt.executeUpdate();
            
            // Sample hackathon 3
            stmt.setString(1, "Student Innovation Hackathon");
            stmt.setString(2, "Exclusively for students! Build innovative solutions for campus life.");
            stmt.setDate(3, Date.valueOf("2024-02-20"));
            stmt.setDate(4, Date.valueOf("2024-02-22"));
            stmt.setString(5, "MIT Campus, Boston");
            stmt.setBoolean(6, false);
            stmt.setBoolean(7, true);
            stmt.setString(8, "https://mit.edu/hackathon");
            stmt.setString(9, "$10,000");
            stmt.setInt(10, 200);
            stmt.executeUpdate();
            
            // Sample hackathon 4
            stmt.setString(1, "FinTech Revolution");
            stmt.setString(2, "Revolutionize financial technology with blockchain and AI.");
            stmt.setDate(3, Date.valueOf("2024-05-10"));
            stmt.setDate(4, Date.valueOf("2024-05-12"));
            stmt.setString(5, "New York, NY");
            stmt.setBoolean(6, false);
            stmt.setBoolean(7, false);
            stmt.setString(8, "https://fintech-revolution.com");
            stmt.setString(9, "$75,000");
            stmt.setInt(10, 300);
            stmt.executeUpdate();
            
            // Sample hackathon 5
            stmt.setString(1, "Green Tech Challenge");
            stmt.setString(2, "Build sustainable technology solutions for environmental challenges.");
            stmt.setDate(3, Date.valueOf("2024-06-15"));
            stmt.setDate(4, Date.valueOf("2024-06-17"));
            stmt.setString(5, "Virtual");
            stmt.setBoolean(6, true);
            stmt.setBoolean(7, false);
            stmt.setString(8, "https://greentech-challenge.org");
            stmt.setString(9, "$30,000");
            stmt.setInt(10, 800);
            stmt.executeUpdate();
        }
    }
    
    public List<Hackathon> searchHackathons(String searchTerm, boolean onlineOnly, boolean studentOnly) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM hackathons WHERE 1=1");
        List<Object> params = new ArrayList<>();
        
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            sql.append(" AND (name LIKE ? OR description LIKE ? OR location LIKE ?)");
            String searchPattern = "%" + searchTerm.trim() + "%";
            params.add(searchPattern);
            params.add(searchPattern);
            params.add(searchPattern);
        }
        
        if (onlineOnly) {
            sql.append(" AND is_online = ?");
            params.add(true);
        }
        
        if (studentOnly) {
            sql.append(" AND is_student_only = ?");
            params.add(true);
        }
        
        sql.append(" ORDER BY start_date ASC");
        
        List<Hackathon> hackathons = new ArrayList<>();
        
        try (PreparedStatement stmt = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    hackathons.add(mapResultSetToHackathon(rs));
                }
            }
        }
        
        return hackathons;
    }
    
    private Hackathon mapResultSetToHackathon(ResultSet rs) throws SQLException {
        Hackathon hackathon = new Hackathon();
        hackathon.setId(rs.getLong("id"));
        hackathon.setTitle(rs.getString("name"));
        hackathon.setDescription(rs.getString("description"));
        hackathon.setStartDate(rs.getTimestamp("start_date").toLocalDateTime());
        hackathon.setEndDate(rs.getTimestamp("end_date").toLocalDateTime());
        hackathon.setLocation(rs.getString("location"));
        hackathon.setIsOnline(rs.getBoolean("is_online"));
        hackathon.setIsStudentOnly(rs.getBoolean("is_student_only"));
        hackathon.setRegistrationUrl(rs.getString("registration_url"));
        String prizePoolStr = rs.getString("prize_pool");
        if (prizePoolStr != null && !prizePoolStr.isEmpty()) {
            hackathon.setPrizeAmount(new java.math.BigDecimal(prizePoolStr));
        }
        hackathon.setMaxParticipants(rs.getInt("max_participants"));
        hackathon.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        hackathon.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return hackathon;
    }
    
    public User findUserByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, email);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setId(rs.getLong("id"));
                    user.setGoogleId(rs.getString("google_id"));
                    user.setName(rs.getString("name"));
                    user.setEmail(rs.getString("email"));
                    user.setProfilePictureUrl(rs.getString("profile_picture_url"));
                    user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    if (rs.getTimestamp("last_login") != null) {
                        user.setLastLogin(rs.getTimestamp("last_login").toLocalDateTime());
                    }
                    return user;
                }
            }
        }
        
        return null;
    }
    
    public User saveUser(User user) throws SQLException {
        String sql = "INSERT OR REPLACE INTO users (google_id, name, email, profile_picture_url, last_login) VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, user.getGoogleId());
            stmt.setString(2, user.getName());
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getProfilePictureUrl());
            stmt.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    user.setId(rs.getLong(1));
                }
            }
        }
        
        return user;
    }
    
    public void saveUserHackathon(Long userId, Long hackathonId, String status) throws SQLException {
        String sql = "INSERT OR REPLACE INTO user_hackathons (user_id, hackathon_id, status, created_at, updated_at) VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            stmt.setLong(2, hackathonId);
            stmt.setString(3, status);
            stmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            
            stmt.executeUpdate();
        }
    }
    
    public List<UserHackathon> getUserHackathons(Long userId, String status) throws SQLException {
        String sql = "SELECT * FROM user_hackathons WHERE user_id = ? AND status = ? ORDER BY created_at DESC";
        List<UserHackathon> userHackathons = new ArrayList<>();
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            stmt.setString(2, status);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    UserHackathon userHackathon = new UserHackathon();
                    userHackathon.setId(rs.getLong("id"));
                    // Note: User and Hackathon objects would need to be loaded separately
                    // For now, we'll set the status only
                    String statusStr = rs.getString("status");
                    userHackathon.setStatus(UserHackathon.Status.valueOf(statusStr.toUpperCase()));
                    userHackathons.add(userHackathon);
                }
            }
        }
        
        return userHackathons;
    }
    
    public Hackathon getHackathonById(Long hackathonId) throws SQLException {
        String sql = "SELECT * FROM hackathons WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, hackathonId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToHackathon(rs);
                }
            }
        }
        
        return null;
    }
    
    public void updateUserHackathonStatus(Long userHackathonId, String status) throws SQLException {
        String sql = "UPDATE user_hackathons SET status = ?, updated_at = ? WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(3, userHackathonId);
            
            stmt.executeUpdate();
        }
    }
    
    public List<HackathonResult> getUserResults(Long userId) throws SQLException {
        String sql = "SELECT * FROM hackathon_results WHERE user_id = ? ORDER BY created_at DESC";
        List<HackathonResult> results = new ArrayList<>();
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    HackathonResult result = new HackathonResult();
                    result.setId(rs.getLong("id"));
                    
                    // Load user and hackathon objects (simplified for now)
                    User user = new User();
                    user.setId(rs.getLong("user_id"));
                    result.setUser(user);
                    
                    Hackathon hackathon = new Hackathon();
                    hackathon.setId(rs.getLong("hackathon_id"));
                    result.setHackathon(hackathon);
                    
                    result.setResult(HackathonResult.Result.valueOf(rs.getString("result")));
                    result.setPosition(rs.getInt("position"));
                    result.setTeamName(rs.getString("team_name"));
                    result.setProjectName(rs.getString("project_name"));
                    result.setProjectDescription(rs.getString("project_description"));
                    result.setPrizeWon(rs.getString("prize_won"));
                    result.setPointsEarned(rs.getInt("points_earned"));
                    result.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    results.add(result);
                }
            }
        }
        
        return results;
    }
    
    public void saveHackathonResult(HackathonResult result) throws SQLException {
        String sql = "INSERT INTO hackathon_results (user_id, hackathon_id, result, position, team_name, project_name, project_description, prize_won, points_earned, result_date, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, result.getUser().getId());
            stmt.setLong(2, result.getHackathon().getId());
            stmt.setString(3, result.getResult().name());
            stmt.setObject(4, result.getPosition());
            stmt.setString(5, result.getTeamName());
            stmt.setString(6, result.getProjectName());
            stmt.setString(7, result.getProjectDescription());
            stmt.setString(8, result.getPrizeWon());
            stmt.setObject(9, result.getPointsEarned());
            stmt.setTimestamp(10, Timestamp.valueOf(result.getResultDate()));
            stmt.setTimestamp(11, Timestamp.valueOf(result.getCreatedAt()));
            
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    result.setId(rs.getLong(1));
                }
            }
        }
    }
    
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }
}