package com.rakeshgangwar.shaketomark;

import android.content.Intent;
import android.support.v4.app.FragmentActivity;
import android.os.Bundle;
import android.util.Log;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.rakeshgangwar.shaketomark.database.DBHelper;
import com.rakeshgangwar.shaketomark.database.Locations;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * Main activity that displays a Google Maps interface showing location markers.
 *
 * This activity serves as the primary user interface for the ShakeToMark application.
 * It displays a map with markers representing all locations that have been registered
 * through shake gestures. The activity also starts the background ShakeService which
 * handles shake detection and location tracking.
 *
 * Key Features:
 * - Displays Google Maps with location markers
 * - Retrieves stored locations from SQLite database
 * - Starts and manages the ShakeService
 * - Refreshes markers when activity resumes
 *
 * @author Rakesh Gangwar
 * @version 1.0
 * @since 2016-09-07
 */
public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    /** Google Maps instance for displaying markers and handling map interactions */
    private GoogleMap mMap;

    /** Database helper for accessing stored location data */
    private DBHelper dbHelper;

    /**
     * Called when the activity is first created.
     *
     * Initializes the Google Maps fragment, database helper, and starts the ShakeService
     * for background shake detection and location tracking.
     *
     * @param savedInstanceState Bundle containing the activity's previously saved state, or null
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        // Initialize the Google Maps fragment
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        // Initialize database helper for location storage
        dbHelper = new DBHelper(this);

        // Start the background service for shake detection
        Intent intent = new Intent(this, ShakeService.class);
        startService(intent);
    }


    /**
     * Callback invoked when the Google Map is ready to be used.
     *
     * This method is called after the map has been initialized and is ready for interaction.
     * It stores the map reference and populates it with location markers from the database.
     *
     * @param googleMap The GoogleMap instance that is ready to use
     */
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        putMarkers();
    }

    /**
     * Called when the activity is about to be paused.
     *
     * This lifecycle method is called when the system is about to start resuming
     * a previous activity. Currently contains no custom logic.
     */
    @Override
    protected void onPause() {
        super.onPause();
    }

    /**
     * Called when the activity is resumed and becomes visible to the user.
     *
     * This method refreshes the map markers to display any new locations that may have
     * been added while the activity was paused. This is necessary because the shake
     * detection service runs in the background and may register new locations.
     */
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh markers if map is initialized
        if (mMap != null)
            putMarkers();
    }

    /**
     * Retrieves all stored locations from the database and displays them as map markers.
     *
     * This method clears any existing markers from the map and then adds a new marker
     * for each location stored in the database. This prevents duplicate markers and
     * ensures the map always shows the current state of saved locations.
     */
    public void putMarkers() {
        // Clear existing markers to prevent duplicates
        mMap.clear();

        // Retrieve all stored locations from database
        ArrayList<Locations> arrayList = dbHelper.getAllCoordinates();

        // Add a marker for each location
        if (arrayList.size() > 0) {
            for (Locations locations : arrayList) {
                addMarker(locations.getLatitude(), locations.getLongitude());
            }
        }
    }

    /**
     * Adds a single marker to the map at the specified coordinates.
     *
     * Creates a marker at the given latitude and longitude with a default title
     * and moves the camera to focus on that location.
     *
     * @param latitude  The latitude coordinate as a String
     * @param longitude The longitude coordinate as a String
     */
    public void addMarker(String latitude, String longitude) {
        // Convert string coordinates to LatLng object
        LatLng latLng = new LatLng(Double.parseDouble(latitude), Double.parseDouble(longitude));

        // Add marker to map with default title
        mMap.addMarker(new MarkerOptions().position(latLng).title("You have been here"));

        // Move camera to the marker location
        mMap.moveCamera(CameraUpdateFactory.newLatLng(latLng));
    }
}
