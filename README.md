# Android BLE Logitech Mouse Scanner

An Android application designed to discover, connect to, and monitor Logitech Bluetooth Low Energy (BLE) mice, with a focus on Pebble series devices.

## 📱 App Screenshots

<div align="center">
  <img src="Screenshots/screenshot-1780997933529.png" width="200" alt="Scanner Screen 1" />
  <img src="Screenshots/screenshot-1780997960768.png" width="200" alt="Scanner Screen 2" />
  <img src="Screenshots/screenshot-1780997966550.png" width="200" alt="Scanner Screen 3" />
  <img src="Screenshots/screenshot-1780997994461.png" width="200" alt="Scanner Screen 4" />
</div>

## ✨ Features

- **Advanced BLE Scanning:** Specifically filtered to discover Logitech peripherals using Manufacturer ID (`0x046D`) and HID Service UUIDs.
- **Auto-Discovery:** Real-time scanning with RSSI (Signal Strength) monitoring.
- **Pebble Support:** Specialized logic to identify and prioritize Logitech Pebble series mice.
- **Battery Monitoring:** Connects to the standard Battery Service (`0x180F`) to read and display the current battery percentage.
- **Manufacturer Data Parsing:** Extracts and displays raw manufacturer-specific data for technical analysis.
- **Modern UI:** Built entirely with Jetpack Compose featuring Material 3 design, including dynamic status indicators for Bluetooth and Location services.

## 🛠 Tech Stack

- **Language:** [Kotlin](https://kotlinlang.org/)
- **UI Framework:** [Jetpack Compose](https://developer.android.com/jetpack/compose) (Material 3)
- **Dependency Injection:** [Hilt](https://dagger.dev/hilt/)
- **Architecture:** MVVM (Model-View-ViewModel)
- **Asynchronous Programming:** Kotlin Coroutines & Flow
- **Bluetooth:** Android Bluetooth LE API

## 🏗 Architecture

The project follows clean architecture principles:
- **Presentation:** Compose UI and Hilt-powered ViewModels.
- **Domain:** Business logic, repository interfaces, and data models.
- **Data:** Implementation of repositories handling BLE scanning and GATT communication.

## 🚀 Getting Started

### Prerequisites
- Android device running **Android 8.0 (API 26)** or higher.
- Bluetooth and Location permissions (handled within the app).
- A Logitech BLE-compatible mouse (e.g., Logitech Pebble M350/i345).

### Installation
1. Clone the repository:
   ```bash
   git clone https://github.com/mukesh-ms/AndroidBLELogitechMouse.git
   ```
2. Open in **Android Studio Ladybug** or newer.
3. Sync Gradle and run on a physical device (BLE scanning does not work on emulators).

## 💡 Usage Tip
To find your Logitech Pebble mouse, ensure it is in **pairing mode** (the LED on the bottom should be blinking rapidly) before starting the discovery in the app.

---
*Created for educational purposes and peripheral experimentation.*
