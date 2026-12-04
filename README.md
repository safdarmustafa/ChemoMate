# ChemoMate - AI-Powered Cancer Care Companion

An Android application designed to support cancer patients throughout their treatment journey. ChemoMate leverages AI to help patients understand medical reports, track symptoms, manage treatment timelines, and access reliable health information — all in one place.

## Features

- **AI Report Scanner** — Upload medical reports (images, PDFs) and get plain-language explanations powered by Google Gemini AI and ML Kit OCR
- **AI Health Chat** — Conversational AI companion for questions about treatment, side effects, nutrition, and wellness
- **Symptom Tracker** — Log daily symptoms, pain levels, and mood with visual history
- **Treatment Timeline** — Track upcoming appointments, chemotherapy cycles, and milestones
- **Cost Tracker** — Monitor treatment-related expenses by category (medication, consultation, travel, tests)
- **My Journey Journal** — Write about experiences, feelings, and milestones with mood tracking
- **Hospital Finder** — Find nearby cancer hospitals via Google Maps integration
- **Emergency SOS** — One-tap emergency call access
- **Daily Tips** — Rotating evidence-based cancer care tips

## Architecture

Built with **Clean Architecture** (3-layer) and **MVVM** pattern:

```
UI Layer          → Jetpack Compose screens + ViewModels
Domain Layer      → Use cases, repository interfaces, models
Data Layer        → Firebase, Retrofit, ML Kit implementations
```

### Tech Stack

| Category | Technology |
|----------|-----------|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM, Clean Architecture |
| DI | Hilt |
| Backend | Firebase Auth, Cloud Firestore |
| AI/ML | Google Gemini API, ML Kit OCR |
| Networking | Retrofit, OkHttp |
| Image Loading | Coil |
| Navigation | Compose Navigation with bottom tabs |
| Auth | Firebase Auth (Email/Password + Google Sign-In via Credential Manager) |

## Project Structure

```
app/src/main/java/com/chemomate/app/
├── data/
│   ├── remote/          # Gemini API service, Firestore data source
│   └── repository/      # Repository implementations
├── di/                  # Hilt dependency injection modules
├── domain/
│   ├── model/           # Data models (Patient, Report, Symptom, etc.)
│   └── repository/      # Repository interfaces
├── ui/
│   ├── components/      # Reusable composables
│   ├── navigation/      # NavGraph, BottomNavItem, MainScaffold
│   ├── screens/         # Feature screens (auth, home, chat, report, etc.)
│   └── theme/           # Material 3 theming (Rose/Plum/Amber palette)
└── util/                # Utilities (PDF extractor, daily tips, intents)
```

## Setup

1. Clone the repository
2. Create `app/google-services.json` from your Firebase project
3. Add your API keys to `local.properties`:
   ```properties
   GEMINI_API_KEY=your_gemini_api_key
   GOOGLE_WEB_CLIENT_ID=your_google_web_client_id
   ```
4. Open in Android Studio and sync Gradle
5. Build and run on a device or emulator (minSdk 26)

## Requirements

- Android Studio Ladybug or later
- JDK 17
- Android SDK 35
- A Firebase project with Auth and Firestore enabled
- A Google Gemini API key

## Design

The app uses a custom **Rose / Plum / Amber** color palette inspired by cancer awareness colors, with gradient cards, animated interactions, and a warm, supportive visual language throughout.

## License

This project was developed as part of a Master's application portfolio.
