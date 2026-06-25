# LetMeCook

LetMeCook is a modern, cloud-native Android application built with Kotlin and Jetpack Compose designed for community-driven culinary recipe discovery, creation, and social interaction. Architected around Clean Architecture and the Model-View-ViewModel (MVVM) pattern with Unidirectional Data Flow (UDF), the application integrates a reactive UI with Google Firebase backend services (Cloud Firestore, Firebase Authentication, Cloud Storage), an in-app notification engine, type-safe navigation routing, and hardware-accelerated media capture powered by AndroidX CameraX.

The project demonstrates the incremental evolution of an enterprise-grade mobile application, progressing from initial UI/UX specifications and local NoSQL persistence to a full-stack cloud architecture.

## Tech Stack

- **Platform & Runtime:** Android (minSdk 34, targetSdk 36, compileSdk 36), Java 8 compatibility
- **Programming Language:** Kotlin 2.2.10 (Coroutines, StateFlow, Kotlinx Serialization)
- **UI Framework:** Android Jetpack Compose (BOM 2024.09.00), Material Design 3, Compose Foundation
- **Architecture & Pattern:** Clean Architecture, MVVM, Unidirectional Data Flow (UDF), State Hoisting, Manual Dependency Injection
- **Navigation:** Jetpack Navigation Compose with type-safe `@Serializable` destination graphs
- **Backend & Cloud Services:** Google Firebase (BOM)
  - Google Cloud Firestore (NoSQL document store)
  - Firebase Authentication (Google Sign-In via Credential Manager, Email/Password auth)
  - Firebase Cloud Storage (Recipe imagery and user profile picture persistence)
- **Camera & Media Capture:** AndroidX CameraX 1.6.0 (Core, Camera2, Lifecycle, View, Video), Android MediaStore API
- **Image Loading:** Coil Compose 3.4.0 (OkHttp network pipeline)
- **Build System:** Gradle, Kotlin DSL (`build.gradle.kts`), Version Catalog (`libs.versions.toml`)
- **Testing:** JUnit 4, AndroidX Test Runner, Espresso Core, Compose UI Testing

## System Architecture

LetMeCook follows Clean Architecture principles, enforcing clear boundaries between the presentation, domain, and data layers:

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="img/architecture.dark.png">
    <img src="img/architecture.png" alt="LetMeCook Clean Architecture and MVVM Pattern" width="100%">
  </picture>
</p>

### Key Architectural Patterns

- **Clean Architecture & MVVM Separation:** Strict partitioning between the View Tier (Stateless Jetpack Compose UI), ViewModel Tier (Coroutines & StateFlow), and Model Tier (Domain Entities & Repository contracts).
- **Manual Dependency Injection:** The application uses an `AppContainer` hierarchy instantiated at the `Application` level (`LetMeCookApplication`). Services such as `FirebaseFirestore`, `FirebaseStorage`, and `CredentialManager` are lazily instantiated and injected into repository implementations, eliminating runtime reflection overhead and enabling unit test mocking.
- **Unidirectional Data Flow (UDF) & State Hoisting:** Screens hoist state to dedicated ViewModels. ViewModels expose state via read-only `StateFlow` primitives. UI interactions trigger explicit intents via methods or sealed `UiEvent` classes.
- **AppState & Error Handling:** A centralized sealed class hierarchy (`AppState.Loading`, `AppState.Success`, `AppState.Error`) is paired with an `AppStateWrapper` UI component to standardize loading indicators, retry mechanisms, and non-blocking snackbar alerts across all feature screens.
- **Type-Safe Navigation Graphs:** Navigation is implemented using Jetpack Navigation Compose with Kotlinx Serialization. Destinations and nested subgraphs (`AuthGraph`, `HomeGraph`, `RecipesGraph`, `NotificationsGraph`, `ProfileTabGraph`, `RecipeGraph`) are modeled as strongly-typed `@Serializable` classes and objects, preventing string-based routing crashes.

## Key Features

- **Authentication & Guest Mode:** Multi-provider authentication supporting Google Sign-In (via modern Credential Manager) and standard Email/Password authentication (registration, login, password recovery). Includes full Guest Mode allowing unauthenticated exploration, prompting authentication only when executing mutating actions.
- **User Profiles & Cooking Roles:** Custom profile profiles featuring culinary roles (e.g., Home Cook, Professional Chef), dietary preferences (e.g., Vegetarian, Gluten-Free, Halal), favorite cuisines, bio, and dynamic profile picture updates.
- **Recipe Management (CRUD & Duplication):** Full lifecycle management of recipe proposals. Includes multi-stage creation forms with dynamic ingredient quantity calculations, preparation steps, difficulty levels, prep/cook times, and image uploads. Built-in "Duplicate Recipe" feature enables users to fork and adapt community recipes while attributing the original author.
- **Dynamic Multi-Facet Filtering & Search:** Real-time query search coupled with dynamic chip filters covering cuisines (American, Asian, French, Italian, Mexican), dietary restrictions, serving sizes, and prep time ranges. Includes smart suggested filter chips based on user preferences.
- **Reviews, Star Ratings & Discussion Threads:** Community review system allowing users to rate recipes (1 to 5 stars), attach tried photos, share constructive tips (Dos and Don'ts), and participate in nested reply discussion threads.
- **Tasting Menu & Bookmarks:** Personal collection organization dividing recipes into active "Favourites" (bookmarked for cooking) and "Completed" (previously prepared dishes).
- **In-App Notification System:** Real-time notification system dispatching alerts for recipe likes, reviews, replies, and personalized recommendation updates, complete with floating in-app popups.
- **CameraX & Gallery Media Capture:** Encapsulated in a reusable `MediaManager` utility supporting hardware camera preview, rear/front lens flipping, selfie horizontal mirroring, MediaStore storage integration, and Android system gallery picking.

## Setup & Installation

### Prerequisites

- **Android Studio:** Ladybug (2024.2.1+) or newer
- **Java Development Kit (JDK):** JDK 17 or JDK 21
- **Android SDK:** Platform API 36 (minSdk 34 required)
- **Target Device:** Physical device or Android Virtual Device (AVD) running Android 14 (API 34) or higher with Google Play Services. A device camera is required for full CameraX functionality.

### Clone the Repository

```bash
git clone https://github.com/Iulian2556/LetMeCook.git
cd LetMeCook
```

### Firebase Configuration

1. Create a Firebase project in the [Firebase Console](https://console.firebase.google.com/).
2. Register an Android application using package name `com.company.letmecook`.
3. Enable **Google Sign-In** and **Email/Password** under Authentication.
4. Create a **Cloud Firestore** database in test or production mode with appropriate security rules.
5. Enable **Firebase Cloud Storage** for media uploads.
6. Download the `google-services.json` file and place it inside the `app/` directory:

   ```text
   app/google-services.json
   ```

### Build Commands

Using the Gradle wrapper from the root of `LetMeCook`:

```bash
# Clean project
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Run unit tests
./gradlew test

# Install and launch debug build on connected device/emulator
./gradlew installDebug
```

## Project Evolution (Tags)

The repository is tagged at each milestone to reflect the architectural and feature progression across the development cycle:

| Tag | Milestone | Key Architectural Deliverables |
| --- | --- | --- |
| `Lab01` | Specification & Design | Requirements specification, competitive analysis, domain modeling, and UI/UX design architecture (`docs/`). |
| `Lab02` | UI Prototype & CameraX | Early Jetpack Compose prototype, user profile editor, stateless components, and initial CameraX photo capture. |
| `Lab03` | MVVM & Local Persistence | MVVM architecture, Recipe CRUD proposals, dynamic filtering engine, and PaperDB local NoSQL caching. |
| `Lab04` | Navigation & Social | Type-safe Navigation Compose graphs, Tasting Menu favorites collections, and recipe review/tips system. |
| `Lab05` | Google Firebase Migration | Migration to Cloud Firestore, Firebase Authentication (Google + Email), Cloud Storage, and in-app notifications. |
| `Final` | Production Release | Integration of `MediaManager`, review discussion threads/replies, suggested filter chips, recipe duplication, and UX polish. |

### Navigating Milestones

To inspect the codebase at any specific milestone, checkout the corresponding Git tag:

```bash
# View all milestone tags
git tag -l

# Inspect the initial UI/UX specifications and design documents
git checkout Lab01

# Inspect the MVVM architecture with local PaperDB persistence
git checkout Lab03

# Inspect the Firebase cloud migration milestone
git checkout Lab05

# Return to the complete final release
git checkout Final
```
