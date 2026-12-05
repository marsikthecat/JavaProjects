package projects.passwordmanager.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;

/**
 * Util Class for i18n support.
 */
public class LanguageSwitcher {

  private final List<Node> elements = new ArrayList<>();
  private final List<Tab> tabs = new ArrayList<>();
  private final Locale[] locale = { Locale.GERMANY, Locale.US };
  private int index = 0;
  private ResourceBundle bundle = ResourceBundle.getBundle("bundles", locale[index]);
  private static final LanguageSwitcher myself = new LanguageSwitcher();
  private String passwordStrengthTextKey = "";

  /**
   * No instantiation.
   */
  private LanguageSwitcher() {}

  public static LanguageSwitcher getInstance() {
    return myself;
  }

  /**
   * Registers the UI elements that should support translation.
   */
  public void registerUiElements(Node... nodes) {
    Collections.addAll(elements, nodes);
    applyLanguage();
  }

  /**
   * Registers Tabs that should support translation.
   */
  public void registerTabs(Tab... tabs) {
    Collections.addAll(this.tabs, tabs);
    applyLanguageToTab();
  }

  /**
   * Iterates through all nodes and applies the language.
   */
  public void applyLanguage() {
    for (Node node : elements) {
      if (node instanceof Label labelToChange) {
        if (labelToChange.getId().equals("passwordStrength")
                && !passwordStrengthTextKey.isEmpty()) {
          labelToChange.setText(bundle.getString(labelToChange.getId())
                  + " " + bundle.getString(passwordStrengthTextKey));
        } else {
          labelToChange.setText(bundle.getString(labelToChange.getId()));
        }
      } else if (node instanceof Button buttonToChange) {
        buttonToChange.setText(bundle.getString(buttonToChange.getId()));
      } else if (node instanceof CheckBox checkBoxToChange) {
        checkBoxToChange.setText(bundle.getString(checkBoxToChange.getId()));
      }
    }
  }

  /**
   * Iterates through all Tabs and applies the language.
   */
  public void applyLanguageToTab() {
    for (Tab tab : tabs) {
      tab.setGraphic(new Label(bundle.getString(tab.getId())));
    }
  }

  /**
   * Switches the language and applies it to the UI components.
   */
  public void switchLanguage() {
    this.bundle = ResourceBundle.getBundle("bundles", locale[index = 1 - index]);
    applyLanguage();
    applyLanguageToTab();
  }

  public boolean isGerman() {
    return index == 0;
  }

  public ResourceBundle getBundle() {
    return bundle;
  }

  public void setPasswordStrengthTextKey(String key) {
    this.passwordStrengthTextKey = key;
  }
}