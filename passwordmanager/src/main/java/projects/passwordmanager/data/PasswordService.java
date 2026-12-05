package projects.passwordmanager.data;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import io.github.cdimascio.dotenv.Dotenv;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;
import projects.passwordmanager.callback.PasswordServiceCallback;

/**
 * PasswordListService is a class that manages password entries.
 * It allows adding, retrieving, updating, and removing passwords,
 */
public class PasswordService {

  private HashMap<UUID, PasswordEntry> passwords;
  private final List<PasswordServiceCallback> callback;
  private static final Dotenv dotenv = Dotenv.load();
  private static final String KEY = dotenv.get("SECRET_KEY");
  private final Gson gson = new Gson();

  /**
   * Constructs a PasswordService instance.
   */
  public PasswordService() {
    this.passwords = new HashMap<>();
    this.callback = new ArrayList<>();
  }

  /**
   * Adds a new password entry.
   */
  public void addPassword(String topic, String username, String password) {
    if (topic == null || password == null || username == null) {
      throw new IllegalArgumentException("Topic, username, and password cannot be null");
    }
    PasswordEntry entry = new PasswordEntry(topic, username, password);
    passwords.put(entry.getId(), entry);
    notifyCallback((callback) -> callback.onPasswordEntryAdded(getAllPasswords()));
  }

  /**
   * Retrieves a password entry by its ID.
   */
  public PasswordEntry getPassword(UUID id) {
    if (id == null) {
      throw new IllegalArgumentException("ID cannot be null");
    }
    if (!passwords.containsKey(id)) {
      throw new IllegalArgumentException("No password entry found for the given ID");
    }
    return passwords.get(id);
  }

  /**
   * Removes a password entry by its ID.
   */
  public void removePassword(UUID id) {
    passwords.remove(id);
    notifyCallback((callback) -> callback.onPasswordEntryAdded(getAllPasswords()));
  }

  /**
   * Retrieves all password entries.
   */
  public HashMap<UUID, PasswordEntry> getAllPasswords() {
    return new HashMap<>(passwords);
  }

  /**
   * Updates an existing password entry.
   */
  public void updatePassword(UUID id, String topic, String username, String password) {
    if (id == null || username == null || password == null) {
      throw new IllegalArgumentException("ID, username, and password cannot be null");
    }
    PasswordEntry entry = getPassword(id);
    entry.setUsername(username);
    entry.setPassword(password);
    entry.setTopic(topic);
    notifyCallback((callback) -> callback.onPasswordEntryAdded(getAllPasswords()));
  }

  /**
   * Adds a callback to be notified of password entry changes.
   */
  public void addCallback(PasswordServiceCallback callback) {
    if (callback == null) {
      throw new IllegalArgumentException("Callback cannot be null");
    }
    this.callback.add(callback);
  }

  /**
   * Notifies all registered callbacks with the provided action.
   */
  private void notifyCallback(Consumer<PasswordServiceCallback> action) {
    for (PasswordServiceCallback cb : callback) {
      action.accept(cb);
    }
  }

  /**
   * Saves all passwords to a file.
   * The passwords are encrypted using AES before saving.
   */
  public void savePasswords() throws IOException, NoSuchPaddingException, NoSuchAlgorithmException {
    passwords.forEach((_, entry) -> entry.setPassword(encryptPassword(entry.getPassword())));
    try (BufferedWriter writer = new BufferedWriter(new FileWriter("data.json"))) {
      gson.toJson(passwords, writer);
    } catch (IOException e) {
      System.err.println(e.getMessage());
    }
  }

  /**
   * Loads passwords from a file.
   * The passwords are decrypted using AES after loading.
   */
  public void load() throws IOException, ClassNotFoundException {
    Path path = Path.of("data.json");
    if (!Files.exists(path)) {
      try {
        Files.createFile(path);
        return;
      } catch (IOException e) {
        System.err.println(e.getMessage());
        return;
      }
    }
    try (BufferedReader reader = new BufferedReader(new FileReader("data.json"))) {
      Type type = new TypeToken<Map<UUID, PasswordEntry>>(){}.getType();
      passwords = gson.fromJson(reader, type);
      if (passwords == null) {
        passwords = new HashMap<>();
      }
      passwords.forEach((_, entry) -> entry.setPassword(decryptPassword(entry.getPassword())));
      notifyCallback((callback) -> callback.onPasswordEntryAdded(getAllPasswords()));
    } catch (IOException e) {
      System.err.println(e.getMessage());
    }
  }

  private String decryptPassword(String encryptedPassword) {
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] decryptedKey = digest.digest(KEY.getBytes(StandardCharsets.UTF_8));
      SecretKeySpec key = new SecretKeySpec(decryptedKey, "AES");
      Cipher cipher = Cipher.getInstance("AES");
      cipher.init(Cipher.DECRYPT_MODE, key);
      byte[] dec = Base64.getDecoder().decode(encryptedPassword);
      return new String(cipher.doFinal(dec));
    } catch (IllegalBlockSizeException | BadPaddingException | InvalidKeyException
              | NoSuchAlgorithmException | NoSuchPaddingException e) {
      throw new RuntimeException(e);
    }
  }

  private String encryptPassword(String password) {
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] decryptedKey = digest.digest(KEY.getBytes(StandardCharsets.UTF_8));
      SecretKeySpec key = new SecretKeySpec(decryptedKey, "AES");
      Cipher cipher = Cipher.getInstance("AES");
      cipher.init(Cipher.ENCRYPT_MODE, key);
      byte[] enc = cipher.doFinal(password.getBytes());
      return Base64.getEncoder().encodeToString(enc);
    } catch (IllegalBlockSizeException | BadPaddingException | InvalidKeyException
              | NoSuchAlgorithmException | NoSuchPaddingException e) {
      throw new RuntimeException(e);
    }
  }
}