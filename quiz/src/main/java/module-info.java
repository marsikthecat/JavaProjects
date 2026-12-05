module projects.quiz {
    requires javafx.controls;
    requires javafx.fxml;

    opens projects.quiz to javafx.fxml;
    exports projects.quiz;
}