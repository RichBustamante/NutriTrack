# NutriTrack 🥗

Android food tracking app that helps you monitor your daily nutrition with barcode scanning and detailed stats.

## Features

- 📷 **Barcode Scanner** – Scan food product barcodes to auto-fill nutrition info (via Open Food Facts API)
- ✍️ **Manual Entry** – Search for food items and input custom mass/serving size
- 📊 **Daily & Range Stats** – View calories, protein, fats, carbs, fiber, and more for any day or date range
- 🗓️ **Food Log** – Browse and delete past entries organized by date
- 💾 **Local Storage** – All data stored on-device with Room database (no account needed)

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean Architecture |
| Database | Room (SQLite) |
| DI | Hilt |
| Barcode Scanning | ML Kit Barcode Scanning |
| Networking | Retrofit + OkHttp |
| Nutrition API | Open Food Facts |
| Charts | Vico Charts |
| Navigation | Jetpack Navigation Compose |

## Project Structure

```
app/src/main/java/com/nutritrack/
├── data/
│   ├── local/          # Room database, DAOs, entities
│   ├── remote/         # Retrofit API, DTOs
│   └── repository/     # Repository implementations
├── domain/
│   ├── model/          # Domain models
│   ├── repository/     # Repository interfaces
│   └── usecase/        # Business logic use cases
├── presentation/
│   ├── scanner/        # Barcode scanner screen
│   ├── search/         # Food search screen
│   ├── log/            # Food log screen
│   ├── stats/          # Nutrition stats screen
│   └── components/     # Shared UI components
└── di/                 # Hilt dependency injection modules
```

## Getting Started

### Prerequisites
- Android Studio Hedgehog or newer
- Android SDK 26+
- JDK 17

### Setup

1. Clone the repository:
   ```bash
   git clone https://github.com/RichBustamante/NutriTrack.git
   ```

2. Open in Android Studio

3. Sync Gradle and run on an emulator or physical device (API 26+)

> **No API keys required** – the app uses the free, open [Open Food Facts API](https://world.openfoodfacts.org/data).

## Architecture Overview

```
UI (Compose) → ViewModel → UseCase → Repository → [Room / Retrofit]
```

- **Presentation layer** handles UI state via `StateFlow`
- **Domain layer** contains pure Kotlin business logic and use cases
- **Data layer** abstracts Room and network sources behind repository interfaces

## Screens

| Screen | Description |
|---|---|
| Home / Log | Daily food log with totals; tap to delete entries |
| Scanner | Camera-based barcode scanner |
| Search | Search food by name or barcode string; set mass/serving |
| Stats | Bar/line charts for calories, macros over selected date range |

## Contributing

Pull requests welcome! Please open an issue first for major changes.

## License

MIT License – see [LICENSE](LICENSE) for details.
