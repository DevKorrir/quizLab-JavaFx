module com.example.quizlab {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;

    opens com.example.quizlab to javafx.fxml;
    exports com.example.quizlab;
}