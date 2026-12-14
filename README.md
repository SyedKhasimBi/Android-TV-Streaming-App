
# 🎬 CineStream TV (Android TV Streaming App)

*CineStream TV* is a collaborative Android TV streaming application built using *100% Kotlin. Designed specifically for large-screen TV navigation (D-pad / remote focus flow), the app allows users to browse movies and TV shows powered by the **TMDB API, manage user profiles, maintain a personalized watchlist, track watch history, and stream video smoothly using **Jetpack Media3*.

---

## ✨ Key Features

- *🏠 Home Screen & Content Discovery:* Browse trending, popular, and categorized movies and shows fetched dynamically via the *TMDB API*, optimized for Android TV poster cards and smooth D-pad focus navigation.
- *👤 Multi-Profile Management:* Create, save, and switch between personalized user profiles with seamless focus handling.
- *📋 My List & Watch History:* Save favorite titles to My List and automatically track playback progress in Watch History using a local *Room Database*.
- *▶️ Built-in Video Player:* Smooth, responsive media playback powered by *AndroidX Media3 (ExoPlayer)* tailored for TV interfaces.
- *🎮 Android TV Optimized UI:* Custom TV-friendly layout, poster edge-clipping prevention, and intuitive remote-control navigation.

---

## 🛠️ Tech Stack

- *Language:* Kotlin (2.2.10) — 100% Kotlin codebase
- *Platform:* Android TV (minSdk / Android SDK)
- *Local Storage:* Room Database with KSP (Kotlin Symbol Processing)
- *Media Playback:* Jetpack Media3 (media3-exoplayer / media3-ui)
- *Networking & Data:* TMDB (The Movie Database) API
- *Build System:* Gradle (Kotlin DSL — build.gradle.kts)

---

## 📂 Project Structure

'''text
Android-TV-Streaming-App/
├── app/          # Main Android TV application module (UI, HomeScreen, Navigation, TMDB integration)
├── data/local/   # Room database entities, DAOs, and local storage for profiles, My List & watch history
├── player/       # Media3 video player module and playback controls
└── gradle/       # Gradle wrapper and version catalog configuration
'''

---

## 🚀 Setup & Installation

Follow these steps to run the project locally on your machine:

### Prerequisites
- *Android Studio* (Ladybug or newer recommended)
- *JDK 17* or higher
- An *Android TV Emulator* or physical Android TV device
- A free API key from [TMDB (The Movie Database)](https://themoviedb.org)

### Steps to Run
1. *Clone the repository:*
  '''bash
   git clone https://github.com/SyedKhasimBi/Android-TV-Streaming-App.git
   cd Android-TV-Streaming-App
   '''

2. *Open in Android Studio:*
   - Launch Android Studio and select *Open*.
   - Choose the cloned Android-TV-Streaming-App directory and wait for *Gradle Sync* to finish.

3. *Configure TMDB API Key:*
   - Add your TMDB API key in local.properties (or the designated API configuration file in the project):
    '''  properties
     TMDB_API_KEY=your_tmdb_api_key_here
     '''

4. *Build & Run on Android TV:*
   - Select an *Android TV Emulator* (e.g., Television 1080p) from the device dropdown.
   - Click *Run (▶️)* or press Shift + F10 to launch *CineStream TV*.

---

## 👥 Contributors (Team-I)

- *Syed Khasim Bi*([@SyedKhasimBi](https://github.com/SyedKhasimBi)
- *Ishita Banerjee*([@ishita0410](https://github.com/ishita0410)
- *Rahul*([@rahul-200503](https://github.com/rahul-200503)

## 📱 App Screenshots

| App Launcher | Profile Selection ("Who's Watching?") |
| :---: | :---: |
| ![Launcher](1.jpg) | ![Who's Watching](2.jpg) |

| Create Profile | Home Screen |
| :---: | :---: |
| ![Create Profile](3.jpg) | ![Home Screen](4.jpg) |

| Movie Details & Cast | Browse by Genre & Upcoming |
| :---: | :---: |
| ![Movie Details](5.jpg) | ![Browse Genre](6.jpg) |

| Continue Watching |
| :---: |
| ![Continue Watching](7.jpg) |
