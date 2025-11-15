# ShakeToMark

[![Android](https://img.shields.io/badge/Android-5.0%2B-green.svg)](https://developer.android.com/about/versions/lollipop)
[![API](https://img.shields.io/badge/API-21%2B-brightgreen.svg?style=flat)](https://android-arsenal.com/api?level=21)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)

**ShakeToMark** is an Android location tracking application that uses device accelerometer sensors to detect shake gestures and automatically register GPS coordinates. Simply shake your phone at any location to mark it on the map - perfect for tracking places you've visited, creating location-based notes, or remembering where you parked your car.

## Table of Contents

- [Features](#features)
- [Screenshots](#screenshots)
- [How It Works](#how-it-works)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Usage](#usage)
- [Configuration](#configuration)
- [Project Structure](#project-structure)
- [Technical Details](#technical-details)
- [Known Issues](#known-issues)
- [Testing](#testing)
- [Contributing](#contributing)
- [License](#license)
- [Author](#author)

## Features

- **Shake-to-Mark**: Register your current location with a simple shake gesture
- **Persistent Background Service**: Runs continuously, even when app is closed or device reboots
- **Google Maps Integration**: View all your marked locations on an interactive map
- **SQLite Database**: Local storage of all location coordinates
- **Notification System**: Visual feedback when locations are registered
- **Auto-Start on Boot**: Automatically resumes location tracking after device restart
- **Low Battery Impact**: Optimized location updates with configurable intervals
- **No Manual Input**: No need to manually enter or save coordinates

## Screenshots

<!-- Add screenshots here when available -->

## How It Works

1. **Launch the App**: Open ShakeToMark to view the Google Maps interface
2. **Background Service**: The shake detection service starts automatically
3. **Shake to Mark**: When you want to save a location, simply shake your device
4. **Get Confirmation**: A notification and toast message confirm the location was saved
5. **View Markers**: Open the app anytime to see all your saved locations as map markers
6. **Persistent Tracking**: The service continues running even if you close the app or restart your device

## Prerequisites

### System Requirements

- **Minimum Android Version**: 5.0 (Lollipop - API 21)
- **Target Android Version**: 6.0 (Marshmallow - API 23)
- **Required Hardware**: Accelerometer sensor
- **Required Permissions**:
  - `ACCESS_FINE_LOCATION` - For precise GPS coordinates
  - `ACCESS_COARSE_LOCATION` - For network-based location
  - `RECEIVE_BOOT_COMPLETED` - For auto-start on device boot
  - `INTERNET` - For Google Maps functionality

### Development Requirements

- Android Studio 2.1+ or higher
- Android SDK 23 (Marshmallow)
- Build Tools 23.0.3
- Gradle 2.1.3
- Google Play Services 9.4.0
- A Google Maps API key (for development and release)

## Installation

### For Users

1. Download the APK from the [Releases](../../releases) page
2. Enable installation from unknown sources in your device settings
3. Install the APK
4. **Important for Android 6.0+**: Manually grant location permissions in Settings → Apps → ShakeToMark → Permissions

### For Developers

1. **Clone the repository**:
   ```bash
   git clone https://github.com/rakeshgangwar/ShakeToMark.git
   cd ShakeToMark
   ```

2. **Set up Google Maps API Key**:
   - Get an API key from [Google Cloud Console](https://console.cloud.google.com/)
   - Enable the "Maps SDK for Android" API
   - Add your API key to:
     - `app/src/debug/res/values/google_maps_api.xml` (for debug builds)
     - `app/src/release/res/values/google_maps_api.xml` (for release builds)

   ```xml
   <resources>
       <string name="google_maps_key" translatable="false" templateMergeStrategy="preserve">
           YOUR_API_KEY_HERE
       </string>
   </resources>
   ```

3. **Build the project**:
   ```bash
   ./gradlew build
   ```

4. **Run on device or emulator**:
   ```bash
   ./gradlew installDebug
   ```

## Usage

### Basic Usage

1. **First Launch**: Open the app and grant location permissions (manually on Android 6.0+)
2. **Mark a Location**: Shake your device when you want to save your current position
3. **View Locations**: Tap the persistent notification or app icon to view the map
4. **Refresh Map**: If the app is open when you shake, pause and resume the app to see new markers

### Shake Detection Settings

The shake detection is configured with the following parameters (defined in `ShakeDetection.java:13-15`):

- **Shake Threshold**: 2.7G (gravitational force)
- **Minimum Time Between Shakes**: 500ms (debouncing)
- **Count Reset Time**: 3 seconds

### Location Update Settings

Location updates are configured in `ShakeService.java:57-58`:

- **Update Interval**: 10 seconds
- **Fastest Interval**: 5 seconds
- **Priority**: High accuracy (GPS)

## Configuration

### Modifying Shake Sensitivity

To adjust shake sensitivity, edit the threshold in `ShakeDetection.java`:

```java
private static final float SHAKE_THRESHOLD_GRAVITY = 2.7F; // Increase for less sensitivity
```

### Changing Location Update Frequency

Modify intervals in `ShakeService.java`:

```java
private static final long INTERVAL = 1000 * 10; // 10 seconds
private static final long FASTEST_INTERVAL = 1000 * 5; // 5 seconds
```

### Database Configuration

The SQLite database is configured in `DBHelper.java:16-20`:

- **Database Name**: `Coordinates.db`
- **Table Name**: `locations`
- **Schema**: `id` (INTEGER PRIMARY KEY), `latitude` (TEXT), `longitude` (TEXT)

## Project Structure

```
ShakeToMark/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/rakeshgangwar/shaketomark/
│   │   │   │   ├── database/
│   │   │   │   │   ├── DBHelper.java          # SQLite database helper
│   │   │   │   │   └── Locations.java         # Location data model
│   │   │   │   ├── BootReceiver.java          # Boot event listener
│   │   │   │   ├── MapsActivity.java          # Main UI activity
│   │   │   │   ├── ShakeDetection.java        # Shake detection algorithm
│   │   │   │   └── ShakeService.java          # Background service
│   │   │   ├── res/                           # Resources (layouts, drawables, values)
│   │   │   └── AndroidManifest.xml            # App configuration
│   │   ├── debug/                             # Debug build variant
│   │   ├── release/                           # Release build variant
│   │   ├── test/                              # Unit tests
│   │   └── androidTest/                       # Instrumented tests
│   ├── build.gradle                           # App-level build config
│   └── proguard-rules.pro                     # ProGuard rules
├── build.gradle                               # Project-level build config
├── settings.gradle                            # Gradle settings
├── gradle.properties                          # Gradle properties
├── README.md                                  # This file
└── docs/                                      # Additional documentation
    ├── ARCHITECTURE.md                        # Architecture documentation
    └── DEVELOPMENT.md                         # Development guide
```

## Technical Details

### Technology Stack

- **Language**: Java
- **Platform**: Android 5.0+ (API 21-23)
- **Build System**: Gradle 2.1.3
- **Architecture**: Service-based architecture with SQLite persistence
- **Mapping**: Google Maps Android API v2
- **Location**: Google Play Services Fused Location Provider
- **Sensors**: Android SensorManager (Accelerometer)

### Key Components

1. **MapsActivity**: Main UI displaying Google Maps with location markers
2. **ShakeService**: Background service managing shake detection and location updates
3. **ShakeDetection**: Sensor event listener implementing shake detection algorithm
4. **BootReceiver**: Broadcast receiver for auto-start on device boot
5. **DBHelper**: SQLite database helper for location persistence
6. **Locations**: Data model for location coordinates

### Dependencies

```gradle
dependencies {
    compile 'com.android.support:appcompat-v7:23.4.0'
    compile 'com.google.android.gms:play-services:9.4.0'
    compile 'com.google.android.gms:play-services-location:9.4.0'
    testCompile 'junit:junit:4.12'
}
```

## Known Issues

### 1. Runtime Permissions (Android 6.0+)

**Issue**: Runtime permission requests are not implemented for Android Marshmallow and above.

**Impact**: App may crash on first launch if permissions are not granted.

**Workaround**: Manually grant location permissions:
1. Go to Settings → Apps → ShakeToMark
2. Tap Permissions
3. Enable Location permissions

**Status**: Known limitation due to lack of Android 6.0+ device during development.

### 2. Map Refresh Issue

**Issue**: When the device is shaken while the app is in the foreground, the map doesn't automatically update to show the new marker.

**Impact**: Users won't see the newly added marker until the app is refreshed.

**Workaround**:
1. Press the home button or switch to another app (pause)
2. Return to ShakeToMark (resume)
3. The map will refresh and display all markers

**Root Cause**: View update issue in `MapsActivity` - the map refresh logic in `putMarkers()` is only called in `onResume()`, not when the service registers a new location.

### 3. Database Table Name Mismatch

**Issue**: In `DBHelper.java:36`, the `onUpgrade()` method drops a table named "contacts" instead of "locations".

**Impact**: Database upgrades won't properly clear the locations table.

**Status**: Minor bug with no current impact (app version is 1, upgrades haven't been released).

## Testing

### Test Coverage

The application has been tested on:
- **Physical Device**: Android 5.1.1 (Lollipop) - Full testing
- **Physical Device**: Android 6.0.1 (Marshmallow) - Partial testing
- **Location Testing**: Short distances (local) and long distances (using mock locations)

### Running Tests

**Unit Tests**:
```bash
./gradlew test
```

**Instrumented Tests** (requires connected device):
```bash
./gradlew connectedAndroidTest
```

### Test Files

- `app/src/test/java/.../ExampleUnitTest.java` - Basic unit tests
- `app/src/androidTest/java/.../ApplicationTest.java` - Instrumented tests

**Note**: Current test coverage is minimal (template files only). See [DEVELOPMENT.md](docs/DEVELOPMENT.md) for details on adding tests.

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request. For major changes:

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

### Development Guidelines

- Follow existing code style and conventions
- Add comments for complex logic
- Update documentation for new features
- Test on multiple Android versions when possible
- Add unit tests for new functionality

See [DEVELOPMENT.md](docs/DEVELOPMENT.md) for detailed development setup and guidelines.

## License

This project is licensed under the Apache License 2.0 - see the [LICENSE](LICENSE) file for details.

## Author

**Rakesh Gangwar**

- GitHub: [@rakeshgangwar](https://github.com/rakeshgangwar)

## Acknowledgments

- Google Maps Android API for mapping functionality
- Google Play Services for location services
- Android Sensor Framework for shake detection

---

**Star this repository** if you find it useful! ⭐

For detailed architecture information, see [ARCHITECTURE.md](docs/ARCHITECTURE.md).
For development setup and guidelines, see [DEVELOPMENT.md](docs/DEVELOPMENT.md).
