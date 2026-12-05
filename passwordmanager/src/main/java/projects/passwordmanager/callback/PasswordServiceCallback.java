package projects.passwordmanager.callback;

import java.util.HashMap;
import java.util.UUID;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import projects.passwordmanager.data.PasswordEntry;
import projects.passwordmanager.data.PasswordService;

/**
 * Callback class for managing password entries in the Password Manager.
 * It provides an observable list of password entries and updates it.
 */
public record PasswordServiceCallback(ObservableList<PasswordEntry> passwordEntries) {

  /**
   * Constructs a PasswordServiceCallback with the given PasswordService instance.
   */
  public PasswordServiceCallback(PasswordService passwordEntries) {
    this(FXCollections.observableArrayList(passwordEntries.getAllPasswords().values()));
  }

  /**
   * Updates the observable list of password entries with new entries.
   */
  public void onPasswordEntryAdded(HashMap<UUID, PasswordEntry> newEntries) {
    passwordEntries.setAll(newEntries.values());
  }
}