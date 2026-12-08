# QR Code Scanner <sup>v2.0.1</sup>

---

**A simple and fast QR code scanner application with an orange-black theme, local history storage, drag-and-drop reordering, and detailed QR management.**

**Designed for simplicity**: scan QR codes instantly, save them to local history, rename, reorder, open links, download QR images to the gallery, and scan again — all in a clean dark-themed interface.

---

[![GitHub top language](https://img.shields.io/github/languages/top/aixandrolab/qr-code-scanner)](https://github.com/aixandrolab/qr-code-scanner)
[![GitHub license](https://img.shields.io/github/license/aixandrolab/qr-code-scanner)](https://github.com/aixandrolab/qr-code-scanner/blob/master/LICENSE)
[![GitHub release](https://img.shields.io/github/v/release/aixandrolab/qr-code-scanner)](https://github.com/aixandrolab/qr-code-scanner/releases)
[![GitHub stars](https://img.shields.io/github/stars/aixandrolab/qr-code-scanner?style=social)](https://github.com/aixandrolab/qr-code-scanner/stargazers)
[![Android](https://img.shields.io/badge/Android-7.0%2B-green.svg)](https://www.android.com/)

---

## Disclaimer

**By using this software, you agree to the full disclaimer terms.**

**Summary:** Software provided "AS IS" without warranty. You assume all risks. The author is not responsible for any data loss or damages arising from using this application.

**Full legal disclaimer:** See [DISCLAIMER.md](https://github.com/aixandrolab/qr-code-scanner/blob/master/DISCLAIMER.md)

---

## Screenshots

| History Screen                                                                                               | Detail Screen                                                                                              | Result Screen                                                                                              |
|--------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------|
| ![History Screen](https://github.com/aixandrolab/qr-code-scanner/blob/master/data/images/history_screen.jpg) | ![Detail Screen](https://github.com/aixandrolab/qr-code-scanner/blob/master/data/images/detail_screen.jpg) | ![Result Screen](https://github.com/aixandrolab/qr-code-scanner/blob/master/data/images/result_screen.jpg) |

---

## Core Features

- **QR Code Scanning** — Fast and accurate QR code detection
- **Local History** — Every saved QR code is stored in `Documents/qr-code-scanner/history.json`
- **Persistent Across Reinstalls** — History survives app reinstallation
- **Drag & Drop Reordering** — Drag the orange handle to reorder entries
- **Swipe Actions** — Swipe left to delete (with confirmation), swipe right to open links
- **Detailed View** — View full content, generated QR image, rename, delete, download
- **Custom Names** — Assign up to 255 characters per QR code with a live character counter
- **Download to Gallery** — Save any QR code as a PNG image to the gallery
- **Open Links** — One-tap opening for URL-based QR codes
- **Copy to Clipboard** — Tap on scanned result to copy text
- **About & Help Screens** — Accessible from the top menu
- **Legal Disclaimer** — Shown once on first launch
- **Camera Permission Handling** — Graceful permission requests with a dedicated screen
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

1. **Read and accept the Legal Disclaimer**
2. **Grant Camera and Storage permissions**
3. **Tap the + button** to open the scanner and start scanning

---

## User Guide

### Scanning a QR Code

1. Tap the **+** button on the History screen
2. Point your camera at any QR code
3. The result appears automatically on the Result screen

### Saving to History

- On the Result screen, tap **Save to History**
- Optionally enter a custom name (up to 255 characters). If left empty, the QR content will be used
- The save button is disabled after saving to prevent duplicates

### Managing History

- **Tap a card** or the **info icon** to open the detailed view
- **Drag** the orange handle on the left to reorder entries
- **Swipe left** to delete (confirmation required)
- **Swipe right** to open a link (only for URL QR codes)

### Detail Screen

- View the full QR content in a highlighted block
- See the regenerated QR image
- **Open Link** — if the content is a URL
- **Download QR Code** — saves a PNG copy to the gallery (`Pictures/QR Code Scanner`)
- **Rename** — assign a custom name up to 255 characters
- **Delete from History** — removes the entry with confirmation

### Menu

- Tap the menu icon in the top-right corner
- **About** — app information, version, repository and latest release links
- **Help** — usage guide and storage information

---

## Visual Interface

| Element        | Color                  |
|----------------|------------------------|
| Primary accent | Orange (#FF9800)       |
| Background     | Black (#000000)        |
| Text           | White (#FFFFFF)        |
| Buttons        | Orange with black text |
| Header         | Orange with black text |

### Screens

| Screen                 | Description                                              |
|------------------------|----------------------------------------------------------|
| **Disclaimer Screen**  | Shown once on first launch, requires acceptance          |
| **Permission Screen**  | Requests camera access before the scanner loads          |
| **History Screen**     | List of saved QR codes with count, drag & drop, swipes   |
| **Scanner Screen**     | QR code viewer with status text                          |
| **Result Screen**      | Displays scanned content with action buttons             |
| **Detail Screen**      | Full QR details with rename, delete, download, open link |
| **About Screen**       | App information, version, repository and releases        |
| **Help Screen**        | Usage guide and storage information                      |

---

## Permissions

| Permission              | Required For                                   |
|-------------------------|------------------------------------------------|
| CAMERA                  | QR code scanning                               |
| WRITE_EXTERNAL_STORAGE  | History storage on Android 9 and below         |
| READ_EXTERNAL_STORAGE   | Reading history on Android 10–12               |
| MANAGE_EXTERNAL_STORAGE | Direct file access in Documents on Android 11+ |

**Note:** Camera permission is mandatory for the app to function. Storage access is required to read and write the history file in `Documents/qr-code-scanner`. The app never sends data off the device.

---

## Architecture

| Component           | Technology                       |
|---------------------|----------------------------------|
| Language            | Kotlin                           |
| UI                  | Material Design + XML            |
| QR Scanning         | ZXing Android Embedded (4.3.0)   |
| Barcode Library     | Google ZXing Core                |
| JSON                | Gson (2.10.1)                    |
| Lists               | RecyclerView (1.3.2)             |
| Minimum SDK         | 24 (Android 7.0 Nougat)          |
| Target SDK          | 36 (Android 15)                  |

### Dependencies

```kotlin
implementation("com.journeyapps:zxing-android-embedded:4.3.0")
implementation("com.google.code.gson:gson:2.10.1")
implementation("androidx.recyclerview:recyclerview:1.3.2")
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
│   ├── DisclaimerActivity.kt      # First-launch legal disclaimer
│   ├── PermissionActivity.kt      # Camera permission handling
│   ├── HistoryActivity.kt         # History list with drag & drop, swipes
│   ├── HistoryAdapter.kt          # RecyclerView adapter for history
│   ├── MainActivity.kt            # QR scanner logic
│   ├── ResultActivity.kt          # Scan result display
│   ├── QrDetailActivity.kt        # Detailed QR view and actions
│   ├── QrHistoryManager.kt        # JSON storage in Documents/qr-code-scanner
│   ├── QrHistoryEntry.kt          # History entry data model
│   ├── NameLimitHelper.kt         # Interactive 255-character limit
│   ├── SnackBarHelper.kt          # Unified snackbar helper
│   ├── AboutActivity.kt           # About screen
│   └── HelpActivity.kt            # Help screen
├── src/main/res/
│   ├── layout/
│   │   ├── activity_disclaimer.xml
│   │   ├── activity_permissions.xml
│   │   ├── activity_history.xml
│   │   ├── activity_main.xml
│   │   ├── activity_result.xml
│   │   ├── activity_qr_detail.xml
│   │   ├── activity_about.xml
│   │   ├── activity_help.xml
│   │   ├── item_history_entry.xml
│   │   ├── dialog_delete.xml
│   │   ├── dialog_rename.xml
│   │   └── dialog_save_name.xml
│   ├── raw/
│   │   └── disclaimer.txt         # Full disclaimer text
│   └── values/
│       ├── colors.xml             # Orange-black theme
│       ├── strings.xml            # All UI strings
│       └── themes.xml             # App theme
```

---

## Storage Layout

All application data is stored in the public Documents folder and survives app reinstallation:

```
Documents/qr-code-scanner/
├── history.json     # All saved QR codes
└── order.json       # Custom ordering of history entries
```

Downloaded QR images are saved to the gallery:

```
Pictures/QR Code Scanner/
└── QR_<timestamp>.png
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

**Made with care for simplicity and speed**