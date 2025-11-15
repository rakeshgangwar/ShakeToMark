package com.rakeshgangwar.shaketomark;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

/**
 * Shake detection class that monitors accelerometer sensor data to detect shake gestures.
 *
 * This class implements the SensorEventListener interface to receive accelerometer sensor events
 * and applies a shake detection algorithm based on gravitational force calculations. The algorithm
 * calculates the total G-force from X, Y, and Z accelerometer values and triggers a shake event
 * when the force exceeds a predefined threshold.
 *
 * Algorithm Details:
 * 1. Receives raw accelerometer data (X, Y, Z axes in m/s²)
 * 2. Normalizes values to gravitational force (G-force)
 * 3. Calculates total force: sqrt(gX² + gY² + gZ²)
 * 4. Triggers shake when force > SHAKE_THRESHOLD_GRAVITY (2.7G)
 * 5. Implements debouncing to prevent multiple rapid triggers
 * 6. Resets shake count after period of inactivity
 *
 * @author Rakesh Gangwar
 * @version 1.0
 * @since 2016-09-07
 */
public class ShakeDetection implements SensorEventListener {

    /**
     * Minimum gravitational force required to trigger a shake event.
     * Value of 2.7 represents 2.7 times Earth's gravity (2.7G).
     * Increase this value to make shake detection less sensitive.
     */
    private static final float SHAKE_THRESHOLD_GRAVITY = 2.7F;

    /**
     * Minimum time in milliseconds between consecutive shake detections (debouncing).
     * Prevents multiple rapid triggers from a single shake gesture.
     */
    private static final int SHAKE_SLOP_TIME_MS = 500;

    /**
     * Time in milliseconds after which the shake count is reset to zero.
     * If no shake is detected within this time, the count starts over.
     */
    private static final int SHAKE_COUNT_RESET_TIME_MS = 3000;

    /** Listener that receives shake event callbacks */
    private OnShakeListener mListener;

    /** Timestamp of the last detected shake event */
    private long mShakeTimestamp;

    /** Counter for the number of consecutive shakes detected */
    private int mShakeCount;

    /**
     * Sets the listener that will receive shake event callbacks.
     *
     * @param listener The OnShakeListener implementation to be notified of shake events
     */
    public void setOnShakeListener(OnShakeListener listener) {
        this.mListener = listener;
    }

    /**
     * Interface for receiving shake detection events.
     */
    public interface OnShakeListener {
        /**
         * Called when a shake gesture is detected.
         *
         * @param count The number of consecutive shakes detected
         */
        void onShake(int count);
    }

    /**
     * Called when sensor values have changed.
     *
     * Performs shake detection algorithm by calculating G-force from accelerometer data
     * and triggering callback when threshold is exceeded.
     *
     * @param event The SensorEvent containing accelerometer data with X, Y, Z values
     */
    @Override
    public void onSensorChanged(SensorEvent event) {
        // Only process if listener is registered
        if (mListener != null) {
            // Extract accelerometer values (in m/s²)
            float x = event.values[0];  // X-axis acceleration
            float y = event.values[1];  // Y-axis acceleration
            float z = event.values[2];  // Z-axis acceleration

            // Normalize to G-force (divide by Earth's gravity: 9.81 m/s²)
            float gX = x / SensorManager.GRAVITY_EARTH;
            float gY = y / SensorManager.GRAVITY_EARTH;
            float gZ = z / SensorManager.GRAVITY_EARTH;

            // Calculate total G-force using Euclidean distance: sqrt(x² + y² + z²)
            Float f = Float.valueOf(gX * gX + gY * gY + gZ * gZ);
            Double d = Math.sqrt(f.doubleValue());
            float gForce = d.floatValue();

            // Check if the calculated force exceeds the shake threshold
            if (gForce > SHAKE_THRESHOLD_GRAVITY) {
                final long now = System.currentTimeMillis();

                // Debouncing: Ignore shake if it's too soon after the last one
                if (mShakeTimestamp + SHAKE_SLOP_TIME_MS > now) {
                    return;
                }

                // Reset shake count if too much time has passed
                if (mShakeTimestamp + SHAKE_COUNT_RESET_TIME_MS < now) {
                    mShakeCount = 0;
                }

                // Update timestamp and increment shake count
                mShakeTimestamp = now;
                mShakeCount++;

                // Notify the listener of the shake event
                mListener.onShake(mShakeCount);
            }
        }
    }

    /**
     * Called when the accuracy of the registered sensor has changed.
     * Not used in this implementation.
     *
     * @param sensor   The Sensor whose accuracy has changed
     * @param accuracy The new accuracy of the sensor
     */
    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // No action needed for shake detection
    }
}
