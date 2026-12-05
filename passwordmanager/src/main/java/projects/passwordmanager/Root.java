package projects.passwordmanager;

import javafx.scene.control.Button;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import projects.passwordmanager.components.PasswordGenerator;
import projects.passwordmanager.components.PasswordList;
import projects.passwordmanager.utils.LanguageSwitcher;

/**
 * Main content of the window with tab navigation.
 */
public class Root extends VBox {

  private final LanguageSwitcher languageSwitcher = LanguageSwitcher.getInstance();

  private final PasswordList passwordList = new PasswordList(languageSwitcher);

  private final PasswordGenerator passwordGenerator = new PasswordGenerator(languageSwitcher);

  /**
   * Initializes the Root layout with a TabPane for navigation and
   * a content area for displaying the selected tab's content.
   */
  public Root() {
    TabPane tabPane = createNavigation();
    VBox contentArea = new VBox();
    this.getChildren().addAll(tabPane, contentArea);
    VBox.setVgrow(contentArea, Priority.ALWAYS);
  }

  private TabPane createNavigation() {
    Tab passwordListTab = new Tab();
    passwordListTab.setId("passwordList");
    Tab passwordGeneratorTab = new Tab();
    passwordGeneratorTab.setId("passwordGenerator");

    passwordListTab.setClosable(false);
    passwordGeneratorTab.setClosable(false);
    passwordListTab.setContent(passwordList);
    passwordGeneratorTab.setContent(passwordGenerator);

    TabPane tabPane = new TabPane();
    tabPane.getTabs().addAll(passwordListTab, passwordGeneratorTab);
    languageSwitcher.registerTabs(passwordListTab, passwordGeneratorTab);
    return tabPane;
  }

  /**
   * Saves the password list when the application is closed to ensure that all data is persisted.
   */
  public void propagateCloseRequest() {
    passwordList.save();
  }

  /**
   * Static method for styling buttons.
   */
  public static void style(Button... buttons) {
    for (Button button : buttons) {
      button.setPrefWidth(Button.USE_COMPUTED_SIZE);
      button.setStyle("-fx-background-color: #4CAF50; " + "-fx-text-fill: white; "
              + "-fx-font-size: 14px;" + "-fx-font-weight: bold");
      button.setOnMouseEntered(_ -> button.setStyle("-fx-background-color: #4DDD50; "
              + "-fx-text-fill: white; " + "-fx-font-size: 14px;" + "-fx-font-weight: bold"));
      button.setOnMouseExited(_ -> button.setStyle("-fx-background-color: #4CAF50; "
              + "-fx-text-fill: white; " + "-fx-font-size: 14px;" + "-fx-font-weight: bold"));
    }
  }
}