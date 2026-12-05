package projects.passwordmanager.components;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javax.crypto.NoSuchPaddingException;
import org.kordamp.ikonli.javafx.FontIcon;
import projects.passwordmanager.Root;
import projects.passwordmanager.callback.PasswordServiceCallback;
import projects.passwordmanager.data.PasswordEntry;
import projects.passwordmanager.data.PasswordService;
import projects.passwordmanager.utils.LanguageSwitcher;

/**
 * Responsible for displaying the list of password entries and handling user interactions.
 */
public class PasswordList extends AnchorPane {

  @FXML
  private PasswordField passwordTextField;
  @FXML
  private TextField usernameTextField;
  @FXML
  private TextField topicTextField;
  @FXML
  private Button addEntryBtn;
  @FXML
  private ListView<PasswordEntry> passwordEntries;
  @FXML
  private Label notificationLabel;
  @FXML
  private Button langBtn;

  private final PasswordService passwordService = new PasswordService();

  private final PasswordServiceCallback callback = new PasswordServiceCallback(passwordService);

  private final LanguageSwitcher languageSwitcher;

  /**
   * Constructor for the PasswordList.
   * Initializes the FXML loader and sets up the controller.
   */
  public PasswordList(LanguageSwitcher languageSwitcher) {
    this.languageSwitcher = languageSwitcher;
    FXMLLoader loader = new FXMLLoader(getClass().getResource("/passwordListView.fxml"));
    loader.setRoot(this);
    loader.setController(this);
    try {
      loader.load();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * Initializes the controller after the FXML has been loaded.
   * Sets up the password manager, loads existing passwords, and configures the UI components.
   */
  @FXML
  public void initialize() {
    passwordService.addCallback(callback);
    try {
      passwordService.load();
    } catch (IOException | ClassNotFoundException e) {
      Alert alert = new Alert(Alert.AlertType.ERROR,
              languageSwitcher.getBundle().getString("failedLoad") + e.getMessage());
      alert.showAndWait();
    }
    passwordEntries.setItems(callback.passwordEntries());
    passwordEntries.setFocusTraversable(false);
    passwordEntries.setCellFactory(_ -> new ListCell<>() {

      @Override
      protected void updateItem(PasswordEntry item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null) {
          setGraphic(null);
          return;
        }
        Label topicLabel = new Label(item.getTopic());
        Label usernameLabel = new Label(item.getUsername());

        String hiddenPassword = "•".repeat(item.getPassword().length());
        Label passwordLabel = new Label(hiddenPassword);

        topicLabel.setStyle(
            """
            -fx-font-size: 14px;
            -fx-font-weight: bold;
            -fx-text-fill: black;
            """);
        usernameLabel.setStyle(
            """
            -fx-font-size: 12px;
            -fx-text-fill: #444;
            """);
        passwordLabel.setStyle(
            """
            -fx-font-size: 12px;
            -fx-text-fill: #666;
            """);

        setUpClipboardCopyHandler("password", passwordLabel, item);
        setUpClipboardCopyHandler("username", usernameLabel, item);

        Button togglePasswordButton = new Button();

        FontIcon eyeIcon = new FontIcon("fas-eye");
        eyeIcon.setIconSize(11);
        FontIcon eyeSlashIcon = new FontIcon("fas-eye-slash");
        eyeSlashIcon.setIconSize(11);
        togglePasswordButton.setGraphic(eyeIcon);
        togglePasswordButton.setOnAction(_ -> {
          boolean showing = passwordLabel.getText().equals(item.getPassword());
          if (showing) {
            passwordLabel.setText(hiddenPassword);
            togglePasswordButton.setGraphic(eyeIcon);
          } else {
            passwordLabel.setText(item.getPassword());
            togglePasswordButton.setGraphic(eyeSlashIcon);
          }
        });
        FontIcon editIcon = new FontIcon("fas-pen");
        editIcon.setIconSize(10);
        Button editButton = new Button();
        editButton.setGraphic(editIcon);
        editButton.setOnAction(_ -> prompt(item, "edit"));

        FontIcon trashIcon = new FontIcon("fas-trash");
        trashIcon.setIconSize(10);
        Button deleteButton = new Button();
        deleteButton.setGraphic(trashIcon);
        deleteButton.setOnAction(_ -> passwordService.removePassword(item.getId()));

        String buttonStyle =
            """
            -fx-background-color: transparent;
            -fx-cursor: hand;
            -fx-padding: 2;
            """;

        togglePasswordButton.setStyle(buttonStyle);
        editButton.setStyle(buttonStyle);
        deleteButton.setStyle(buttonStyle);

        VBox textBox = new VBox(1, topicLabel, usernameLabel, passwordLabel);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox buttonBox = new HBox(4, togglePasswordButton, editButton, deleteButton);
        HBox root = getHbox(textBox, spacer, buttonBox);

        setStyle(
            """
            -fx-background-color: transparent;
            -fx-padding: 2 0 2 0;
            """);
        setGraphic(root);
      }

      private static HBox getHbox(VBox textBox, Region spacer, HBox buttonBox) {
        HBox root = new HBox(8, textBox, spacer, buttonBox);
        root.setAlignment(Pos.CENTER_LEFT);

        String normalStyle =
            """
            -fx-background-color: #f3f3f3;
            -fx-background-radius: 8;
            -fx-padding: 7;
            -fx-border-radius: 8;
            -fx-border-color: #e0e0e0;
            """;
        String hoverStyle =
            """
            -fx-background-color: #e8e8e8;
            -fx-background-radius: 8;
            -fx-padding: 7;
            -fx-border-radius: 8;
            -fx-border-color: #d0d0d0;
            """;
        root.setStyle(normalStyle);
        root.setOnMouseEntered(_ -> root.setStyle(hoverStyle));
        root.setOnMouseExited(_ -> root.setStyle(normalStyle));
        return root;
      }
    });
    Root.style(addEntryBtn, langBtn);
    addEntryBtn.setOnAction(_ -> prompt(new PasswordEntry("", "", ""), "add"));
    languageSwitcher.registerUiElements(addEntryBtn);

    langBtn.setText("EN");
    langBtn.setOnAction(_ -> {
      languageSwitcher.switchLanguage();
      langBtn.setText(languageSwitcher.isGerman() ? "EN" : "DE");
    });
  }

  private void setUpClipboardCopyHandler(String a, Label label, PasswordEntry item) {
    String labelText = a.equals("password") ? item.getPassword() : item.getUsername();
    String message = a.equals("password") ? "Password copied to clipboard!"
            : "Username copied to clipboard!";
    label.setOnMouseClicked(_ -> {
      Clipboard clipboard = Clipboard.getSystemClipboard();
      ClipboardContent content = new ClipboardContent();
      content.putString(labelText);
      clipboard.setContent(content);
      notifyUser(message);
    });
  }

  private void prompt(PasswordEntry item, String flag) {
    Dialog<PasswordEntry> dialog = new Dialog<>();
    String titleKey = flag.equals("add") ? "addPasswordTitle" : "editPasswordTitle";
    dialog.setTitle(languageSwitcher.getBundle().getString(titleKey));
    String headerKey = flag.equals("add") ? "addPasswordHeader" : "editPasswordHeader";
    dialog.setHeaderText(languageSwitcher.getBundle().getString(headerKey));

    Label topicLabel = new Label("Topic:");
    topicLabel.setId("topic");
    TextField topicField = new TextField(item.getTopic() != null ? item.getTopic() : "");
    Label usernameLabel = new Label("Username:");
    usernameLabel.setId("username");
    TextField usernameField = new TextField(item.getUsername() != null ? item.getUsername() : "");
    Label passwordLabel = new Label("Password:");
    passwordLabel.setId("password");
    PasswordField passwordField = new PasswordField();

    dialog.getDialogPane().setContent(new VBox(10, topicLabel, topicField,
            usernameLabel, usernameField, passwordLabel, passwordField));

    languageSwitcher.registerUiElements(topicLabel, usernameLabel, passwordLabel);

    String buttonTextKey = flag.equals("add") ? "addPassword" : "editPassword";
    ButtonType saveButtonType = new ButtonType(languageSwitcher.getBundle()
            .getString(buttonTextKey), ButtonBar.ButtonData.OK_DONE);
    ButtonType cancelButtonType = new ButtonType(languageSwitcher.getBundle()
            .getString("cancel"), ButtonBar.ButtonData.CANCEL_CLOSE);

    dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, cancelButtonType);

    dialog.setResultConverter(dialogButton -> {
      if (dialogButton == saveButtonType) {
        if (flag.equals("edit")) {
          passwordService.updatePassword(item.getId(), topicField.getText(),
                  usernameField.getText(), passwordField.getText());
        }
        if (flag.equals("add")) {
          passwordService.addPassword(topicField.getText(),
                  usernameField.getText(), passwordField.getText());
        }
      }
      return null;
    });
    dialog.showAndWait();
  }

  /**
   * Saves the current passwords to the file and notifies the user if saving fails.
   */
  public void save() {
    try {
      passwordService.savePasswords();
    } catch (IOException e) {
      Alert alert = new Alert(Alert.AlertType.ERROR,
              languageSwitcher.getBundle().getString("failedSave") + e.getMessage());
      alert.showAndWait();
    } catch (NoSuchPaddingException | NoSuchAlgorithmException e) {
      throw new RuntimeException(e);
    }
  }

  private void notifyUser(String message) {
    notificationLabel.setText(message);
    notificationLabel.setVisible(true);
    new Thread(() -> {
      try {
        Thread.sleep(2000);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
      notificationLabel.setVisible(false);
    }).start();
  }
}