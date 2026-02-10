package com.example.quizlab.controller;

import com.example.quizlab.database.*;
import com.example.quizlab.model.*;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuizTakerController {
    private final QuizDAO quizDAO;
    private final QuestionDAO questionDAO;
    private final QuizAttemptDAO attemptDAO;

    private Quiz currentQuiz;
    private List<Question> questions;
    private int currentQuestionIndex = 0;
    private Map<Integer, String> answers = new HashMap<>();

    private Label questionLabel;
    private RadioButton optionA, optionB, optionC, optionD;
    private ToggleGroup answerGroup;
    private Label timerLabel;
    private Label progressLabel;
    private Timeline timeline;
    private int timeRemaining; // in seconds
    private int timeSpent = 0;
    private String studentName;

    public QuizTakerController() {
        this.quizDAO = new QuizDAO();
        this.questionDAO = new QuestionDAO();
        this.attemptDAO = new QuizAttemptDAO();
    }

    public void startQuiz(Stage stage, Quiz quiz, String studentName) {
        this.currentQuiz = quiz;
        this.studentName = studentName;
        this.currentQuestionIndex = 0;
        this.answers.clear();
        this.timeRemaining = quiz.getTimeLimit() * 60; // convert to seconds

        try {
            this.questions = questionDAO.getQuestionsByQuizId(quiz.getId());
            if (questions.isEmpty()) {
                showAlert("Error", "This quiz has no questions!", Alert.AlertType.ERROR);
                return;
            }

            Scene scene = createQuizScene(stage);
            stage.setScene(scene);
            loadQuestion();
            startTimer();
        } catch (SQLException e) {
            showAlert("Error", "Failed to load quiz: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private Scene createQuizScene(Stage stage) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #fff0f7;");

        // Top bar with timer and progress
        HBox topBar = createTopBar();
        root.setTop(topBar);

        // Question area
        VBox questionArea = createQuestionArea();
        root.setCenter(questionArea);

        // Navigation buttons
        HBox navButtons = createNavigationButtons(stage);
        root.setBottom(navButtons);

        Scene scene = new Scene(root, 900, 600);
        scene.getStylesheets().add(getClass().getResource("/com/example/quizlab/css/styles.css").toExternalForm());
        return scene;
    }

    private HBox createTopBar() {
        HBox topBar = new HBox(20);
        topBar.setAlignment(Pos.CENTER);
        topBar.setPadding(new Insets(15));
        topBar.setStyle("-fx-background-color: #e91e8c; -fx-background-radius: 10;");

        Label quizTitle = new Label(currentQuiz.getTitle());
        quizTitle.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        progressLabel = new Label();
        progressLabel.setStyle("-fx-text-fill: white; -fx-font-size: 16px;");

        timerLabel = new Label();
        timerLabel.setStyle("-fx-text-fill: #e63946; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-color: white; -fx-padding: 5 10; -fx-background-radius: 5;");

        topBar.getChildren().addAll(quizTitle, spacer, progressLabel, timerLabel);
        return topBar;
    }

    private VBox createQuestionArea() {
        VBox area = new VBox(20);
        area.setPadding(new Insets(30));
        area.setAlignment(Pos.TOP_CENTER);
        area.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");
        VBox.setVgrow(area, Priority.ALWAYS);

        questionLabel = new Label();
        questionLabel.setWrapText(true);
        questionLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #333333;");
        questionLabel.setMaxWidth(700);

        answerGroup = new ToggleGroup();

        optionA = createOptionButton("A");
        optionB = createOptionButton("B");
        optionC = createOptionButton("C");
        optionD = createOptionButton("D");

        VBox optionsBox = new VBox(15);
        optionsBox.setMaxWidth(700);
        optionsBox.getChildren().addAll(optionA, optionB, optionC, optionD);

        area.getChildren().addAll(questionLabel, optionsBox);
        return area;
    }

    private RadioButton createOptionButton(String option) {
        RadioButton rb = new RadioButton();
        rb.setToggleGroup(answerGroup);
        rb.setWrapText(true);
        rb.setStyle("-fx-font-size: 16px; -fx-padding: 10; -fx-text-fill: #333333;");
        rb.setPrefWidth(700);
        return rb;
    }

    private HBox createNavigationButtons(Stage stage) {
        HBox navBox = new HBox(15);
        navBox.setAlignment(Pos.CENTER);
        navBox.setPadding(new Insets(15));

        Button prevBtn = new Button("Previous");
        prevBtn.getStyleClass().add("secondary-button");
        prevBtn.setOnAction(e -> previousQuestion());

        Button nextBtn = new Button("Next");
        nextBtn.getStyleClass().add("primary-button");
        nextBtn.setOnAction(e -> nextQuestion());

        Button submitBtn = new Button("Submit Quiz");
        submitBtn.getStyleClass().add("success-button");
        submitBtn.setOnAction(e -> submitQuiz(stage));

        navBox.getChildren().addAll(prevBtn, nextBtn, submitBtn);
        return navBox;
    }

    private void loadQuestion() {
        if (currentQuestionIndex < 0 || currentQuestionIndex >= questions.size()) {
            return;
        }

        Question q = questions.get(currentQuestionIndex);
        questionLabel.setText("Q" + (currentQuestionIndex + 1) + ". " + q.getQuestionText());

        optionA.setText("A) " + q.getOptionA());
        optionB.setText("B) " + q.getOptionB());
        optionC.setText("C) " + q.getOptionC());
        optionD.setText("D) " + q.getOptionD());

        // Load previously selected answer if exists
        String savedAnswer = answers.get(q.getId());
        answerGroup.selectToggle(null);
        if (savedAnswer != null) {
            switch (savedAnswer) {
                case "A" -> answerGroup.selectToggle(optionA);
                case "B" -> answerGroup.selectToggle(optionB);
                case "C" -> answerGroup.selectToggle(optionC);
                case "D" -> answerGroup.selectToggle(optionD);
            }
        }

        updateProgress();
    }

    private void saveCurrentAnswer() {
        if (currentQuestionIndex >= 0 && currentQuestionIndex < questions.size()) {
            Question q = questions.get(currentQuestionIndex);
            RadioButton selected = (RadioButton) answerGroup.getSelectedToggle();

            if (selected != null) {
                String answer = selected.getText().substring(0, 1); // Get A, B, C, or D
                answers.put(q.getId(), answer);
            }
        }
    }

    private void previousQuestion() {
        saveCurrentAnswer();
        if (currentQuestionIndex > 0) {
            currentQuestionIndex--;
            loadQuestion();
        }
    }

    private void nextQuestion() {
        saveCurrentAnswer();
        if (currentQuestionIndex < questions.size() - 1) {
            currentQuestionIndex++;
            loadQuestion();
        }
    }

    private void submitQuiz(Stage stage) {
        saveCurrentAnswer();

        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Submit Quiz");
        confirmDialog.setHeaderText("Submit your quiz?");
        confirmDialog.setContentText(
            "You have answered " + answers.size() + " out of " + questions.size() + " questions.\n" +
            "Are you sure you want to submit?"
        );

        confirmDialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                stopTimer();
                calculateAndSaveScore(stage);
            }
        });
    }

    private void calculateAndSaveScore(Stage stage) {
        int score = 0;
        int totalPoints = 0;

        for (Question q : questions) {
            totalPoints += q.getPoints();
            String userAnswer = answers.get(q.getId());
            if (userAnswer != null && userAnswer.equals(q.getCorrectAnswer())) {
                score += q.getPoints();
            }
        }

        // Save attempt to database
        QuizAttempt attempt = new QuizAttempt();
        attempt.setQuizId(currentQuiz.getId());
        attempt.setStudentName(studentName);
        attempt.setScore(score);
        attempt.setTotalPoints(totalPoints);
        attempt.setAttemptDate(LocalDateTime.now());
        attempt.setTimeSpent(timeSpent);

        try {
            attemptDAO.createAttempt(attempt);
            showResultScreen(stage, score, totalPoints);
        } catch (SQLException e) {
            showAlert("Error", "Failed to save quiz results: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void showResultScreen(Stage stage, int score, int totalPoints) {
        VBox root = new VBox(30);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(50));
        root.setStyle("-fx-background-color: #fff0f7;");

        double percentage = (score * 100.0) / totalPoints;

        Label congrats = new Label("Quiz Completed!");
        congrats.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #e91e8c;");

        Label scoreLabel = new Label(score + " / " + totalPoints);
        scoreLabel.setStyle("-fx-font-size: 48px; -fx-font-weight: bold; -fx-text-fill: #0099cc;");

        Label percentLabel = new Label(String.format("%.1f%%", percentage));
        percentLabel.setStyle("-fx-font-size: 36px; -fx-text-fill: #00b368;");

        String grade = getGrade(percentage);
        Label gradeLabel = new Label("Grade: " + grade);
        gradeLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: #e63946;");

        Label timeLabel = new Label("Time spent: " + formatTime(timeSpent));
        timeLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #333333;");

        Button homeBtn = new Button("Back to Home");
        homeBtn.getStyleClass().add("primary-button");
        homeBtn.setOnAction(e -> new HomeController().show(stage));

        root.getChildren().addAll(congrats, scoreLabel, percentLabel, gradeLabel, timeLabel, homeBtn);

        Scene scene = new Scene(root, 800, 600);
        scene.getStylesheets().add(getClass().getResource("/com/example/quizlab/css/styles.css").toExternalForm());
        stage.setScene(scene);
    }

    private String getGrade(double percentage) {
        if (percentage >= 90) return "A";
        if (percentage >= 80) return "B";
        if (percentage >= 70) return "C";
        if (percentage >= 60) return "D";
        return "F";
    }

    private void startTimer() {
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            timeRemaining--;
            timeSpent++;
            updateTimerDisplay();

            if (timeRemaining <= 0) {
                stopTimer();
                showAlert("Time's Up!", "Your quiz has been automatically submitted.", Alert.AlertType.INFORMATION);
                calculateAndSaveScore((Stage) timerLabel.getScene().getWindow());
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void stopTimer() {
        if (timeline != null) {
            timeline.stop();
        }
    }

    private void updateTimerDisplay() {
        timerLabel.setText("Time: " + formatTime(timeRemaining));

        // Change color when time is running out
        if (timeRemaining < 60) {
            timerLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-color: #e63946; -fx-padding: 5 10; -fx-background-radius: 5;");
        }
    }

    private void updateProgress() {
        progressLabel.setText("Question " + (currentQuestionIndex + 1) + " of " + questions.size());
    }

    private String formatTime(int seconds) {
        int minutes = seconds / 60;
        int secs = seconds % 60;
        return String.format("%02d:%02d", minutes, secs);
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
