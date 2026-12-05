module projects.calculator {
    requires javafx.controls;
    requires javafx.fxml;

    opens projects.calculator to javafx.fxml;
    exports projects.calculator;
}