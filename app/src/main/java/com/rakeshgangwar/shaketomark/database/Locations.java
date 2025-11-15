package com.rakeshgangwar.shaketomark.database;

/**
 * Data model class representing a geographic location with latitude and longitude coordinates.
 *
 * This is a Plain Old Java Object (POJO) that serves as a Data Transfer Object (DTO)
 * for location data retrieved from the database. It encapsulates the latitude and
 * longitude values as strings.
 *
 * Note: Coordinates are stored as strings rather than doubles to preserve precision
 * and match the database schema.
 *
 * Usage Example:
 * <pre>
 * Locations location = new Locations();
 * location.setLatitude("37.7749");
 * location.setLongitude("-122.4194");
 * </pre>
 *
 * @author Rakesh Gangwar
 * @version 1.0
 * @since 2016-09-07
 */
public class Locations {

    /** Latitude coordinate as a string (e.g., "37.7749") */
    private String latitude;

    /** Longitude coordinate as a string (e.g., "-122.4194") */
    private String longitude;

    /**
     * Gets the latitude coordinate.
     *
     * @return The latitude as a string
     */
    public String getLatitude() {
        return latitude;
    }

    /**
     * Sets the latitude coordinate.
     *
     * @param latitude The latitude as a string (e.g., "37.7749")
     */
    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    /**
     * Gets the longitude coordinate.
     *
     * @return The longitude as a string
     */
    public String getLongitude() {
        return longitude;
    }

    /**
     * Sets the longitude coordinate.
     *
     * @param longitude The longitude as a string (e.g., "-122.4194")
     */
    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }
}
