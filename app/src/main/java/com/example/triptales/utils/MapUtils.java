package com.example.triptales.utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Utility class to open locations and routes directly in Google Maps application or browser.
 * This eliminates the requirement for a Google Maps SDK API Key or billing configuration.
 */
public class MapUtils {

    /**
     * Opens either a custom Google Maps web link (maps.app.goo.gl or google.com/maps)
     * or searches by location name if link is empty or invalid.
     */
    public static void openMapLinkOrLocation(Context context, String mapLink, String locationName) {
        if (context == null) return;
        if (mapLink != null && !mapLink.trim().isEmpty() &&
                (mapLink.startsWith("http://") || mapLink.startsWith("https://") || mapLink.startsWith("geo:"))) {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(mapLink.trim()));
                intent.setPackage("com.google.android.apps.maps");
                if (intent.resolveActivity(context.getPackageManager()) != null) {
                    context.startActivity(intent);
                    return;
                }
                // fallback to browser
                context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(mapLink.trim())));
                return;
            } catch (Exception ignored) {}
        }
        openLocationInMaps(context, locationName);
    }

    /**
     * Opens a specific location or tourist attraction in Google Maps.
     */
    public static void openLocationInMaps(Context context, String locationName) {
        if (context == null || locationName == null || locationName.trim().isEmpty()) {
            return;
        }
        try {
            String query = URLEncoder.encode(locationName.trim(), StandardCharsets.UTF_8.toString());
            Uri gmmIntentUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=" + query);
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");

            if (mapIntent.resolveActivity(context.getPackageManager()) != null) {
                context.startActivity(mapIntent);
            } else {
                // Fallback to any browser
                Intent webIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                context.startActivity(webIntent);
            }
        } catch (Exception e) {
            Toast.makeText(context, "Unable to open maps: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Opens full turn-by-turn route directions from origin to destination with optional intermediate waypoints.
     */
    public static void openRouteInMaps(Context context, String origin, String destination, List<String> waypoints) {
        if (context == null || destination == null || destination.trim().isEmpty()) {
            return;
        }
        try {
            StringBuilder urlBuilder = new StringBuilder("https://www.google.com/maps/dir/?api=1");

            if (origin != null && !origin.trim().isEmpty()) {
                urlBuilder.append("&origin=").append(URLEncoder.encode(origin.trim(), StandardCharsets.UTF_8.toString()));
            }

            urlBuilder.append("&destination=").append(URLEncoder.encode(destination.trim(), StandardCharsets.UTF_8.toString()));

            if (waypoints != null && !waypoints.isEmpty()) {
                StringBuilder waypointsBuilder = new StringBuilder();
                for (int i = 0; i < waypoints.size(); i++) {
                    String wp = waypoints.get(i).trim();
                    if (!wp.isEmpty()) {
                        if (waypointsBuilder.length() > 0) {
                            waypointsBuilder.append("|");
                        }
                        waypointsBuilder.append(wp);
                    }
                }
                if (waypointsBuilder.length() > 0) {
                    urlBuilder.append("&waypoints=").append(URLEncoder.encode(waypointsBuilder.toString(), StandardCharsets.UTF_8.toString()));
                }
            }

            Uri mapUri = Uri.parse(urlBuilder.toString());
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, mapUri);
            mapIntent.setPackage("com.google.android.apps.maps");

            if (mapIntent.resolveActivity(context.getPackageManager()) != null) {
                context.startActivity(mapIntent);
            } else {
                Intent webIntent = new Intent(Intent.ACTION_VIEW, mapUri);
                context.startActivity(webIntent);
            }
        } catch (Exception e) {
            Toast.makeText(context, "Unable to open route: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
