package projects.passwordmanager.data;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

/**
 * Represents a password entry in the Password Manager application.
 * Each entry contains a unique ID, topic, username, and password.
 */
public class PasswordEntry implements Serializable {

  @Serial
  private static final long serialVersionUID = 1L;
  private final UUID id;
  private String topic;
  private String username;
  private String password;

  /**
   * Constructs a new PasswordEntry with a unique ID and specified topic, username, and password.
   */
  public PasswordEntry(String topic, String username, String password) {
    this.id = UUID.randomUUID();
    this.topic = topic;
    this.username = username;
    this.password = password;
  }

  public String getTopic() {
    return topic;
  }

  public String getUsername() {
    return username;
  }

  public String getPassword() {
    return password;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public void setPassword(String password) {
    this.password = password;
  }

  public void setTopic(String topic) {
    this.topic = topic;
  }

  public UUID getId() {
    return id;
  }
}