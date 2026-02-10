package com.example.quizlab.database;

import com.example.quizlab.model.Quiz;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;
import java.time.LocalDateTime;

public class QuizDAO {
    private final DatabaseManager dbManager;

    public QuizDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    // CREATE
    public int createQuiz(Quiz quiz) throws SQLException {
        String sql = "INSERT INTO quizzes (title, description, time_limit, active) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, quiz.getTitle());
            pstmt.setString(2, quiz.getDescription());
            pstmt.setInt(3, quiz.getTimeLimit());
            pstmt.setInt(4, quiz.isActive() ? 1 : 0);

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
    public ObservableList<Quiz> getAllQuizzes() throws SQLException {
        ObservableList<Quiz> quizzes = FXCollections.observableArrayList();
        String sql = "SELECT * FROM quizzes ORDER BY created_at DESC";

        try (Statement stmt = dbManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Quiz quiz = new Quiz();
                quiz.setId(rs.getInt("id"));
                quiz.setTitle(rs.getString("title"));
                quiz.setDescription(rs.getString("description"));
                quiz.setTimeLimit(rs.getInt("time_limit"));
                quiz.setActive(rs.getInt("active") == 1);

                Timestamp timestamp = rs.getTimestamp("created_at");
                if (timestamp != null) {
                    quiz.setCreatedAt(timestamp.toLocalDateTime());
                }

                quizzes.add(quiz);
            }
        }
        return quizzes;
    }

    // READ BY ID
    public Quiz getQuizById(int id) throws SQLException {
        String sql = "SELECT * FROM quizzes WHERE id = ?";

        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Quiz quiz = new Quiz();
                    quiz.setId(rs.getInt("id"));
                    quiz.setTitle(rs.getString("title"));
                    quiz.setDescription(rs.getString("description"));
                    quiz.setTimeLimit(rs.getInt("time_limit"));
                    quiz.setActive(rs.getInt("active") == 1);

                    Timestamp timestamp = rs.getTimestamp("created_at");
                    if (timestamp != null) {
                        quiz.setCreatedAt(timestamp.toLocalDateTime());
                    }

                    return quiz;
                }
            }
        }
        return null;
    }

    // UPDATE
    public boolean updateQuiz(Quiz quiz) throws SQLException {
        String sql = "UPDATE quizzes SET title = ?, description = ?, time_limit = ?, active = ? WHERE id = ?";

        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, quiz.getTitle());
            pstmt.setString(2, quiz.getDescription());
            pstmt.setInt(3, quiz.getTimeLimit());
            pstmt.setInt(4, quiz.isActive() ? 1 : 0);
            pstmt.setInt(5, quiz.getId());

            return pstmt.executeUpdate() > 0;
        }
    }

    // DELETE
    public boolean deleteQuiz(int id) throws SQLException {
        String sql = "DELETE FROM quizzes WHERE id = ?";

        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    // Get active quizzes only
    public ObservableList<Quiz> getActiveQuizzes() throws SQLException {
        ObservableList<Quiz> quizzes = FXCollections.observableArrayList();
        String sql = "SELECT * FROM quizzes WHERE active = 1 ORDER BY created_at DESC";

        try (Statement stmt = dbManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Quiz quiz = new Quiz();
                quiz.setId(rs.getInt("id"));
                quiz.setTitle(rs.getString("title"));
                quiz.setDescription(rs.getString("description"));
                quiz.setTimeLimit(rs.getInt("time_limit"));
                quiz.setActive(true);

                Timestamp timestamp = rs.getTimestamp("created_at");
                if (timestamp != null) {
                    quiz.setCreatedAt(timestamp.toLocalDateTime());
                }

                quizzes.add(quiz);
            }
        }
        return quizzes;
    }
}
