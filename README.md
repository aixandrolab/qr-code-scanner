# QR Code Scanner <sup>v1.0.0</sup>

---

**A simple and fast QR code scanner application with orange-black theme, copy-to-clipboard functionality, and GitHub integration.**

**Designed for simplicity**: Scan QR codes instantly, copy results, and scan again - all in a beautiful dark-themed interface.

---

[![GitHub top language](https://img.shields.io/github/languages/top/aixandrolab/qr-code-scanner)](https://github.com/aixandrolab/qr-code-scanner)
[![GitHub license](https://img.shields.io/github/license/aixandrolab/qr-code-scanner)](https://github.com/aixandrolab/qr-code-scanner/blob/master/LICENSE)
[![GitHub release](https://img.shields.io/github/v/release/aixandrolab/qr-code-scanner)](https://github.com/aixandrolab/qr-code-scanner/releases)
[![GitHub stars](https://img.shields.io/github/stars/aixandrolab/qr-code-scanner?style=social)](https://github.com/aixandrolab/qr-code-scanner/stargazers)
[![Android](https://img.shields.io/badge/Android-7.0%2B-green.svg)](https://www.android.com/)

---

## ⚠️ Disclaimer

**By using this software, you agree to the full disclaimer terms.**

**Summary:** Software provided "AS IS" without warranty. You assume all risks. The author is not responsible for any data loss or damages arising from using this application.

**Full legal disclaimer:** See [DISCLAIMER.md](https://github.com/aixandrolab/qr-code-scanner/blob/master/DISCLAIMER.md)

---

## 📱 Screenshots

| Scanner Screen                                                                                               | Result Screen                                                                                              |
|--------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------|
| ![Scanner Screen](https://github.com/aixandrolab/qr-code-scanner/blob/master/data/images/scanner_screen.png) | ![Result Screen](https://github.com/aixandrolab/qr-code-scanner/blob/master/data/images/result_screen.png) |

---

## Core Features

- **QR Code Scanning** — Fast and accurate QR code detection
- **Camera Permission Handling** — Graceful permission requests with dedicated screen
- **Copy to Clipboard** — Tap on scanned result to copy text
- **Scan Again** — One-button return to scanner
- **GitHub Integration** — Quick access to repository
- **Orange-Black Theme** — Modern dark interface with orange accents
- **Portrait Mode Only** — Optimized for comfortable one-handed use

---

## Quick Start

### Prerequisites
- Android 7.0 (API level 24) or higher
- Camera (required for QR scanning)

### Installation

1. **Download the APK** from the [Releases](https://github.com/aixandrolab/qr-code-scanner/releases) page
2. **Enable "Unknown Sources"** in your Android settings (if needed)
3. **Install the APK** and open the app

### First Launch

1. **Grant Camera Permission** — Required for QR code scanning
2. **Point camera at any QR code**
3. **View result** and copy if needed

---

## User Guide

### Scanning a QR Code

1. Launch the app
2. Grant camera permission when prompted
3. Point your camera at any QR code
4. Result appears automatically

### Copying Result

- **Tap on the scanned text** to copy it to clipboard
- Toast notification confirms successful copy

### Scanning Another Code

- Tap the **"SCAN AGAIN"** button to return to scanner

### Opening GitHub Repository

- Tap the **"GitHub"** button to open the project repository

---

## Visual Interface

| Element        | Color                  |
|----------------|------------------------|
| Primary accent | Orange (#FF9800)       |
| Background     | Black (#000000)        |
| Text           | White (#FFFFFF)        |
| Buttons        | Orange with black text |

### Screens

| Screen                | Description                                      |
|-----------------------|--------------------------------------------------|
| **Permission Screen** | Requests camera access before scanner loads      |
| **Scanner Screen**    | QR code viewer with status text                  |
| **Result Screen**     | Displays scanned content with action buttons     |

---

## Permissions

| Permission          | Required For                 |
|---------------------|------------------------------|
| CAMERA              | QR code scanning             |

**Note:** Camera permission is mandatory for the app to function. Permission is requested before the scanner initializes to prevent crashes.

---

## Architecture

| Component           | Technology                       |
|---------------------|----------------------------------|
| Language            | Kotlin                           |
| UI                  | Material Design + XML            |
| QR Scanning         | ZXing Android Embedded (4.3.0)   |
| Barcode Library     | Google ZXing Core                |
| Minimum SDK         | 24 (Android 7.0 Nougat)          |
| Target SDK          | 36 (Android 15)                  |

### Dependencies

```kotlin
implementation("com.journeyapps:zxing-android-embedded:4.3.0")
```

---

## Development

### Build Requirements
- Android Studio Hedgehog | 2023.1.1 or higher
- JDK 11 or higher
- Android SDK with API 36

### Build from Source

```bash
# Clone the repository
git clone https://github.com/aixandrolab/qr-code-scanner.git

# Open in Android Studio
# Wait for Gradle sync to complete

# Build the APK
./gradlew assembleDebug
```

---

## Project Structure

```
app/
├── src/main/java/com/example/qr_code_scanner/
│   ├── PermissionActivity.kt    # Camera permission handling
│   ├── MainActivity.kt          # QR scanner logic
│   └── ResultActivity.kt        # Results display
├── src/main/res/
│   ├── layout/
│   │   ├── activity_permission.xml
│   │   ├── activity_main.xml
│   │   └── activity_result.xml
│   └── values/
│       ├── colors.xml           # Orange-black theme
│       └── themes.xml           # App theme
```

---

## License

BSD 3-Clause [License](LICENSE)

```
Copyright (©) 2026, Alexander Suvorov. All rights reserved.
```

## Author

Alexander Suvorov — [GitHub](https://github.com/aixandrolab)

## Support

- **Issues**: [GitHub Issues](https://github.com/aixandrolab/qr-code-scanner/issues)
- **Repository**: [qr-code-scanner](https://github.com/aixandrolab/qr-code-scanner)

---

**Made with ❤️ for simplicity and speed**