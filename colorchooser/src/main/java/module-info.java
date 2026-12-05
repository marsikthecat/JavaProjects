module projects.colorchooser {
    requires javafx.controls;
    requires javafx.fxml;

    opens projects.colorchooser to javafx.fxml;
    exports projects.colorchooser;
}