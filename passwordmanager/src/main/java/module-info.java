module projects.passwordmanager {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.kordamp.ikonli.javafx;
    requires com.google.gson;
    requires io.github.cdimascio.dotenv.java;

    opens projects.passwordmanager to javafx.fxml;
    opens projects.passwordmanager.components to javafx.fxml;
    opens projects.passwordmanager.data to com.google.gson;
    exports projects.passwordmanager;
}