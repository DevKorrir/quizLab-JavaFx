package com.example.quizlab.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

public class DatabaseManager {
    private static DatabaseManager instance;
    private Connection connection;
    private final Properties properties;

    private DatabaseManager() {
        properties = new Properties();
        loadProperties();
        try {
            // First create the database if it doesn't exist
            String url = properties.getProperty("db.url");
            String username = properties.getProperty("db.username");
            String password = properties.getProperty("db.password");

            // Extract base URL without database name for initial connection
            String baseUrl = url.substring(0, url.lastIndexOf('/') + 1);
            String dbName = url.substring(url.lastIndexOf('/') + 1);

            try (Connection initConn = DriverManager.getConnection(baseUrl, username, password);
                 Statement stmt = initConn.createStatement()) {
                stmt.execute("CREATE DATABASE IF NOT EXISTS " + dbName);
            }

            // Now connect to the actual database
            connection = DriverManager.getConnection(url, username, password);
            initializeDatabase();
        } catch (SQLException e) {
            System.err.println("Failed to connect to MariaDB: " + e.getMessage());
            System.err.println("Make sure MariaDB is running and db.properties is configured correctly.");
            e.printStackTrace();
        }
    }

    private void loadProperties() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                throw new RuntimeException("Unable to find db.properties in resources folder.");
            }
            properties.load(input);
            Class.forName(properties.getProperty("db.driver"));
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to load database properties", e);
        }
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    private void initializeDatabase() {
        try (Statement stmt = connection.createStatement()) {
            // Create quizzes table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS quizzes (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    title VARCHAR(255) NOT NULL,
                    description TEXT,
                    time_limit INT,
                    active TINYINT(1) DEFAULT 1,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);

            // Create questions table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS questions (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    quiz_id INT NOT NULL,
                    question_text TEXT NOT NULL,
                    option_a VARCHAR(500) NOT NULL,
                    option_b VARCHAR(500) NOT NULL,
                    option_c VARCHAR(500) NOT NULL,
                    option_d VARCHAR(500) NOT NULL,
                    correct_answer VARCHAR(1) NOT NULL,
                    points INT DEFAULT 1,
                    FOREIGN KEY (quiz_id) REFERENCES quizzes(id) ON DELETE CASCADE
                )
            """);

            // Create quiz_attempts table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS quiz_attempts (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    quiz_id INT NOT NULL,
                    student_name VARCHAR(255) NOT NULL,
                    score INT NOT NULL,
                    total_points INT NOT NULL,
                    attempt_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    time_spent INT,
                    FOREIGN KEY (quiz_id) REFERENCES quizzes(id) ON DELETE CASCADE
                )
            """);

            System.out.println("Database initialized successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void testConnection() throws SQLException {
        try (Connection conn = DriverManager.getConnection(
                properties.getProperty("db.url"),
                properties.getProperty("db.username"),
                properties.getProperty("db.password"))) {
            System.out.println("Database connection successful!");
        }
    }

    // Utility method to execute updates and return affected rows
    public int executeUpdate(String sql, Object... params) throws SQLException {
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            return pstmt.executeUpdate();
        }
    }

    // Utility method to execute queries
    public ResultSet executeQuery(String sql, Object... params) throws SQLException {
        PreparedStatement pstmt = connection.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            pstmt.setObject(i + 1, params[i]);
        }
        return pstmt.executeQuery();
    }
}
