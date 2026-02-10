package com.example.quizlab.utility;


import com.example.quizlab.database.QuestionDAO;
import com.example.quizlab.database.QuizDAO;
import com.example.quizlab.model.Question;
import com.example.quizlab.model.Quiz;

import java.sql.SQLException;

public class SampleDataLoader {

    public static void loadSampleData() {
        System.out.println("Beginning sample data loading...");
        QuizDAO quizDAO = new QuizDAO();
        QuestionDAO questionDAO = new QuestionDAO();

        try {
            // Optional: Clear existing data to avoid duplicates if needed
            clearData(quizDAO);

            // Check if data already exists to avoid duplication
            if (!quizDAO.getAllQuizzes().isEmpty()) {
                System.out.println("Data already exists. Skipping sample data load.");
                return;
            }

            // Create sample quiz 1: Java Basics
            Quiz javaQuiz = new Quiz();
            javaQuiz.setTitle("Java Programming Basics");
            javaQuiz.setDescription("Test your knowledge of fundamental Java concepts");
            javaQuiz.setTimeLimit(15);
            javaQuiz.setActive(true);

            int javaQuizId = quizDAO.createQuiz(javaQuiz);
            if (javaQuizId != -1) {
                // Add questions for Java quiz
                addQuestion(questionDAO, javaQuizId,
                        "What is the size of an int in Java?",
                        "16 bits", "32 bits", "64 bits", "8 bits",
                        "B", 1);

                addQuestion(questionDAO, javaQuizId,
                        "Which keyword is used to inherit a class in Java?",
                        "implements", "extends", "inherits", "super",
                        "B", 1);

                addQuestion(questionDAO, javaQuizId,
                        "What is the default value of a boolean variable in Java?",
                        "true", "false", "null", "0",
                        "B", 1);

                addQuestion(questionDAO, javaQuizId,
                        "Which method is the entry point of a Java application?",
                        "start()", "main()", "run()", "init()",
                        "B", 1);

                addQuestion(questionDAO, javaQuizId,
                        "What does JVM stand for?",
                        "Java Virtual Machine", "Java Variable Method", "Java Verified Mode", "Java Visual Manager",
                        "A", 1);
            }

            // Create sample quiz 2: Database Concepts
            Quiz dbQuiz = new Quiz();
            dbQuiz.setTitle("Database Fundamentals");
            dbQuiz.setDescription("Essential database and SQL concepts");
            dbQuiz.setTimeLimit(20);
            dbQuiz.setActive(true);

            int dbQuizId = quizDAO.createQuiz(dbQuiz);
            if (dbQuizId != -1) {
                // Add questions for Database quiz
                addQuestion(questionDAO, dbQuizId,
                        "What does SQL stand for?",
                        "Structured Query Language", "Simple Question Language", "Standard Query List", "System Query Logic",
                        "A", 1);

                addQuestion(questionDAO, dbQuizId,
                        "Which SQL statement is used to retrieve data from a database?",
                        "GET", "SELECT", "FETCH", "RETRIEVE",
                        "B", 1);

                addQuestion(questionDAO, dbQuizId,
                        "What is a primary key?",
                        "A unique identifier for a table row", "The first column in a table", "The most important data", "A foreign key reference",
                        "A", 2);

                addQuestion(questionDAO, dbQuizId,
                        "Which clause is used to filter results in SQL?",
                        "FILTER", "WHERE", "HAVING", "IF",
                        "B", 1);

                addQuestion(questionDAO, dbQuizId,
                        "What type of relationship connects two tables using a foreign key?",
                        "One-to-One", "Many-to-Many", "One-to-Many", "All of the above",
                        "D", 2);
            }

            // Create sample quiz 3: General Knowledge
            Quiz gkQuiz = new Quiz();
            gkQuiz.setTitle("General Knowledge Quiz");
            gkQuiz.setDescription("Test your general knowledge across various topics");
            gkQuiz.setTimeLimit(10);
            gkQuiz.setActive(true);

            int gkQuizId = quizDAO.createQuiz(gkQuiz);
            if (gkQuizId != -1) {
                // Add questions for General Knowledge quiz
                addQuestion(questionDAO, gkQuizId,
                        "What is the capital of France?",
                        "London", "Berlin", "Paris", "Madrid",
                        "C", 1);

                addQuestion(questionDAO, gkQuizId,
                        "Who painted the Mona Lisa?",
                        "Vincent van Gogh", "Leonardo da Vinci", "Pablo Picasso", "Michelangelo",
                        "B", 1);

                addQuestion(questionDAO, gkQuizId,
                        "What is the largest planet in our solar system?",
                        "Earth", "Mars", "Jupiter", "Saturn",
                        "C", 1);

                addQuestion(questionDAO, gkQuizId,
                        "In which year did World War II end?",
                        "1943", "1944", "1945", "1946",
                        "C", 1);

                addQuestion(questionDAO, gkQuizId,
                        "What is the smallest country in the world?",
                        "Monaco", "San Marino", "Vatican City", "Liechtenstein",
                        "C", 1);
            }

            System.out.println("✅ Sample data loaded successfully!");
            System.out.println("   - 3 Quizzes processed");

        } catch (SQLException e) {
            System.err.println("❌ Error loading sample data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void addQuestion(QuestionDAO dao, int quizId, String questionText,
                                    String optA, String optB, String optC, String optD,
                                    String correct, int points) throws SQLException {
        Question question = new Question();
        question.setQuizId(quizId);
        question.setQuestionText(questionText);
        question.setOptionA(optA);
        question.setOptionB(optB);
        question.setOptionC(optC);
        question.setOptionD(optD);
        question.setCorrectAnswer(correct);
        question.setPoints(points);

        dao.createQuestion(question);
    }

    private static void clearData(QuizDAO quizDAO) throws SQLException {
        System.out.println("Clearing existing data...");
        for (Quiz q : quizDAO.getAllQuizzes()) {
            quizDAO.deleteQuiz(q.getId());
        }
        System.out.println("Existing data cleared.");
    }
}
