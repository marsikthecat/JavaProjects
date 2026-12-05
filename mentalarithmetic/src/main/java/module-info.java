module projects.mentalarithmetic {
    requires javafx.controls;
    requires javafx.fxml;

    opens projects.mentalarithmetic to javafx.fxml;
    exports projects.mentalarithmetic;
}