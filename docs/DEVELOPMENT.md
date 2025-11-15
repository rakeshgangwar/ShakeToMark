# Development Guide

## Table of Contents

- [Getting Started](#getting-started)
- [Development Environment Setup](#development-environment-setup)
- [Project Configuration](#project-configuration)
- [Building the Project](#building-the-project)
- [Running the Application](#running-the-application)
- [Development Workflow](#development-workflow)
- [Code Style Guidelines](#code-style-guidelines)
- [Testing Guidelines](#testing-guidelines)
- [Debugging](#debugging)
- [Common Development Tasks](#common-development-tasks)
- [Troubleshooting](#troubleshooting)
- [Release Process](#release-process)
- [Contributing](#contributing)

## Getting Started

### Prerequisites

Before you begin development, ensure you have the following installed:

1. **Java Development Kit (JDK)**
   - Version: JDK 8 (1.8) or higher
   - Download: [Oracle JDK](https://www.oracle.com/java/technologies/javase-downloads.html) or [OpenJDK](https://openjdk.java.net/)

2. **Android Studio**
   - Version: 2.1 or higher (3.x+ recommended)
   - Download: [Android Studio](https://developer.android.com/studio)

3. **Android SDK**
   - SDK Platform: API 23 (Android 6.0 Marshmallow)
   - Build Tools: 23.0.3
   - These will be installed via Android Studio SDK Manager

4. **Git**
   - Download: [Git SCM](https://git-scm.com/downloads)

5. **Physical Android Device or Emulator**
   - Minimum API 21 (Android 5.0)
   - Device with accelerometer sensor (physical device recommended for shake testing)

## Development Environment Setup

### 1. Install Android Studio

1. Download and install Android Studio from the official website
2. Launch Android Studio and complete the setup wizard
3. Install the Android SDK when prompted

### 2. Configure Android SDK

Open SDK Manager (Tools → SDK Manager or Android Studio → Preferences → Appearance & Behavior → System Settings → Android SDK):

**SDK Platforms** tab:
- ✅ Android 6.0 (Marshmallow) - API Level 23
- ✅ Android 5.0 (Lollipop) - API Level 21 (for testing)

**SDK Tools** tab:
- ✅ Android SDK Build-Tools 23.0.3
- ✅ Android SDK Platform-Tools
- ✅ Android SDK Tools
- ✅ Google Play Services
- ✅ Google Repository
- ✅ Android Support Repository

Click "Apply" to download and install selected components.

### 3. Clone the Repository

```bash
# Clone the repository
git clone https://github.com/rakeshgangwar/ShakeToMark.git

# Navigate to project directory
cd ShakeToMark
```

### 4. Open Project in Android Studio

1. Open Android Studio
2. Select "Open an existing Android Studio project"
3. Navigate to the cloned `ShakeToMark` directory
4. Click "OK"
5. Wait for Gradle sync to complete

### 5. Configure Google Maps API Key

#### For Debug Builds

1. Navigate to `app/src/debug/res/values/`
2. Open or create `google_maps_api.xml`
3. Add your API key:

```xml
<resources>
    <!--
    TODO: Before you run your application, you need a Google Maps API key.

    To get one, follow this link, follow the directions and press "Create" at the end:

    https://console.developers.google.com/flows/enableapi?apiid=maps_android_backend&keyType=CLIENT_SIDE_ANDROID&r=YOUR_SHA1_FINGERPRINT;com.rakeshgangwar.shaketomark

    You can also add your credentials to an existing key, using these values:

    Package name:
    com.rakeshgangwar.shaketomark

    SHA-1 certificate fingerprint:
    (Your debug keystore SHA-1 - see below)
    -->
    <string name="google_maps_key" translatable="false" templateMergeStrategy="preserve">
        YOUR_DEBUG_API_KEY_HERE
    </string>
</resources>
```

#### Getting Your Debug Keystore SHA-1

**On macOS/Linux**:
```bash
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
```

**On Windows**:
```cmd
keytool -list -v -keystore "%USERPROFILE%\.android\debug.keystore" -alias androiddebugkey -storepass android -keypass android
```

Copy the SHA-1 fingerprint and use it when creating your API key.

#### For Release Builds

1. Navigate to `app/src/release/res/values/`
2. Open or create `google_maps_api.xml`
3. Add your release API key (requires release keystore SHA-1)

## Project Configuration

### Gradle Configuration

The project uses Gradle build system with the following configuration:

**Root-level `build.gradle`**:
```gradle
buildscript {
    dependencies {
        classpath 'com.android.tools.build:gradle:2.1.3'
    }
}

allprojects {
    repositories {
        jcenter()
    }
}
```

**App-level `app/build.gradle`**:
```gradle
android {
    compileSdkVersion 23
    buildToolsVersion "23.0.3"

    defaultConfig {
        applicationId "com.rakeshgangwar.shaketomark"
        minSdkVersion 21
        targetSdkVersion 23
        versionCode 1
        versionName "1.0"
        multiDexEnabled true
    }
}

dependencies {
    compile 'com.android.support:appcompat-v7:23.4.0'
    compile 'com.google.android.gms:play-services:9.4.0'
    compile 'com.google.android.gms:play-services-location:9.4.0'
    testCompile 'junit:junit:4.12'
}
```

### Gradle Properties

Default `gradle.properties` settings are sufficient. No additional configuration required.

## Building the Project

### Command Line Build

**Debug Build**:
```bash
# Build debug APK
./gradlew assembleDebug

# Output: app/build/outputs/apk/app-debug.apk
```

**Release Build**:
```bash
# Build release APK (unsigned)
./gradlew assembleRelease

# Output: app/build/outputs/apk/app-release-unsigned.apk
```

**Clean Build**:
```bash
# Clean build directory
./gradlew clean

# Clean and rebuild
./gradlew clean assembleDebug
```

### Android Studio Build

1. **Build Menu**:
   - Build → Make Project (Ctrl+F9 / Cmd+F9)
   - Build → Rebuild Project
   - Build → Clean Project

2. **Build APK**:
   - Build → Build APK(s)
   - Wait for build completion
   - Click "locate" in notification to find APK

3. **Generate Signed APK**:
   - Build → Generate Signed APK
   - Follow wizard to create/use keystore
   - Select release build variant

## Running the Application

### On Physical Device

1. **Enable Developer Options**:
   - Go to Settings → About Phone
   - Tap "Build Number" 7 times
   - Developer Options will appear in Settings

2. **Enable USB Debugging**:
   - Settings → Developer Options
   - Enable "USB Debugging"

3. **Connect Device**:
   - Connect via USB cable
   - Accept "Allow USB Debugging" prompt

4. **Run from Android Studio**:
   - Click Run button (▶) or Shift+F10
   - Select your device from the list
   - App will install and launch

5. **Run from Command Line**:
```bash
# Install and run debug build
./gradlew installDebug

# Launch app manually from device
adb shell am start -n com.rakeshgangwar.shaketomark/.MapsActivity
```

### On Emulator

1. **Create AVD** (Android Virtual Device):
   - Tools → AVD Manager
   - Create Virtual Device
   - Select Phone category
   - Choose device (e.g., Pixel 2)
   - Select API 23 (Android 6.0) system image
   - Click Finish

2. **Run Emulator**:
   - Click Play button in AVD Manager
   - Wait for emulator to boot

3. **Install and Run**:
   - Click Run button in Android Studio
   - Select emulator from device list

**Note**: Shake detection won't work well on emulator. Use physical device for testing shake functionality.

### Simulating Shake on Emulator

For testing purposes, you can simulate shake using emulator controls:

1. Click "..." (Extended Controls) in emulator toolbar
2. Navigate to "Virtual Sensors"
3. Move the device representation rapidly
4. Or use ADB command:
```bash
# Simulate shake by injecting accelerometer events
adb shell input keyevent 82  # This is for menu, not shake
# Note: True shake simulation requires custom scripts
```

**Recommendation**: Use physical device for shake testing.

## Development Workflow

### Typical Development Cycle

1. **Start Development Server**:
   - Launch Android Studio
   - Open ShakeToMark project
   - Wait for Gradle sync

2. **Make Code Changes**:
   - Edit Java files in `app/src/main/java/`
   - Edit layouts in `app/src/main/res/layout/`
   - Edit resources in `app/src/main/res/values/`

3. **Build & Run**:
   - Click Run (Shift+F10)
   - Or use Instant Run for faster deployment (API 21+)

4. **Test Changes**:
   - Verify on device/emulator
   - Check Logcat for errors
   - Test shake functionality

5. **Debug if Needed**:
   - Set breakpoints
   - Click Debug button (Shift+F9)
   - Step through code

6. **Commit Changes**:
```bash
git add .
git commit -m "Descriptive commit message"
git push origin branch-name
```

### Git Workflow

1. **Create Feature Branch**:
```bash
git checkout -b feature/your-feature-name
```

2. **Make Changes and Commit**:
```bash
git add .
git commit -m "Add feature: description"
```

3. **Push to Remote**:
```bash
git push origin feature/your-feature-name
```

4. **Create Pull Request**:
   - Go to GitHub repository
   - Click "Compare & pull request"
   - Describe changes
   - Submit for review

## Code Style Guidelines

### Java Coding Conventions

Follow [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html):

#### Naming Conventions

**Classes**: PascalCase
```java
public class MapsActivity extends FragmentActivity { }
public class ShakeDetection implements SensorEventListener { }
```

**Methods**: camelCase
```java
public void onCreate() { }
public void putMarkers() { }
private void startLocationUpdates() { }
```

**Constants**: UPPER_SNAKE_CASE
```java
private static final String DATABASE_NAME = "Coordinates.db";
private static final float SHAKE_THRESHOLD_GRAVITY = 2.7F;
```

**Variables**: camelCase
```java
private GoogleMap mMap;
private DBHelper dbHelper;
private SensorManager sensorManager;
```

**Member Variables**: Prefix with `m`
```java
private GoogleMap mMap;
private OnShakeListener mListener;
private long mShakeTimestamp;
```

#### Indentation and Formatting

- **Indentation**: 4 spaces (no tabs)
- **Line Length**: 100 characters maximum
- **Braces**: Opening brace on same line
```java
if (condition) {
    // code
} else {
    // code
}
```

#### Comments

**Class Comments**:
```java
/**
 * Main activity that displays Google Maps with location markers.
 * Markers represent locations registered via shake gestures.
 */
public class MapsActivity extends FragmentActivity {
    // ...
}
```

**Method Comments**:
```java
/**
 * Retrieves all stored locations from database and displays them as map markers.
 * Clears existing markers before adding new ones to prevent duplicates.
 */
public void putMarkers() {
    // Implementation
}
```

**Inline Comments**:
```java
// Calculate G-force from accelerometer values
float gX = x / SensorManager.GRAVITY_EARTH;
```

### XML Formatting

**Layout Files**:
```xml
<?xml version="1.0" encoding="utf-8"?>
<fragment xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:map="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/map"
    android:name="com.google.android.gms.maps.SupportMapFragment"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    tools:context="com.rakeshgangwar.shaketomark.MapsActivity" />
```

**Resource Files**:
```xml
<resources>
    <!-- App name displayed in launcher -->
    <string name="app_name">ShakeToMark</string>

    <!-- Maps activity title -->
    <string name="title_activity_maps">Map</string>
</resources>
```

### Android Studio Code Style

Configure Android Studio to enforce style:

1. **Settings/Preferences** → Editor → Code Style → Java
2. Select "Scheme": Google Style (or configure manually)
3. Enable auto-formatting: Ctrl+Alt+L (Cmd+Option+L on Mac)

## Testing Guidelines

### Unit Tests

Location: `app/src/test/java/com/rakeshgangwar/shaketomark/`

**Running Unit Tests**:
```bash
# Run all unit tests
./gradlew test

# Run with coverage
./gradlew testDebugUnitTest
```

**Example Unit Test**:
```java
import org.junit.Test;
import static org.junit.Assert.*;

public class ShakeDetectionTest {

    @Test
    public void testShakeThreshold() {
        ShakeDetection shakeDetection = new ShakeDetection();
        // Test shake detection logic
        // assertEquals(expected, actual);
    }

    @Test
    public void testDebounceTimer() {
        // Test debouncing functionality
    }
}
```

### Instrumented Tests

Location: `app/src/androidTest/java/com/rakeshgangwar/shaketomark/`

**Running Instrumented Tests**:
```bash
# Run all instrumented tests (requires connected device)
./gradlew connectedAndroidTest
```

**Example Instrumented Test**:
```java
import android.support.test.runner.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class DatabaseInstrumentedTest {

    @Test
    public void testDatabaseInsertion() {
        Context context = InstrumentationRegistry.getTargetContext();
        DBHelper dbHelper = new DBHelper(context);

        boolean result = dbHelper.insertCoordinates("37.7749", "-122.4194");
        assertTrue(result);
    }
}
```

### Testing Checklist

- [ ] Unit tests for shake detection algorithm
- [ ] Unit tests for database operations
- [ ] Instrumented tests for service lifecycle
- [ ] UI tests for map marker display
- [ ] Manual testing on different Android versions
- [ ] Test with mock locations
- [ ] Test service restart on device reboot
- [ ] Test with location permissions denied

## Debugging

### Logcat

**Viewing Logs in Android Studio**:
1. Click "Logcat" tab at bottom
2. Select your device
3. Filter by package: `com.rakeshgangwar.shaketomark`

**Adding Log Statements**:
```java
import android.util.Log;

public class MapsActivity extends FragmentActivity {
    private static final String TAG = "MapsActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Activity created");

        // Log variable values
        Log.d(TAG, "Marker count: " + arrayList.size());

        // Log errors
        Log.e(TAG, "Error loading map", exception);
    }
}
```

**Log Levels**:
- `Log.v()` - Verbose (most detailed)
- `Log.d()` - Debug
- `Log.i()` - Info
- `Log.w()` - Warning
- `Log.e()` - Error (least detailed)

**Command Line Logcat**:
```bash
# View all logs
adb logcat

# Filter by tag
adb logcat -s MapsActivity

# Filter by package
adb logcat | grep "com.rakeshgangwar.shaketomark"

# Clear logcat
adb logcat -c
```

### Debugging with Breakpoints

1. **Set Breakpoint**:
   - Click in gutter next to line number
   - Or place cursor on line and press Ctrl+F8

2. **Start Debugging**:
   - Click Debug button (Shift+F9)
   - App will pause at breakpoint

3. **Debug Controls**:
   - Step Over (F8): Execute current line
   - Step Into (F7): Enter method call
   - Step Out (Shift+F8): Exit current method
   - Resume (F9): Continue execution

4. **Evaluate Expressions**:
   - While paused, select variable
   - Right-click → Evaluate Expression
   - Or press Alt+F8

### Debugging Service

Services are harder to debug. Use these techniques:

**Attach Debugger to Process**:
1. Run → Attach Debugger to Android Process
2. Check "Show all processes"
3. Select process: `com.rakeshgangwar.shaketomark:new_process`
4. Set breakpoints in ShakeService

**Log Service Events**:
```java
public class ShakeService extends Service {
    private static final String TAG = "ShakeService";

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "onCreate: Service starting");
    }

    @Override
    public void onShake(int count) {
        Log.d(TAG, "onShake: count=" + count);
        Log.d(TAG, "Current location: " + mCurrentLocation);
    }
}
```

### Database Debugging

**View Database Contents**:

1. **Using Device File Explorer**:
   - View → Tool Windows → Device File Explorer
   - Navigate to: `/data/data/com.rakeshgangwar.shaketomark/databases/`
   - Right-click `Coordinates.db` → Save As
   - Open with SQLite browser

2. **Using ADB**:
```bash
# Pull database from device
adb pull /data/data/com.rakeshgangwar.shaketomark/databases/Coordinates.db .

# Open SQLite shell
adb shell
cd /data/data/com.rakeshgangwar.shaketomark/databases/
sqlite3 Coordinates.db

# Query data
SELECT * FROM locations;
.quit
```

3. **Using Android Studio Database Inspector**:
   - View → Tool Windows → Database Inspector (Android Studio 4.1+)
   - Select running app
   - Browse tables and execute queries

## Common Development Tasks

### Adding a New Feature

1. **Plan the Feature**:
   - Define requirements
   - Sketch UI if needed
   - Identify affected components

2. **Create Feature Branch**:
```bash
git checkout -b feature/feature-name
```

3. **Implement the Feature**:
   - Write code
   - Add comments
   - Follow code style guidelines

4. **Test the Feature**:
   - Write unit tests
   - Manual testing
   - Test on multiple devices/versions

5. **Commit and Push**:
```bash
git add .
git commit -m "Add feature: description"
git push origin feature/feature-name
```

### Modifying Shake Sensitivity

**File**: `app/src/main/java/com/rakeshgangwar/shaketomark/ShakeDetection.java`

```java
// Line 13: Adjust threshold (higher = less sensitive)
private static final float SHAKE_THRESHOLD_GRAVITY = 2.7F;

// Line 14: Adjust debounce time (milliseconds)
private static final int SHAKE_SLOP_TIME_MS = 500;

// Line 15: Adjust reset time (milliseconds)
private static final int SHAKE_COUNT_RESET_TIME_MS = 3000;
```

After changes:
1. Build and run
2. Test shake sensitivity
3. Iterate until satisfied

### Changing Location Update Frequency

**File**: `app/src/main/java/com/rakeshgangwar/shaketomark/ShakeService.java`

```java
// Lines 57-58: Adjust intervals (milliseconds)
private static final long INTERVAL = 1000 * 10;        // 10 seconds
private static final long FASTEST_INTERVAL = 1000 * 5;  // 5 seconds
```

Considerations:
- Lower intervals = more battery drain
- Higher intervals = less accurate location
- Balance based on use case

### Adding a Timestamp to Locations

1. **Update Database Schema** (`DBHelper.java`):
```java
// Update onCreate
@Override
public void onCreate(SQLiteDatabase db) {
    db.execSQL(
        "create table locations " +
        "(id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
        "latitude text, longitude text, timestamp INTEGER)"
    );
}

// Increment version number
public DBHelper(Context context) {
    super(context, DATABASE_NAME, null, 2);  // Changed from 1 to 2
}

// Update onUpgrade
@Override
public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    if (oldVersion < 2) {
        db.execSQL("ALTER TABLE locations ADD COLUMN timestamp INTEGER");
    }
}
```

2. **Update Insert Method**:
```java
public boolean insertCoordinates(String latitude, String longitude) {
    SQLiteDatabase sqLiteDatabase = this.getWritableDatabase();
    ContentValues contentValues = new ContentValues();
    contentValues.put("latitude", latitude);
    contentValues.put("longitude", longitude);
    contentValues.put("timestamp", System.currentTimeMillis());
    sqLiteDatabase.insert(LOCATION_TABLE_NAME, null, contentValues);
    return true;
}
```

3. **Update Locations Model**:
```java
public class Locations {
    private String latitude;
    private String longitude;
    private long timestamp;

    // Add getter/setter for timestamp
    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
```

4. **Update Retrieval**:
```java
public ArrayList<Locations> getAllCoordinates() {
    ArrayList<Locations> arrayList = new ArrayList<>();
    SQLiteDatabase sqLiteDatabase = this.getReadableDatabase();
    Cursor cursor = sqLiteDatabase.rawQuery(
        "select * from " + LOCATION_TABLE_NAME + " ORDER BY timestamp DESC",
        null
    );
    cursor.moveToFirst();
    while (!cursor.isAfterLast()) {
        Locations locations = new Locations();
        locations.setLatitude(cursor.getString(cursor.getColumnIndex("latitude")));
        locations.setLongitude(cursor.getString(cursor.getColumnIndex("longitude")));
        locations.setTimestamp(cursor.getLong(cursor.getColumnIndex("timestamp")));
        arrayList.add(locations);
        cursor.moveToNext();
    }
    cursor.close();
    return arrayList;
}
```

### Implementing Runtime Permissions

**File**: `MapsActivity.java`

```java
import android.Manifest;
import android.content.pm.PackageManager;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;

public class MapsActivity extends FragmentActivity {
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        // Check and request permissions
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            // Request permission
            ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            // Permission already granted
            initializeMap();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                          String[] permissions,
                                          int[] grantResults) {
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted
                initializeMap();
            } else {
                // Permission denied
                Toast.makeText(this,
                    "Location permission required for app to function",
                    Toast.LENGTH_LONG).show();
                finish();
            }
        }
    }

    private void initializeMap() {
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
        dbHelper = new DBHelper(this);
        Intent intent = new Intent(this, ShakeService.class);
        startService(intent);
    }
}
```

## Troubleshooting

### Common Issues and Solutions

#### 1. Gradle Sync Failed

**Error**: "Gradle sync failed: ..."

**Solutions**:
```bash
# Clean project
./gradlew clean

# Invalidate caches in Android Studio
File → Invalidate Caches / Restart → Invalidate and Restart

# Update Gradle wrapper
./gradlew wrapper --gradle-version 4.10.3

# Check internet connection (for dependency downloads)
```

#### 2. Google Maps Not Displaying

**Symptoms**: Gray screen instead of map

**Solutions**:
- Check API key is correctly added to `google_maps_api.xml`
- Verify API key is enabled for Maps SDK for Android
- Check package name matches in Google Console
- Verify SHA-1 fingerprint matches debug keystore
- Check Logcat for authentication errors

#### 3. Shake Not Detected

**Symptoms**: No location saved when shaking

**Solutions**:
- Verify device has accelerometer sensor
- Check sensor listener is registered (look for registration in ShakeService.onCreate)
- Reduce shake threshold for testing:
  ```java
  private static final float SHAKE_THRESHOLD_GRAVITY = 2.0F;  // More sensitive
  ```
- Check Logcat for sensor events:
  ```java
  Log.d("ShakeDetection", "G-force: " + gForce);
  ```
- Verify service is running:
  ```bash
  adb shell dumpsys activity services com.rakeshgangwar.shaketomark
  ```

#### 4. Location Always Null

**Symptoms**: `mCurrentLocation` is null when shake detected

**Solutions**:
- Grant location permissions manually (Settings → Apps → ShakeToMark)
- Enable GPS on device
- Wait longer for GPS fix (can take 30-60 seconds)
- Check Google Play Services is installed and updated
- Add logging:
  ```java
  Log.d("ShakeService", "Location: " + (mCurrentLocation == null ? "null" : "OK"));
  ```

#### 5. App Crashes on Android 6.0+

**Error**: SecurityException: Permission Denial

**Solution**: Manually grant permissions:
1. Settings → Apps → ShakeToMark → Permissions
2. Enable Location
3. Or implement runtime permissions (see above)

#### 6. Service Not Starting on Boot

**Symptoms**: No tracking after device restart

**Solutions**:
- Check boot receiver in manifest
- Verify RECEIVE_BOOT_COMPLETED permission
- Enable auto-start in device settings (some manufacturers restrict)
- Check battery optimization settings (disable for ShakeToMark)

#### 7. Database Errors

**Error**: SQLiteException or table not found

**Solutions**:
```bash
# Clear app data
adb shell pm clear com.rakeshgangwar.shaketomark

# Or uninstall and reinstall
adb uninstall com.rakeshgangwar.shaketomark
./gradlew installDebug
```

### Debugging Checklist

- [ ] Check Logcat for errors
- [ ] Verify permissions are granted
- [ ] Confirm service is running
- [ ] Check GPS is enabled
- [ ] Verify Google Play Services is installed
- [ ] Test on different Android versions
- [ ] Clear app data and retry
- [ ] Check for code changes that might have broken functionality

## Release Process

### 1. Prepare for Release

**Update Version**:

Edit `app/build.gradle`:
```gradle
defaultConfig {
    versionCode 2      // Increment for each release
    versionName "1.1"  // User-visible version
}
```

**Update CHANGELOG** (create if doesn't exist):
```markdown
# Changelog

## [1.1] - 2024-XX-XX
### Added
- Runtime permission requests for Android 6.0+
- Timestamp tracking for locations

### Fixed
- Map refresh issue
- Database upgrade bug

## [1.0] - Initial release
```

### 2. Create Keystore (First Time Only)

```bash
keytool -genkey -v -keystore release.keystore -alias shaketomark -keyalg RSA -keysize 2048 -validity 10000

# Enter passwords and information when prompted
# Store keystore file securely
# NEVER commit keystore to version control
```

Add to `.gitignore`:
```
*.keystore
keystore.properties
```

### 3. Configure Signing

Create `keystore.properties` in root directory:
```properties
storeFile=../release.keystore
storePassword=YOUR_STORE_PASSWORD
keyAlias=shaketomark
keyPassword=YOUR_KEY_PASSWORD
```

Update `app/build.gradle`:
```gradle
android {
    signingConfigs {
        release {
            def keystorePropertiesFile = rootProject.file("keystore.properties")
            def keystoreProperties = new Properties()
            keystoreProperties.load(new FileInputStream(keystorePropertiesFile))

            storeFile file(keystoreProperties['storeFile'])
            storePassword keystoreProperties['storePassword']
            keyAlias keystoreProperties['keyAlias']
            keyPassword keystoreProperties['keyPassword']
        }
    }

    buildTypes {
        release {
            minifyEnabled false
            signingConfig signingConfigs.release
            proguardFiles getDefaultProguardFile('proguard-android.txt'), 'proguard-rules.pro'
        }
    }
}
```

### 4. Build Release APK

```bash
# Build signed release APK
./gradlew assembleRelease

# Output: app/build/outputs/apk/release/app-release.apk
```

### 5. Test Release Build

```bash
# Install on device
adb install app/build/outputs/apk/release/app-release.apk

# Test thoroughly
```

### 6. Create Git Tag

```bash
git tag -a v1.1 -m "Release version 1.1"
git push origin v1.1
```

### 7. Create GitHub Release

1. Go to GitHub repository
2. Click "Releases" → "Draft a new release"
3. Tag version: v1.1
4. Release title: ShakeToMark v1.1
5. Describe changes
6. Upload APK file
7. Publish release

### 8. Publishing to Google Play (Optional)

If publishing to Play Store:

1. Create developer account
2. Create app listing
3. Upload APK
4. Complete store listing
5. Set pricing & distribution
6. Submit for review

## Contributing

### Contribution Guidelines

1. **Fork the repository**
2. **Create feature branch**: `git checkout -b feature/amazing-feature`
3. **Follow code style**: Use Google Java Style Guide
4. **Add tests**: Cover new functionality
5. **Update documentation**: README, ARCHITECTURE, DEVELOPMENT
6. **Commit changes**: Use clear commit messages
7. **Push to branch**: `git push origin feature/amazing-feature`
8. **Open Pull Request**: Describe changes in detail

### Pull Request Checklist

- [ ] Code follows project style guidelines
- [ ] Comments added for complex logic
- [ ] Unit tests added/updated
- [ ] Manual testing completed
- [ ] Documentation updated
- [ ] No new warnings in build
- [ ] Tested on multiple Android versions
- [ ] Screenshots added (if UI changes)
- [ ] Changelog updated

### Code Review Process

1. Submit pull request
2. Automated checks run (if configured)
3. Maintainer reviews code
4. Address feedback
5. Approval and merge

---

## Additional Resources

- [Android Developer Documentation](https://developer.android.com/docs)
- [Google Maps Android API](https://developers.google.com/maps/documentation/android-sdk)
- [Android Architecture Components](https://developer.android.com/topic/libraries/architecture)
- [Material Design Guidelines](https://material.io/design)
- [Stack Overflow - Android Tag](https://stackoverflow.com/questions/tagged/android)

## Need Help?

- Check existing [GitHub Issues](https://github.com/rakeshgangwar/ShakeToMark/issues)
- Create new issue with detailed description
- Include Android version, device model, and error logs
- Ask in Android development communities

---

Happy Coding! 🚀
