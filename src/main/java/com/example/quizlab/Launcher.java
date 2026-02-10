package com.example.quizlab;

/**
 * Launcher class for the QuizLab application.
 * This separate entry point avoids JavaFX module system issues
 * where the main class cannot directly extend Application.
 */
public class Launcher {
    public static void main(String[] args) {
        QuizLabApplication.main(args);
    }
}
