package com.rakeshgangwar.shaketomark;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Broadcast receiver that automatically starts the ShakeService when the device boots up.
 *
 * This receiver listens for system boot completion events and ensures that the shake
 * detection service starts automatically, providing continuous location tracking even
 * after device reboots.
 *
 * Registered in AndroidManifest.xml to receive:
 * - BOOT_COMPLETED: Standard Android boot completion event
 * - QUICKBOOT_POWERON: Quick boot event on some devices
 *
 * Usage: This class is automatically invoked by the Android system when boot events
 * occur. No manual instantiation is required.
 *
 * @author Rakesh Gangwar
 * @version 1.0
 * @since 2016-09-07
 */
public class BootReceiver extends BroadcastReceiver {

    /**
     * Called when a broadcast is received.
     *
     * Automatically starts the ShakeService to resume shake detection and location
     * tracking after device reboot. This ensures the service runs persistently
     * without requiring user intervention.
     *
     * @param context The Context in which the receiver is running
     * @param intent  The Intent being received (BOOT_COMPLETED or QUICKBOOT_POWERON)
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        // Create intent to start the ShakeService
        Intent serviceIntent = new Intent(context, ShakeService.class);

        // Start the service in the background
        context.startService(serviceIntent);
    }
}
