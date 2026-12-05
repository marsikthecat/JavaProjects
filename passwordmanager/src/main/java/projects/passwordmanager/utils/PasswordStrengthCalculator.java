package projects.passwordmanager.utils;

/**
 * Utils class for calculating the strength of the generated password.
 */
public class PasswordStrengthCalculator {

  /**
   * Calculates strength of password and return description of the strength.
   */
  public static String calculateStrength(String password) {
    int charsetSize = 0;
    if (password.matches(".*[a-z].*")) {
      charsetSize += 26;
    }
    if (password.matches(".*[A-Z].*")) {
      charsetSize += 26;
    }
    if (password.matches(".*\\d.*")) {
      charsetSize += 10;
    }
    if (password.matches(".*[^a-zA-Z0-9].*")) {
      charsetSize += 20;
    }
    if (charsetSize == 0) {
      return "weak_fucking";
    }
    double entropy = password.length() * (Math.log(charsetSize) / Math.log(2));
    if (entropy < 20) {
      return "weak_fucking";
    }
    if (entropy < 36) {
      return "weak_very";
    }
    if (entropy < 50) {
      return "weak";
    }
    if (entropy < 70) {
      return "ok";
    }
    if (entropy < 100) {
      return "strong";
    }
    if (entropy < 150) {
      return "strong_very";
    }
    if (entropy < 250) {
      return "strong_extreme";
    }
    return "apocalyptic";
  }
}