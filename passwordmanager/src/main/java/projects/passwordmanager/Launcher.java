package projects.passwordmanager;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * PasswordServiceCallback: 29 lines.
 * PasswordGenerator: 113 lines.
 * PasswordList: 303 lines.
 * Password: 41 lines.
 * PasswordEntry: 57 lines.
 * PasswordService: 195 lines.
 * LanguageSwitcher: 102 lines.
 * PasswordStrengthCalculator: 52 lines.
 * Root: 72 lines.
 * Launcher: 32 lines.
 * Total: 996 lines + 13 lines fxml + 74 lines bundles.
 */
public class Launcher extends Application {

  @Override
  public void start(Stage stage) {
    Root root = new Root();
    Scene scene = new Scene(root, 350, 300);
    stage.setResizable(false);
    stage.setTitle("Password Manager");
    stage.setScene(scene);
    stage.setOnCloseRequest(_ -> root.propagateCloseRequest());
    stage.show();
  }
}