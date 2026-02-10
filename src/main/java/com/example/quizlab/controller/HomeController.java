package com.example.quizlab.controller;

import com.example.quizlab.database.QuizDAO;
import com.example.quizlab.model.Quiz;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.List;

public class HomeController {
    private final QuizDAO quizDAO;

    public HomeController() {
        this.quizDAO = new QuizDAO();
    }

    public void show(Stage stage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #e91e8c 0%, #7b2ff7 100%);");

        VBox centerBox = new VBox(30);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(50));

        // Title
        Label titleLabel = new Label("Quiz Master");
        titleLabel.setStyle("-fx-font-size: 48px; -fx-font-weight: bold; -fx-text-fill: white; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 4, 0, 0, 2);");

        Label subtitleLabel = new Label("Test Your Knowledge!");
        subtitleLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: rgba(255,255,255,0.9);");

        // Menu buttons
        VBox buttonBox = new VBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPrefWidth(300);

        Button takeQuizBtn = new Button("Take a Quiz");
        takeQuizBtn.getStyleClass().add("home-button");
        takeQuizBtn.setPrefWidth(300);
        takeQuizBtn.setPrefHeight(60);
        takeQuizBtn.setOnAction(e -> showQuizSelection(stage));

        Button adminBtn = new Button("Admin Panel");
        adminBtn.getStyleClass().add("home-button");
        adminBtn.setPrefWidth(300);
        adminBtn.setPrefHeight(60);
        adminBtn.setOnAction(e -> openAdminPanel(stage));

        Button exitBtn = new Button("Exit");
        exitBtn.getStyleClass().add("home-button-secondary");
        exitBtn.setPrefWidth(300);
        exitBtn.setPrefHeight(60);
        exitBtn.setOnAction(e -> stage.close());

        buttonBox.getChildren().addAll(takeQuizBtn, adminBtn, exitBtn);

        centerBox.getChildren().addAll(titleLabel, subtitleLabel, buttonBox);
        root.setCenter(centerBox);

        Scene scene = new Scene(root, 900, 600);
        scene.getStylesheets().add(getClass().getResource("/com/example/quizlab/css/styles.css").toExternalForm());

        stage.setTitle("Quiz Master");
        stage.setScene(scene);
        stage.show();
    }

    private void showQuizSelection(Stage stage) {
        Dialog<Quiz> dialog = new Dialog<>();
        dialog.setTitle("Select Quiz");
        dialog.setHeaderText("Choose a quiz to take");

        ButtonType startButtonType = new ButtonType("Start", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(startButtonType, ButtonType.CANCEL);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        Label nameLabel = new Label("Your Name:");
        TextField nameField = new TextField();
        nameField.setPromptText("Enter your name");

        Label quizLabel = new Label("Select Quiz:");
        ListView<Quiz> quizListView = new ListView<>();

        try {
            List<Quiz> activeQuizzes = quizDAO.getActiveQuizzes();
            if (activeQuizzes.isEmpty()) {
                showAlert("No Quizzes", "No active quizzes available. Please contact the administrator.", Alert.AlertType.INFORMATION);
                return;
            }
            quizListView.getItems().addAll(activeQuizzes);
            quizListView.getSelectionModel().selectFirst();
        } catch (SQLException e) {
            showAlert("Error", "Failed to load quizzes: " + e.getMessage(), Alert.AlertType.ERROR);
            return;
        }

        content.getChildren().addAll(nameLabel, nameField, quizLabel, quizListView);
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == startButtonType) {
                if (nameField.getText().trim().isEmpty()) {
                    showAlert("Warning", "Please enter your name", Alert.AlertType.WARNING);
                    return null;
                }
                if (quizListView.getSelectionModel().getSelectedItem() == null) {
                    showAlert("Warning", "Please select a quiz", Alert.AlertType.WARNING);
                    return null;
                }
                return quizListView.getSelectionModel().getSelectedItem();
            }
            return null;
        });

        dialog.showAndWait().ifPresent(quiz -> {
            String studentName = nameField.getText().trim();
            QuizTakerController quizTaker = new QuizTakerController();
            quizTaker.startQuiz(stage, quiz, studentName);
        });
    }

    private void openAdminPanel(Stage stage) {
        AdminController adminController = new AdminController();
        Scene adminScene = adminController.createAdminScene(stage);
        stage.setScene(adminScene);
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
