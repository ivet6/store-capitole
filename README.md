# Store Mango

A modern Android shopping application built with **Kotlin** and **Jetpack Compose**, following Clean Architecture principles and MVVM.

Store Mango provides a simple shopping experience where users can browse products, view product details, manage their favorites and access their profile.

## Features

- **Product listing:** Browse products retrieved from a remote API.
- **Product details:** View product images, descriptions, prices and ratings.
- **Favorites:** Add and remove products from favorites.
- **Local persistence:** Favorites are stored locally and remain available after restarting the application.
- **Search:** Filter products by title.
- **User profile:** View user profile information.
- **Dark mode:** Supports light and dark themes.
- **Navigation:** Navigate between the main application sections.

## Tech Stack

| Technology | Purpose |
|---|---|
| Kotlin | Programming language |
| Jetpack Compose | Declarative UI |
| Material 3 | UI components and theming |
| Coroutines | Asynchronous programming |
| StateFlow | Reactive UI state management |
| Retrofit | HTTP networking |
| OkHttp | HTTP client |
| Kotlin Serialization | JSON serialization |
| DataStore Preferences | Local data persistence |
| Navigation Compose | App navigation |
| Coil | Image loading |
| Gradle | Build system |

## Architecture

The project follows **Clean Architecture** principles combined with the MVVM presentation pattern.

The codebase is organized into three main layers:

- **Data:** Handles remote and local data sources, DTOs, mappers and repository implementations.
- **Domain:** Contains business models, repository contracts and use cases.
- **Presentation:** Contains ViewModels, UI state and Jetpack Compose screens.

Dependencies are managed through a manual dependency injection approach using `AppContainer`.

### Project Structure

```text
com.ivetdev.store_mango/
│
├── core/
│   ├── datastore/
│   ├── di/
│   └── network/
│
├── feature/
│   ├── navigation/
│   ├── products/
│   │   ├── data/
│   │   │   ├── local/
│   │   │   ├── mapper/
│   │   │   ├── remote/
│   │   │   └── repository/
│   │   ├── domain/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   └── usecase/
│   │   └── presentation/
│   │
│   └── profile/
│       ├── data/
│       ├── domain/
│       └── presentation/
│
└── ui/
    ├── components/
    └── theme/
```

## Data Sources

The application uses [Fake Store API](https://fakestoreapi.com/) to retrieve product and user information.

- Remote data is accessed through Retrofit.
- API responses are mapped into domain models.
- Favorite product IDs are stored locally using DataStore Preferences.

## Getting Started

### Requirements

- Android Studio
- JDK compatible with the project's Gradle configuration
- Android SDK 37
- Minimum Android version: Android 8.0 (API 26)

### Installation

1. Clone the repository:

```bash
git clone https://github.com/ivet6/store-mango.git
```

2. Open the project in Android Studio.

3. Allow Gradle to synchronize the project.

4. Select an emulator or connect an Android device.

5. Run the application using Android Studio.

## Testing

Run unit tests:

```bash
./gradlew test
```

Run Android instrumentation tests:

```bash
./gradlew connectedAndroidTest
```

Build the debug APK:

```bash
./gradlew assembleDebug
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

## Design Principles

The project aims to maintain:

- Separation of concerns.
- Single responsibility.
- Dependency inversion.
- Reusable UI components.
- Reactive state management.
- Testable business logic.
- Maintainable and scalable code organization.

## Author

**Ivet**

GitHub: [@ivet6](https://github.com/ivet6)

---

*Store Mango — Android application developed as a technical project.*
