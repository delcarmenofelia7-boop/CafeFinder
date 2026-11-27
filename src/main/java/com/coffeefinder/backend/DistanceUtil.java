package com.coffeefinder.backend;

/**
 * Direct (great-circle) distance using the Haversine formula.
 * This is NOT walking or driving distance. It ignores roads, paths and barriers.
 * Keep R identical to the frontend haversineDistance() (6371 km).
 */
public final class DistanceUtil {

    public static final double EARTH_RADIUS_KM = 6371.0;

    private DistanceUtil() {}

    public static boolean isValidCoordinate(double lat, double lon) {
        return !Double.isNaN(lat) && !Double.isNaN(lon)
                && !Double.isInfinite(lat) && !Double.isInfinite(lon)
                && lat >= -90 && lat <= 90
                && lon >= -180 && lon <= 180;
    }

    /** Returns the direct distance in kilometers. Throws IllegalArgumentException on invalid input. */
    public static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        if (!isValidCoordinate(lat1, lon1) || !isValidCoordinate(lat2, lon2)) {
            throw new IllegalArgumentException("Invalid coordinates");
        }
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
       double a = Math.pow(Math.sin(dLat / 2), 2)
        + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
        * Math.pow(Math.sin(dLon / 2), 2);
a = Math.min(1.0, Math.max(0.0, a)); // guard against floating-point drift   <-- NEW
double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }

    /** Under 1 km shows meters ("350 m"), otherwise kilometers ("1.25 km"). */
    public static String format(double km) {
        if (km < 1.0) return Math.round(km * 1000) + " m";
        return String.format(java.util.Locale.US, "%.2f km", km);
    }
}