package projects.passwordmanager.data;

import java.security.SecureRandom;

/**
 * Password Object.
 */
public class Password {

  private final String content;

  /**
   * Constructor which generates random password.
   */
  public Password(int length, boolean withNumbers, boolean withSymbols) {
    this.content = generatePassword(length, withNumbers, withSymbols);
  }

  private String generatePassword(int length, boolean withNumbers, boolean withSymbols) {
    String letters = "abcdefghijklmnopqrstuvwxyz";
    String numbers = "1234567890";
    String symbols = "!§$%&/()=?+*~'#-_:.;;µ<>|€@^{[]}°";
    StringBuilder characterSet = new StringBuilder(letters);
    if (withNumbers) {
      characterSet.append(numbers);
    }
    if (withSymbols) {
      characterSet.append(symbols);
    }
    SecureRandom random = new SecureRandom();
    StringBuilder password = new StringBuilder();
    for (int i = 0; i < length; i++) {
      password.append(characterSet.charAt(random.nextInt(characterSet.length())));
    }
    return password.toString();
  }

  public String getPassword() {
    return content;
  }
}