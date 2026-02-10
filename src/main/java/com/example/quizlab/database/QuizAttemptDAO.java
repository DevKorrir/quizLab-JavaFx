package com.example.quizlab.database;

import com.example.quizlab.model.QuizAttempt;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;
import java.time.LocalDateTime;

public class QuizAttemptDAO {
    private final DatabaseManager dbManager;

    public QuizAttemptDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    // CREATE
    public int createAttempt(QuizAttempt attempt) throws SQLException {
        String sql = "INSERT INTO quiz_attempts (quiz_id, student_name, score, total_points, time_spent) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, attempt.getQuizId());
            pstmt.setString(2, attempt.getStudentName());
            pstmt.setInt(3, attempt.getScore());
            pstmt.setInt(4, attempt.getTotalPoints());
            pstmt.setInt(5, attempt.getTimeSpent());

            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    // READ ALL
    public ObservableList<QuizAttempt> getAllAttempts() throws SQLException {
        ObservableList<QuizAttempt> attempts = FXCollections.observableArrayList();
        String sql = "SELECT * FROM quiz_attempts ORDER BY attempt_date DESC";

        try (Statement stmt = dbManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                attempts.add(extractAttemptFromResultSet(rs));
            }
        }
        return attempts;
    }

    // READ BY QUIZ ID
    public ObservableList<QuizAttempt> getAttemptsByQuizId(int quizId) throws SQLException {
        ObservableList<QuizAttempt> attempts = FXCollections.observableArrayList();
        String sql = "SELECT * FROM quiz_attempts WHERE quiz_id = ? ORDER BY attempt_date DESC";

        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, quizId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    attempts.add(extractAttemptFromResultSet(rs));
                }
            }
        }
        return attempts;
    }

    // READ RECENT ATTEMPTS (for dashboard)
    public ObservableList<QuizAttempt> getRecentAttempts(int limit) throws SQLException {
        ObservableList<QuizAttempt> attempts = FXCollections.observableArrayList();
        String sql = "SELECT * FROM quiz_attempts ORDER BY attempt_date DESC LIMIT ?";

        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, limit);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    attempts.add(extractAttemptFromResultSet(rs));
                }
            }
        }
        return attempts;
    }

    // DELETE
    public boolean deleteAttempt(int id) throws SQLException {
        String sql = "DELETE FROM quiz_attempts WHERE id = ?";

        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    // Get statistics
    public int getTotalAttempts() throws SQLException {
        String sql = "SELECT COUNT(*) as total FROM quiz_attempts";

        try (Statement stmt = dbManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("total");
            }
        }
        return 0;
    }

    public double getAverageScore() throws SQLException {
        String sql = "SELECT AVG(CAST(score AS DOUBLE) / total_points * 100) as avg_score FROM quiz_attempts WHERE total_points > 0";

        try (Statement stmt = dbManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getDouble("avg_score");
            }
        }
        return 0.0;
    }

    private QuizAttempt extractAttemptFromResultSet(ResultSet rs) throws SQLException {
        QuizAttempt attempt = new QuizAttempt();
        attempt.setId(rs.getInt("id"));
        attempt.setQuizId(rs.getInt("quiz_id"));
        attempt.setStudentName(rs.getString("student_name"));
        attempt.setScore(rs.getInt("score"));
        attempt.setTotalPoints(rs.getInt("total_points"));
        attempt.setTimeSpent(rs.getInt("time_spent"));

        Timestamp timestamp = rs.getTimestamp("attempt_date");
        if (timestamp != null) {
            attempt.setAttemptDate(timestamp.toLocalDateTime());
        }

        return attempt;
    }
}
