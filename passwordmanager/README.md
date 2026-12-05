# 🔐 Password Manager

A simple desktop Password Manager built with JavaFX featuring password storage, a configurable password generator, 
and password strength evaluation with full i18n support (English & German).

---

##  Features

### 📋 Password Vault
- Store passwords in a local list
- Add new password entries
- Edit existing entries
- Delete passwords
- Toggle visibility of stored passwords
- Password Encryption using AES

---

### ⚙️ Password Generator
- Generate secure passwords instantly
- Configurable options:
    - Include numbers
    - Include symbols
    - Adjustable length slider
- One-click generation
- Copy passwords to clipboard with one click

---

### 📊 Password Strength Checker
- Real-time password strength evaluation
- Based on entropy calculation (character set + length)

---

## Important
You need to create an .env file in the root of the project with the following content:

```
SECRET_KEY=YOUR_KEY_FOR_THE_PASSWORD_MANAGER
```
Replace the placeholder with a good key. Do not add that to git, or you catch beef.
If you don't do the .env stuff, the app crashes.
It stores encrypted password entries in a local JSON file. If you delete it, good luck!