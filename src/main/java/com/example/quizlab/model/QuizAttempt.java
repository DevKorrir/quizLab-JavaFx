package com.example.quizlab.model;

import java.time.LocalDateTime;

public class QuizAttempt {
    private int id;
    private int quizId;
    private String studentName;
    private int score;
    private int totalPoints;
    private LocalDateTime attemptDate;
    private int timeSpent; // in seconds

    public QuizAttempt() {
    }

    public QuizAttempt(int id, int quizId, String studentName, int score,
                      int totalPoints, LocalDateTime attemptDate, int timeSpent) {
        this.id = id;
        this.quizId = quizId;
        this.studentName = studentName;
        this.score = score;
        this.totalPoints = totalPoints;
        this.attemptDate = attemptDate;
        this.timeSpent = timeSpent;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getQuizId() { return quizId; }
    public void setQuizId(int quizId) { this.quizId = quizId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public int getTotalPoints() { return totalPoints; }
    public void setTotalPoints(int totalPoints) { this.totalPoints = totalPoints; }

    public LocalDateTime getAttemptDate() { return attemptDate; }
    public void setAttemptDate(LocalDateTime attemptDate) { this.attemptDate = attemptDate; }

    public int getTimeSpent() { return timeSpent; }
    public void setTimeSpent(int timeSpent) { this.timeSpent = timeSpent; }

    public double getPercentage() {
        return totalPoints > 0 ? (score * 100.0) / totalPoints : 0;
    }
}
