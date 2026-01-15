# 🔐 RSA Cipher App
RSA Cipher App is an Android application designed to encrypt and decrypt messages using RSA public-key cryptography.
This project was developed as a **semester academic project**, focusing on **secure communication, cryptography concepts, and clean Android development practices**.

---

## ✨ Features
- 🔑 RSA key pair generation (2048 bits)
- 🔒 Message encryption using the recipient’s **public key**
- 🔓 Message decryption using the **private key**
- 📋 Copy, paste and share encrypted data
- 🧠 **RAM-only storage** (no persistence, no database, no backend)
- 🎨 Material 3 user interface
- 🚀 Android 12+ Splash Screen
- 📱 Designed for real device-to-device simulation
  
## 🧪 Demo Scenario (Two Devices)

1. **Receiver (Bob)** generates an RSA key pair on his device  
2. Bob shares his **public key** with the sender  
3. **Sender (Alice)** encrypts a message using Bob’s public key  
4. Alice sends the encrypted message  
5. Bob decrypts it using his **private key**

➡️ Only the receiver can decrypt the message.


## 🛠 Tech Stack

- **Language**: Kotlin  
- **IDE**: Android Studio  
- **UI**: Material 3  
- **Cryptography**: RSA (2048 bits)  
- **Encoding**: Base64  
- **Storage**: RAM-only (ephemeral)  
- **Backend**: None  


## 🔐 Security Notes

- Private keys are never shared
- No data is stored on disk
- Closing the application clears all cryptographic keys
- The application is intended for educational and demonstration purposes


## ▶️ How to Run

1. Clone the repository:
   ```bash
   git clone https://github.com/Y-Hattab/RsaCipherApp.git
2.Open the project in Android Studio

3.Sync Gradle files

4.Run the application on a physical device or emulator (Android 8+)


## 📂 Project Structure
```
app/
├── activities/ # Application screens
├── crypto/ # RSA cryptographic logic
├── utils/ # Utility classes
└── res/ # Layouts, themes and resources
```
 
## 🎓 Academic Context

This project demonstrates:
- Asymmetric cryptography (RSA)
- Secure message exchange
- Android UI/UX best practices
- Version control using Git and GitHub


## 📌 Possible Improvements

- Hybrid encryption (AES + RSA)
- QR code based public key exchange
- Digital signatures
- Encrypted file sharing

## 👨‍🎓 Author

Y. Hattab  
Semester Project – Secure Mobile Application
