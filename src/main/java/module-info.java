module com.example.quizlab {
    requires javafx.controls;
    requires transitive javafx.graphics;
    requires transitive java.sql;

    exports com.example.quizlab;
    exports com.example.quizlab.model;
    exports com.example.quizlab.database;
    exports com.example.quizlab.controller;
    exports com.example.quizlab.util;
}