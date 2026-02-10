package com.example.quizlab.controller;

import com.example.quizlab.database.*;
import com.example.quizlab.model.*;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.Timer;
import java.util.TimerTask;

public class AdminController {
    private final QuizDAO quizDAO;
    private final QuestionDAO questionDAO;
    private final QuizAttemptDAO attemptDAO;

    private TableView<Quiz> quizTable;
    private TableView<Question> questionTable;
    private ObservableList<Quiz> quizzes;
    private ObservableList<Question> questions;

    private Quiz selectedQuiz;
    private Timer refreshTimer;

    public AdminController() {
        this.quizDAO = new QuizDAO();
        this.questionDAO = new QuestionDAO();
        this.attemptDAO = new QuizAttemptDAO();
    }

    public Scene createAdminScene(Stage stage) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #fff0f7;");

        // Top bar
        HBox topBar = createTopBar(stage);
        root.setTop(topBar);

        // Main content with split pane
        SplitPane splitPane = new SplitPane();
        splitPane.setDividerPositions(0.4);

        VBox leftPane = createQuizListPane();
        VBox rightPane = createQuestionPane();

        splitPane.getItems().addAll(leftPane, rightPane);
        root.setCenter(splitPane);

        loadQuizzes();
        startAutoRefresh();

        Scene scene = new Scene(root, 1200, 700);
        scene.getStylesheets().add(getClass().getResource("/com/example/quizlab/css/styles.css").toExternalForm());
        return scene;
    }

    private HBox createTopBar(Stage stage) {
        HBox topBar = new HBox(15);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10));
        topBar.setStyle("-fx-background-color: #e91e8c; -fx-background-radius: 10;");

        Label titleLabel = new Label("Quiz Admin Panel");
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button dashboardBtn = new Button("Dashboard");
        dashboardBtn.getStyleClass().add("primary-button");
        dashboardBtn.setOnAction(e -> showDashboard());

        Button backBtn = new Button("Back to Home");
        backBtn.getStyleClass().add("secondary-button");
        backBtn.setOnAction(e -> {
            stopAutoRefresh();
            new HomeController().show(stage);
        });

        topBar.getChildren().addAll(titleLabel, spacer, dashboardBtn, backBtn);
        return topBar;
    }

    private VBox createQuizListPane() {
        VBox pane = new VBox(10);
        pane.setPadding(new Insets(10));
        pane.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");

        Label titleLabel = new Label("Quizzes");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #e91e8c;");

        // Buttons
        HBox buttonBox = new HBox(10);
        Button addBtn = new Button("+ New Quiz");
        addBtn.getStyleClass().add("success-button");
        addBtn.setOnAction(e -> showAddQuizDialog());

        Button editBtn = new Button("Edit");
        editBtn.getStyleClass().add("primary-button");
        editBtn.setOnAction(e -> showEditQuizDialog());

        Button deleteBtn = new Button("Delete");
        deleteBtn.getStyleClass().add("danger-button");
        deleteBtn.setOnAction(e -> deleteSelectedQuiz());

        buttonBox.getChildren().addAll(addBtn, editBtn, deleteBtn);

        // Table
        quizTable = new TableView<>();
        quizTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Quiz, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));

        TableColumn<Quiz, Integer> timeLimitCol = new TableColumn<>("Time (min)");
        timeLimitCol.setCellValueFactory(new PropertyValueFactory<>("timeLimit"));
        timeLimitCol.setPrefWidth(80);

        TableColumn<Quiz, Boolean> activeCol = new TableColumn<>("Active");
        activeCol.setCellValueFactory(new PropertyValueFactory<>("active"));
        activeCol.setPrefWidth(60);

        quizTable.getColumns().addAll(titleCol, timeLimitCol, activeCol);
        quizTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            selectedQuiz = newVal;
            loadQuestions();
        });

        VBox.setVgrow(quizTable, Priority.ALWAYS);
        pane.getChildren().addAll(titleLabel, buttonBox, quizTable);

        return pane;
    }

    private VBox createQuestionPane() {
        VBox pane = new VBox(10);
        pane.setPadding(new Insets(10));
        pane.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");

        Label titleLabel = new Label("Questions");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #e91e8c;");

        // Buttons
        HBox buttonBox = new HBox(10);
        Button addBtn = new Button("+ Add Question");
        addBtn.getStyleClass().add("success-button");
        addBtn.setOnAction(e -> showAddQuestionDialog());

        Button editBtn = new Button("Edit");
        editBtn.getStyleClass().add("primary-button");
        editBtn.setOnAction(e -> showEditQuestionDialog());

        Button deleteBtn = new Button("Delete");
        deleteBtn.getStyleClass().add("danger-button");
        deleteBtn.setOnAction(e -> deleteSelectedQuestion());

        buttonBox.getChildren().addAll(addBtn, editBtn, deleteBtn);

        // Table
        questionTable = new TableView<>();
        questionTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Question, String> questionCol = new TableColumn<>("Question");
        questionCol.setCellValueFactory(new PropertyValueFactory<>("questionText"));

        TableColumn<Question, String> answerCol = new TableColumn<>("Answer");
        answerCol.setCellValueFactory(new PropertyValueFactory<>("correctAnswer"));
        answerCol.setPrefWidth(70);

        TableColumn<Question, Integer> pointsCol = new TableColumn<>("Points");
        pointsCol.setCellValueFactory(new PropertyValueFactory<>("points"));
        pointsCol.setPrefWidth(70);

        questionTable.getColumns().addAll(questionCol, answerCol, pointsCol);

        VBox.setVgrow(questionTable, Priority.ALWAYS);
        pane.getChildren().addAll(titleLabel, buttonBox, questionTable);

        return pane;
    }

    private void showAddQuizDialog() {
        Dialog<Quiz> dialog = new Dialog<>();
        dialog.setTitle("Create New Quiz");
        dialog.setHeaderText("Enter quiz details");

        ButtonType createButtonType = new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField titleField = new TextField();
        titleField.setPromptText("Quiz Title");
        TextArea descField = new TextArea();
        descField.setPromptText("Description");
        descField.setPrefRowCount(3);
        TextField timeLimitField = new TextField("30");
        timeLimitField.setPromptText("Time Limit (minutes)");
        CheckBox activeCheck = new CheckBox("Active");
        activeCheck.setSelected(true);

        grid.add(new Label("Title:"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Description:"), 0, 1);
        grid.add(descField, 1, 1);
        grid.add(new Label("Time Limit:"), 0, 2);
        grid.add(timeLimitField, 1, 2);
        grid.add(activeCheck, 1, 3);

        dialog.getDialogPane().setContent(grid);
        Platform.runLater(() -> titleField.requestFocus());

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == createButtonType) {
                Quiz quiz = new Quiz();
                quiz.setTitle(titleField.getText());
                quiz.setDescription(descField.getText());
                quiz.setTimeLimit(Integer.parseInt(timeLimitField.getText()));
                quiz.setActive(activeCheck.isSelected());
                return quiz;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(quiz -> {
            try {
                quizDAO.createQuiz(quiz);
                loadQuizzes();
                showAlert("Success", "Quiz created successfully!", Alert.AlertType.INFORMATION);
            } catch (SQLException e) {
                showAlert("Error", "Failed to create quiz: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        });
    }

    private void showEditQuizDialog() {
        if (selectedQuiz == null) {
            showAlert("Warning", "Please select a quiz to edit", Alert.AlertType.WARNING);
            return;
        }

        final Quiz quizToEdit = selectedQuiz;

        Dialog<Quiz> dialog = new Dialog<>();
        dialog.setTitle("Edit Quiz");
        dialog.setHeaderText("Edit quiz details");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField titleField = new TextField(quizToEdit.getTitle());
        TextArea descField = new TextArea(quizToEdit.getDescription());
        descField.setPrefRowCount(3);
        TextField timeLimitField = new TextField(String.valueOf(quizToEdit.getTimeLimit()));
        CheckBox activeCheck = new CheckBox("Active");
        activeCheck.setSelected(quizToEdit.isActive());

        grid.add(new Label("Title:"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Description:"), 0, 1);
        grid.add(descField, 1, 1);
        grid.add(new Label("Time Limit:"), 0, 2);
        grid.add(timeLimitField, 1, 2);
        grid.add(activeCheck, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                quizToEdit.setTitle(titleField.getText());
                quizToEdit.setDescription(descField.getText());
                quizToEdit.setTimeLimit(Integer.parseInt(timeLimitField.getText()));
                quizToEdit.setActive(activeCheck.isSelected());
                return quizToEdit;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(quiz -> {
            try {
                quizDAO.updateQuiz(quiz);
                loadQuizzes();
                showAlert("Success", "Quiz updated successfully!", Alert.AlertType.INFORMATION);
            } catch (SQLException e) {
                showAlert("Error", "Failed to update quiz: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        });
    }

    private void deleteSelectedQuiz() {
        if (selectedQuiz == null) {
            showAlert("Warning", "Please select a quiz to delete", Alert.AlertType.WARNING);
            return;
        }

        final Quiz quizToDelete = selectedQuiz;

        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Confirm Delete");
        confirmDialog.setHeaderText("Delete Quiz");
        confirmDialog.setContentText("Are you sure you want to delete '" + quizToDelete.getTitle() + "'?\nThis will also delete all associated questions.");

        confirmDialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    quizDAO.deleteQuiz(quizToDelete.getId());
                    loadQuizzes();
                    selectedQuiz = null;
                    if (questions != null) questions.clear();
                    showAlert("Success", "Quiz deleted successfully!", Alert.AlertType.INFORMATION);
                } catch (SQLException e) {
                    showAlert("Error", "Failed to delete quiz: " + e.getMessage(), Alert.AlertType.ERROR);
                }
            }
        });
    }

    private void showAddQuestionDialog() {
        if (selectedQuiz == null) {
            showAlert("Warning", "Please select a quiz first", Alert.AlertType.WARNING);
            return;
        }

        final Quiz quizForQuestion = selectedQuiz;

        Dialog<Question> dialog = new Dialog<>();
        dialog.setTitle("Add Question");
        dialog.setHeaderText("Add question to: " + quizForQuestion.getTitle());

        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextArea questionField = new TextArea();
        questionField.setPromptText("Question text");
        questionField.setPrefRowCount(2);
        TextField optionA = new TextField();
        optionA.setPromptText("Option A");
        TextField optionB = new TextField();
        optionB.setPromptText("Option B");
        TextField optionC = new TextField();
        optionC.setPromptText("Option C");
        TextField optionD = new TextField();
        optionD.setPromptText("Option D");

        ComboBox<String> correctAnswer = new ComboBox<>();
        correctAnswer.getItems().addAll("A", "B", "C", "D");
        correctAnswer.setValue("A");

        TextField pointsField = new TextField("1");

        grid.add(new Label("Question:"), 0, 0);
        grid.add(questionField, 1, 0);
        grid.add(new Label("Option A:"), 0, 1);
        grid.add(optionA, 1, 1);
        grid.add(new Label("Option B:"), 0, 2);
        grid.add(optionB, 1, 2);
        grid.add(new Label("Option C:"), 0, 3);
        grid.add(optionC, 1, 3);
        grid.add(new Label("Option D:"), 0, 4);
        grid.add(optionD, 1, 4);
        grid.add(new Label("Correct Answer:"), 0, 5);
        grid.add(correctAnswer, 1, 5);
        grid.add(new Label("Points:"), 0, 6);
        grid.add(pointsField, 1, 6);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                Question question = new Question();
                question.setQuizId(quizForQuestion.getId());
                question.setQuestionText(questionField.getText());
                question.setOptionA(optionA.getText());
                question.setOptionB(optionB.getText());
                question.setOptionC(optionC.getText());
                question.setOptionD(optionD.getText());
                question.setCorrectAnswer(correctAnswer.getValue());
                question.setPoints(Integer.parseInt(pointsField.getText()));
                return question;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(question -> {
            try {
                questionDAO.createQuestion(question);
                loadQuestions();
                showAlert("Success", "Question added successfully!", Alert.AlertType.INFORMATION);
            } catch (SQLException e) {
                showAlert("Error", "Failed to add question: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        });
    }

    private void showEditQuestionDialog() {
        Question selected = questionTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Warning", "Please select a question to edit", Alert.AlertType.WARNING);
            return;
        }

        Dialog<Question> dialog = new Dialog<>();
        dialog.setTitle("Edit Question");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextArea questionField = new TextArea(selected.getQuestionText());
        questionField.setPrefRowCount(2);
        TextField optionA = new TextField(selected.getOptionA());
        TextField optionB = new TextField(selected.getOptionB());
        TextField optionC = new TextField(selected.getOptionC());
        TextField optionD = new TextField(selected.getOptionD());

        ComboBox<String> correctAnswer = new ComboBox<>();
        correctAnswer.getItems().addAll("A", "B", "C", "D");
        correctAnswer.setValue(selected.getCorrectAnswer());

        TextField pointsField = new TextField(String.valueOf(selected.getPoints()));

        grid.add(new Label("Question:"), 0, 0);
        grid.add(questionField, 1, 0);
        grid.add(new Label("Option A:"), 0, 1);
        grid.add(optionA, 1, 1);
        grid.add(new Label("Option B:"), 0, 2);
        grid.add(optionB, 1, 2);
        grid.add(new Label("Option C:"), 0, 3);
        grid.add(optionC, 1, 3);
        grid.add(new Label("Option D:"), 0, 4);
        grid.add(optionD, 1, 4);
        grid.add(new Label("Correct Answer:"), 0, 5);
        grid.add(correctAnswer, 1, 5);
        grid.add(new Label("Points:"), 0, 6);
        grid.add(pointsField, 1, 6);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                selected.setQuestionText(questionField.getText());
                selected.setOptionA(optionA.getText());
                selected.setOptionB(optionB.getText());
                selected.setOptionC(optionC.getText());
                selected.setOptionD(optionD.getText());
                selected.setCorrectAnswer(correctAnswer.getValue());
                selected.setPoints(Integer.parseInt(pointsField.getText()));
                return selected;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(question -> {
            try {
                questionDAO.updateQuestion(question);
                loadQuestions();
                showAlert("Success", "Question updated successfully!", Alert.AlertType.INFORMATION);
            } catch (SQLException e) {
                showAlert("Error", "Failed to update question: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        });
    }

    private void deleteSelectedQuestion() {
        Question selected = questionTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Warning", "Please select a question to delete", Alert.AlertType.WARNING);
            return;
        }

        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Confirm Delete");
        confirmDialog.setHeaderText("Delete Question");
        confirmDialog.setContentText("Are you sure you want to delete this question?");

        confirmDialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    questionDAO.deleteQuestion(selected.getId());
                    loadQuestions();
                    showAlert("Success", "Question deleted successfully!", Alert.AlertType.INFORMATION);
                } catch (SQLException e) {
                    showAlert("Error", "Failed to delete question: " + e.getMessage(), Alert.AlertType.ERROR);
                }
            }
        });
    }

    private void showDashboard() {
        Stage dashboardStage = new Stage();
        dashboardStage.setTitle("Quiz Dashboard");

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #fff0f7;");

        Label titleLabel = new Label("Quiz Statistics Dashboard");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #e91e8c;");

        // Statistics cards
        HBox statsBox = new HBox(15);
        try {
            int totalQuizzes = quizDAO.getAllQuizzes().size();
            int totalAttempts = attemptDAO.getTotalAttempts();
            double avgScore = attemptDAO.getAverageScore();

            VBox quizCard = createStatCard("Total Quizzes", String.valueOf(totalQuizzes), "#0099cc");
            VBox attemptCard = createStatCard("Total Attempts", String.valueOf(totalAttempts), "#00b368");
            VBox scoreCard = createStatCard("Avg Score", String.format("%.1f%%", avgScore), "#e63946");

            statsBox.getChildren().addAll(quizCard, attemptCard, scoreCard);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Recent attempts table
        Label recentLabel = new Label("Recent Quiz Attempts");
        recentLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #333333;");

        TableView<QuizAttempt> attemptTable = new TableView<>();
        attemptTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<QuizAttempt, String> studentCol = new TableColumn<>("Student");
        studentCol.setCellValueFactory(new PropertyValueFactory<>("studentName"));

        TableColumn<QuizAttempt, Integer> scoreCol = new TableColumn<>("Score");
        scoreCol.setCellValueFactory(new PropertyValueFactory<>("score"));

        TableColumn<QuizAttempt, Integer> totalCol = new TableColumn<>("Total");
        totalCol.setCellValueFactory(new PropertyValueFactory<>("totalPoints"));

        TableColumn<QuizAttempt, String> percentCol = new TableColumn<>("Percentage");
        percentCol.setCellValueFactory(cellData ->
            new javafx.beans.property.SimpleStringProperty(
                String.format("%.1f%%", cellData.getValue().getPercentage())
            )
        );

        attemptTable.getColumns().addAll(studentCol, scoreCol, totalCol, percentCol);

        try {
            attemptTable.setItems(attemptDAO.getRecentAttempts(10));
        } catch (SQLException e) {
            e.printStackTrace();
        }

        root.getChildren().addAll(titleLabel, statsBox, recentLabel, attemptTable);

        Scene scene = new Scene(root, 800, 600);
        scene.getStylesheets().add(getClass().getResource("/com/example/quizlab/css/styles.css").toExternalForm());
        dashboardStage.setScene(scene);
        dashboardStage.show();
    }

    private VBox createStatCard(String title, String value, String color) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 10;");
        card.setPrefWidth(200);

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-text-fill: white; -fx-font-size: 32px; -fx-font-weight: bold;");

        card.getChildren().addAll(titleLabel, valueLabel);
        return card;
    }

    private void loadQuizzes() {
        // Capture current selections
        Quiz currentQuiz = quizTable.getSelectionModel().getSelectedItem();
        int selectedQuizId = (currentQuiz != null) ? currentQuiz.getId() : -1;

        Question currentQuestion = questionTable.getSelectionModel().getSelectedItem();
        int selectedQuestionId = (currentQuestion != null) ? currentQuestion.getId() : -1;

        try {
            quizzes = quizDAO.getAllQuizzes();
            quizTable.setItems(quizzes);

            // Restore selection
            if (selectedQuizId != -1) {
                for (Quiz q : quizzes) {
                    if (q.getId() == selectedQuizId) {
                        quizTable.getSelectionModel().select(q);
                        break;
                    }
                }

                // Restore question selection if a quiz was selected and restored
                // (Selecting the quiz triggers loadQuestions via listener synchronously)
                if (selectedQuestionId != -1) {
                    for (Question q : questionTable.getItems()) {
                        if (q.getId() == selectedQuestionId) {
                            questionTable.getSelectionModel().select(q);
                            break;
                        }
                    }
                }
            }
        } catch (SQLException e) {
            showAlert("Error", "Failed to load quizzes: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void loadQuestions() {
        if (selectedQuiz != null) {
            try {
                questions = questionDAO.getQuestionsByQuizId(selectedQuiz.getId());
                questionTable.setItems(questions);
            } catch (SQLException e) {
                showAlert("Error", "Failed to load questions: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        } else {
            questionTable.getItems().clear();
        }
    }

    private void startAutoRefresh() {
        refreshTimer = new Timer(true);
        refreshTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> {
                    loadQuizzes();
                });
            }
        }, 5000, 5000); // Refresh every 5 seconds
    }

    private void stopAutoRefresh() {
        if (refreshTimer != null) {
            refreshTimer.cancel();
        }
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
