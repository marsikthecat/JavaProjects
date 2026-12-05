package projects.passwordmanager.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import projects.passwordmanager.Root;
import projects.passwordmanager.data.Password;
import projects.passwordmanager.utils.LanguageSwitcher;
import projects.passwordmanager.utils.PasswordStrengthCalculator;

/**
 * Content for the Password Generator Tab.
 * Contains a slider for the password length, checkboxes for including numbers and symbols,
 */
public class PasswordGenerator extends VBox {

  private final LanguageSwitcher languageSwitcher;

  /**
   * Sets up the content.
   */
  public PasswordGenerator(LanguageSwitcher languageSwitcher) {
    this.languageSwitcher = languageSwitcher;
    Slider lengthSlider = new Slider(0, 50, 20);
    lengthSlider.setShowTickLabels(true);
    lengthSlider.setShowTickMarks(true);
    lengthSlider.setMajorTickUnit(10);
    lengthSlider.setMinorTickCount(5);
    lengthSlider.setBlockIncrement(1);

    Label lengthLabel = new Label();
    lengthLabel.setId("passwordLength");

    Label chosenLength = new Label();
    chosenLength.setText(": " + (int) lengthSlider.getValue());
    lengthSlider.valueProperty().addListener((_, _, newValue)
            -> chosenLength.setText(": " + newValue.intValue()));

    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    CheckBox num = new CheckBox();
    num.setId("withNumbers");
    CheckBox symbol = new CheckBox();
    symbol.setId("withSymbols");

    Button btn = new Button();
    btn.setId("generatePassword");

    TextField field = new TextField();
    Label strengthLabel = new Label();
    strengthLabel.setId("passwordStrength");

    btn.setOnAction(_ -> generatePassword(field, (int) lengthSlider.getValue(),
            num.isSelected(), symbol.isSelected(), strengthLabel));

    Button copyBtn = new Button();
    copyBtn.setId("copyPassword");
    Root.style(btn, copyBtn);

    Label l = new Label();
    l.setId("copied");
    l.setVisible(false);
    copyBtn.setOnAction(_ -> copyPassword(field, l));

    btn.setOnMouseClicked(_ -> {
      if (l.isVisible()) {
        l.setVisible(false);
      }
    });

    HBox btnBox = new HBox(5);
    btnBox.setPadding(new Insets(5, 0, 0, 0));
    btnBox.setAlignment(Pos.CENTER);
    btnBox.getChildren().addAll(btn, copyBtn);

    getChildren().addAll(lengthSlider, new HBox(lengthLabel, chosenLength),
           num, symbol, field, strengthLabel, btnBox, new HBox(l, spacer));
    languageSwitcher.registerUiElements(num, symbol, btn, copyBtn, l, strengthLabel, lengthLabel);
    setPadding(new Insets(10));
    setSpacing(10);
  }

  private void generatePassword(TextField field, int l, boolean z, boolean s,
                                Label strength) {
    Password password = new Password(l, z, s);
    String passwordString = password.getPassword();
    field.setText(passwordString);

    String strengthDescription = PasswordStrengthCalculator.calculateStrength(passwordString);
    strength.setText(languageSwitcher.getBundle().getString("passwordStrength")
            + " " + languageSwitcher.getBundle().getString(strengthDescription));
    languageSwitcher.setPasswordStrengthTextKey(strengthDescription);
  }

  private void copyPassword(TextField f, Label l) {
    final Clipboard clipboard = Clipboard.getSystemClipboard();
    final ClipboardContent content = new ClipboardContent();
    content.putString(f.getText());
    clipboard.setContent(content);
    l.setVisible(true);
  }
}