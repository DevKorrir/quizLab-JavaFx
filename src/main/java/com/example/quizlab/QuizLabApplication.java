package com.example.quizlab;

import com.example.quizlab.controller.HomeController;
import com.example.quizlab.database.DatabaseManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class QuizLabApplication extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Initialize database
        DatabaseManager.getInstance();

        // Check if we need to load sample data
        try {
            com.example.quizlab.database.QuizDAO quizDAO = new com.example.quizlab.database.QuizDAO();
            if (quizDAO.getAllQuizzes().isEmpty()) {
                System.out.println("No quizzes found. Loading sample data...");
                com.example.quizlab.utility.SampleDataLoader.loadSampleData();
            }
        } catch (java.sql.SQLException e) {
            System.err.println("Database error during initialization: " + e.getMessage());
        }

        // Show home screen
        HomeController homeController = new HomeController();
        homeController.show(primaryStage);
    }

    @Override
    public void stop() {
        // Close database connection
        DatabaseManager.getInstance().close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
