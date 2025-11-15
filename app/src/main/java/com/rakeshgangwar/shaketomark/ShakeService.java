package com.rakeshgangwar.shaketomark;

import android.*;
import android.Manifest;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.IBinder;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.ActivityCompat;
import android.support.v4.app.NotificationManagerCompat;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.NotificationCompat;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GooglePlayServicesUtil;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.PendingResult;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.rakeshgangwar.shaketomark.database.DBHelper;
import com.rakeshgangwar.shaketomark.database.Locations;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/**
 * Background service for shake detection and location tracking.
 *
 * This foreground service runs continuously in the background to monitor accelerometer
 * sensor events for shake gestures and track the device's GPS location. When a shake
 * is detected, it automatically saves the current location to the database and displays
 * a notification.
 *
 * Key Features:
 * - Runs as a foreground service with persistent notification
 * - Monitors accelerometer for shake detection
 * - Tracks location using Google Play Services Fused Location Provider
 * - Stores locations in SQLite database when shake detected
 * - Survives app closure and device reboots (via BootReceiver)
 * - Runs in separate process (:new_process) for isolation
 *
 * Service Configuration:
 * - Type: Foreground Service (START_STICKY)
 * - Process: Runs in separate process defined in AndroidManifest
 * - Location Update Interval: 10 seconds
 * - Location Accuracy: High (GPS)
 *
 * Lifecycle:
 * 1. onCreate(): Initialize all components (location, sensors, database)
 * 2. onStartCommand(): Return START_STICKY for persistence
 * 3. onDestroy(): Clean up resources
 *
 * @author Rakesh Gangwar
 * @version 1.0
 * @since 2016-09-07
 */
public class ShakeService extends Service implements
        LocationListener,
        GoogleApiClient.ConnectionCallbacks,
        GoogleApiClient.OnConnectionFailedListener {

    /** Manages access to device sensors (accelerometer) */
    private SensorManager sensorManager;

    /** Reference to the accelerometer sensor */
    private Sensor sensor;

    /** Shake detection listener that processes accelerometer data */
    private ShakeDetection shakeDetection;

    /** Database helper for storing location coordinates */
    private DBHelper dbHelper;

    /** Location request configuration for Google Play Services */
    LocationRequest mLocationRequest;

    /** Google API client for location services */
    GoogleApiClient mGoogleApiClient;

    /**
     * Location update interval in milliseconds (10 seconds).
     * Determines how frequently the service requests location updates.
     */
    private static final long INTERVAL = 1000 * 10;

    /**
     * Fastest location update interval in milliseconds (5 seconds).
     * Sets the maximum rate at which location updates will be delivered.
     */
    private static final long FASTEST_INTERVAL = 1000 * 5;

    /** The most recent location obtained from Google Play Services */
    Location mCurrentLocation;

    /**
     * Default constructor required for Android Service.
     */
    public ShakeService() {
    }

    /**
     * Creates and configures the location request for Google Play Services.
     *
     * Sets up the location request with:
     * - Update interval: 10 seconds (INTERVAL)
     * - Fastest interval: 5 seconds (FASTEST_INTERVAL)
     * - Priority: HIGH_ACCURACY (uses GPS for best accuracy)
     */
    protected void createLocationRequest() {
        mLocationRequest = new LocationRequest();
        mLocationRequest.setInterval(INTERVAL);
        mLocationRequest.setFastestInterval(FASTEST_INTERVAL);
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
    }

    /**
     * Called when a client binds to the service.
     *
     * This service does not support binding, so this method returns null.
     *
     * @param intent The Intent that was used to bind to this service
     * @return null (binding not supported)
     */
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    /**
     * Called when the service is created.
     *
     * This method initializes all components required for the service:
     * 1. Location services (Google Play Services)
     * 2. Foreground service notification
     * 3. Database helper
     * 4. Accelerometer sensor and shake detection
     *
     * The service is started as a foreground service to prevent it from being
     * killed by the system, ensuring continuous shake detection and location tracking.
     */
    @Override
    public void onCreate() {
        super.onCreate();

        // Configure location request parameters
        createLocationRequest();

        // Build Google API client for location services
        mGoogleApiClient = new GoogleApiClient.Builder(this)
                .addApi(LocationServices.API)
                .addConnectionCallbacks(this)
                .addOnConnectionFailedListener(this)
                .build();

        // Create persistent foreground notification
        Intent notificationIntent = new Intent(this, MapsActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, notificationIntent, 0);

        Notification notification = new NotificationCompat.Builder(this)
                .setSmallIcon(R.drawable.ic_near_me_black_24dp)
                .setContentTitle("ShakeToMark")
                .setContentText("Shake your device to register your location.")
                .setContentIntent(pendingIntent).build();

        // Start as foreground service with notification ID 1212
        startForeground(1212, notification);

        // Initialize database helper
        dbHelper = new DBHelper(this);

        // Connect to Google Play Services
        mGoogleApiClient.connect();

        // Initialize accelerometer sensor
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        sensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        // Set up shake detection with callback
        shakeDetection = new ShakeDetection();
        shakeDetection.setOnShakeListener(new ShakeDetection.OnShakeListener() {
            /**
             * Called when a shake gesture is detected.
             *
             * Saves the current location to the database and displays notifications
             * to inform the user that the location has been registered.
             *
             * @param count The number of consecutive shakes detected
             */
            @Override
            public void onShake(int count) {
                // Reconnect to ensure fresh location data
                mGoogleApiClient.reconnect();

                // Create notification for location registration
                NotificationCompat.Builder builder = new NotificationCompat.Builder(getApplicationContext());
                builder.setSmallIcon(R.drawable.places_ic_search)
                        .setContentTitle("Location Registered!")
                        .setContentText("Hi, Location has been registered!")
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setDefaults(Notification.DEFAULT_ALL);

                // Display notification
                NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                notificationManager.notify(getNotificationId(), builder.build());

                // Save location to database
                if (dbHelper.insertCoordinates(
                        String.valueOf(mCurrentLocation.getLatitude()),
                        String.valueOf(mCurrentLocation.getLongitude()))) {
                    Toast.makeText(getApplicationContext(), "Location Registered", Toast.LENGTH_LONG).show();
                    mGoogleApiClient.reconnect();
                }
            }
        });

        // Register shake detection listener with sensor manager
        sensorManager.registerListener(shakeDetection, sensor, SensorManager.SENSOR_DELAY_UI);
    }

    /**
     * Called when the service is started via startService().
     *
     * Returns START_STICKY to ensure the service is restarted by the system
     * if it gets killed due to low memory or other reasons.
     *
     * @param intent  The Intent supplied to startService()
     * @param flags   Additional data about the start request
     * @param startId A unique integer representing this specific start request
     * @return START_STICKY to restart service if killed
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    /**
     * Called when the service is being destroyed.
     *
     * Performs cleanup by disconnecting from Google Play Services to prevent
     * memory leaks and resource wastage.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mGoogleApiClient.disconnect();
    }

    /**
     * Generates a unique notification ID based on the current date and time.
     *
     * Creates an ID using the format: ddHHmmss (day, hour, minute, second).
     * This ensures each notification has a unique ID for display.
     *
     * @return A unique integer notification ID
     */
    public int getNotificationId() {
        Date date = new Date();
        return Integer.parseInt(new SimpleDateFormat("ddHHmmss", Locale.US).format(date));
    }

    /**
     * Called when the Google API client successfully connects.
     *
     * This callback is triggered when the connection to Google Play Services is
     * established. It initiates location updates to get the current device location.
     *
     * @param bundle Bundle of data provided to the callback (may be null)
     */
    @Override
    public void onConnected(@Nullable Bundle bundle) {
        startLocationUpdates();
    }

    /**
     * Starts receiving location updates from Google Play Services.
     *
     * Checks for location permissions and retrieves the last known location from
     * the Fused Location Provider API. This location is stored and used when a
     * shake event is detected.
     *
     * Note: This method only gets the last known location, it doesn't actively
     * request continuous updates. For better accuracy, consider implementing
     * requestLocationUpdates() for real-time location tracking.
     */
    protected void startLocationUpdates() {
        // Check for location permissions
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        // Get the last known location from Fused Location Provider
        mCurrentLocation = LocationServices.FusedLocationApi.getLastLocation(mGoogleApiClient);
    }

    /**
     * Called when the connection to Google Play Services is suspended.
     *
     * This occurs when the connection to the service is temporarily lost. The connection
     * will be automatically re-established when possible.
     *
     * @param i The reason for the disconnection (e.g., CAUSE_SERVICE_DISCONNECTED)
     */
    @Override
    public void onConnectionSuspended(int i) {
        // No action needed - connection will be re-established automatically
    }

    /**
     * Called when the device's location has changed.
     *
     * This callback receives updated location data and stores it in mCurrentLocation
     * for use when a shake event is detected.
     *
     * @param location The new Location object containing updated coordinates
     */
    @Override
    public void onLocationChanged(Location location) {
        mCurrentLocation = location;
    }

    /**
     * Called when the status of the location provider has changed.
     *
     * This is a legacy callback from LocationListener interface. Not actively used
     * in this implementation as we rely on Google Play Services.
     *
     * @param provider The name of the location provider (e.g., "gps", "network")
     * @param status   The new status (OUT_OF_SERVICE, TEMPORARILY_UNAVAILABLE, or AVAILABLE)
     * @param extras   Optional Bundle with additional status information
     */
    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {
        // No action needed
    }

    /**
     * Called when a location provider has been enabled by the user.
     *
     * This is a legacy callback from LocationListener interface. Not actively used
     * in this implementation.
     *
     * @param provider The name of the location provider that was enabled
     */
    @Override
    public void onProviderEnabled(String provider) {
        // No action needed
    }

    /**
     * Called when a location provider has been disabled by the user.
     *
     * This is a legacy callback from LocationListener interface. Not actively used
     * in this implementation.
     *
     * @param provider The name of the location provider that was disabled
     */
    @Override
    public void onProviderDisabled(String provider) {
        // No action needed
    }

    /**
     * Called when the connection to Google Play Services fails.
     *
     * This callback is triggered when the connection attempt fails. The connection
     * can fail due to various reasons such as Google Play Services not being available,
     * outdated version, or user intervention required.
     *
     * @param connectionResult Contains information about the connection failure and
     *                        potential resolution steps
     */
    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {
        // No action needed - could implement error handling or retry logic here
    }
}
