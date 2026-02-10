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
