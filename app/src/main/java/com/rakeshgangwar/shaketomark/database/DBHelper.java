package com.rakeshgangwar.shaketomark.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

/**
 * Database helper class for managing SQLite database operations.
 *
 * This class extends SQLiteOpenHelper and provides methods for creating,
 * managing, and querying the locations database. It handles the storage and
 * retrieval of GPS coordinates collected through shake gestures.
 *
 * Database Schema:
 * - Database Name: Coordinates.db
 * - Table Name: locations
 * - Columns:
 *   - id (INTEGER PRIMARY KEY AUTOINCREMENT): Unique identifier
 *   - latitude (TEXT): Latitude coordinate as string
 *   - longitude (TEXT): Longitude coordinate as string
 *
 * Usage Example:
 * <pre>
 * DBHelper dbHelper = new DBHelper(context);
 * dbHelper.insertCoordinates("37.7749", "-122.4194");
 * ArrayList<Locations> locations = dbHelper.getAllCoordinates();
 * </pre>
 *
 * @author Rakesh Gangwar
 * @version 1.0
 * @since 2016-09-07
 */
public class DBHelper extends SQLiteOpenHelper {

    /** Name of the SQLite database file */
    public static final String DATABASE_NAME = "Coordinates.db";

    /** Name of the table storing location coordinates */
    public static final String LOCATION_TABLE_NAME = "locations";

    /** Column name for the unique identifier */
    public static final String LOCATION_COLUMN_ID = "id";

    /** Column name for the latitude coordinate */
    public static final String LOCATION_COLUMN_LATITUDE = "latitude";

    /** Column name for the longitude coordinate */
    public static final String LOCATION_COLUMN_LONGITUDE = "longitude";

    /**
     * Constructs a new DBHelper instance.
     *
     * Creates a helper object to create, open, and manage the Coordinates database.
     * The database is created with version 1 and will be created on first access.
     *
     * @param context Application or activity context for database access
     */
    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, 1);
    }

    /**
     * Called when the database is created for the first time.
     *
     * This method creates the locations table with columns for id, latitude, and longitude.
     * The id column is an auto-incrementing primary key.
     *
     * @param db The database instance to execute SQL commands on
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "create table locations " +
                        "(id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,latitude text,longitude text)"
        );
    }

    /**
     * Called when the database needs to be upgraded.
     *
     * Note: There is a bug in this implementation - it drops "contacts" table instead
     * of "locations" table. This should be fixed in future versions.
     *
     * @param db         The database instance
     * @param oldVersion The old database version number
     * @param newVersion The new database version number
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // BUG: Should drop "locations" table, not "contacts" table
        db.execSQL("DROP TABLE IF EXISTS contacts");
        onCreate(db);
    }

    /**
     * Inserts a new set of coordinates into the database.
     *
     * Stores the provided latitude and longitude values as a new row in the
     * locations table. Both coordinates are stored as text strings.
     *
     * @param latitude  The latitude coordinate as a string (e.g., "37.7749")
     * @param longitude The longitude coordinate as a string (e.g., "-122.4194")
     * @return true if insertion was successful, true in all cases currently
     */
    public boolean insertCoordinates(String latitude, String longitude) {
        // Get writable database instance
        SQLiteDatabase sqLiteDatabase = this.getWritableDatabase();

        // Create ContentValues with latitude and longitude
        ContentValues contentValues = new ContentValues();
        contentValues.put("latitude", latitude);
        contentValues.put("longitude", longitude);

        // Insert the values into the locations table
        sqLiteDatabase.insert(LOCATION_TABLE_NAME, null, contentValues);

        return true;
    }

    /**
     * Retrieves all stored location coordinates from the database.
     *
     * Executes a SELECT query to fetch all rows from the locations table and
     * converts them into a list of Locations objects.
     *
     * @return ArrayList of Locations objects containing all stored coordinates
     */
    public ArrayList<Locations> getAllCoordinates() {
        ArrayList<Locations> arrayList = new ArrayList<>();

        // Get readable database instance
        SQLiteDatabase sqLiteDatabase = this.getReadableDatabase();

        // Query all locations from the database
        Cursor cursor = sqLiteDatabase.rawQuery("select * from " + LOCATION_TABLE_NAME, null);

        // Move cursor to first row
        cursor.moveToFirst();

        // Iterate through all rows and create Locations objects
        while (!cursor.isAfterLast()) {
            Locations locations = new Locations();
            locations.setLatitude(cursor.getString(cursor.getColumnIndex(LOCATION_COLUMN_LATITUDE)));
            locations.setLongitude(cursor.getString(cursor.getColumnIndex(LOCATION_COLUMN_LONGITUDE)));
            arrayList.add(locations);
            cursor.moveToNext();
        }

        // Close cursor to prevent memory leaks
        cursor.close();

        return arrayList;
    }
}
