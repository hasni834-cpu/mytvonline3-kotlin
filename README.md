# MyTVOnline 3 - IPTV Player (Kotlin)

A modern IPTV/OTT streaming application built with Kotlin and Jetpack Compose, inspired by MyTVOnline 3. This app allows users to watch live TV, movies (VOD), and series from IPTV providers using Xtream Codes API or M3U playlists.

## Features

### Playlist Management
- **Xtream Codes API** support with automatic authentication
- **M3U/M3U8 playlist** parsing and loading
- Multiple playlist management (add, edit, delete, switch)
- Server info display (expiration date, max connections)

### Live TV
- Channel listing with categories
- Channel search and filtering
- Favorite channels
- EPG (Electronic Program Guide) with current/upcoming programs
- EPG progress bar for current program
- Recently watched channels

### Movies (VOD)
- Movie catalog with poster grid layout
- Category browsing and filtering
- Search functionality
- Favorites management
- Watch progress tracking

### TV Series
- Series catalog with cover art
- Season and episode navigation
- Episode details (plot, duration, rating)
- Favorites management

### Video Player
- **ExoPlayer (Media3)** integration
- HLS, DASH, and direct stream support
- Fullscreen landscape playback
- Automatic format detection
- Fallback player on stream errors
- Keep screen awake during playback

### Additional Features
- **Dark theme** with modern Material Design 3
- **Favorites** across channels, movies, and series
- **Search** across all content types
- **Settings** with playlist management
- **Parental control** placeholder
- Edge-to-edge design with transparent status/navigation bars

## Architecture

The app follows **MVVM** (Model-View-ViewModel) architecture with Clean Architecture principles:

```
com.mytvonline.app/
├── data/
│   ├── model/          # Data classes (Playlist, Channel, VodItem, Series, etc.)
│   ├── local/          # Room database and DAOs
│   ├── remote/         # Retrofit API and M3U Parser
│   └── repository/     # Repository pattern implementation
├── di/                 # Hilt dependency injection modules
├── ui/
│   ├── theme/          # Material 3 theme (colors, typography)
│   ├── components/     # Reusable Compose components
│   ├── navigation/     # Jetpack Navigation routes
│   └── screens/        # Screen composables and ViewModels
│       ├── splash/
│       ├── login/
│       ├── home/
│       ├── livetv/
│       ├── vod/
│       ├── series/
│       ├── player/
│       ├── epg/
│       ├── favorites/
│       └── settings/
└── utils/              # Utility classes
```

## Tech Stack

| Component | Library |
|-----------|---------|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean Architecture |
| DI | Hilt (Dagger) |
| Database | Room |
| Networking | Retrofit + OkHttp |
| Video Player | ExoPlayer (Media3) |
| Image Loading | Coil |
| Navigation | Jetpack Navigation Compose |
| Async | Kotlin Coroutines + Flow |
| Serialization | Gson |

## Requirements

- **Android Studio** Hedgehog or later
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)
- **JDK**: 17

## Setup

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd mytvonline3-kotlin
   ```

2. Open in Android Studio

3. Sync Gradle and build the project

4. Run on a device or emulator

## Usage

1. **Add a Playlist**: Tap the + button to add an IPTV playlist
   - **Xtream Codes**: Enter server URL, username, and password
   - **M3U**: Enter the M3U playlist URL

2. **Connect**: Select a playlist and tap the play button to connect

3. **Browse**: Navigate between Live TV, Movies, Series, and Favorites

4. **Watch**: Tap any channel or movie to start playback

## Permissions

- `INTERNET` - Stream content from IPTV servers
- `ACCESS_NETWORK_STATE` - Check network connectivity
- `ACCESS_WIFI_STATE` - Detect Wi-Fi connection
- `FOREGROUND_SERVICE` - Background playback support

## Note

This application is an IPTV **player** only. It does not provide any streaming content. You must provide your own IPTV portal or playlist from a legitimate IPTV service provider.

## License

This project is for educational purposes only.
