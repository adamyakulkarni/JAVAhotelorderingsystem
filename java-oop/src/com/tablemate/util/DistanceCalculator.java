package com.tablemate.util;

/**
 * Geospatial distance utility using primitive double math and type casting (Unit 1).
 */
public final class DistanceCalculator {
    private static final double EARTH_RADIUS_KM = 6371.0;

    private DistanceCalculator() {}

    public static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.pow(Math.sin(dLat / 2.0), 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.pow(Math.sin(dLon / 2.0), 2);
        double rawKm = EARTH_RADIUS_KM * (2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a)));
        // Explicit primitive casting to round to 2 decimal places
        return ((int) Math.round(rawKm * 100.0)) / 100.0;
    }
}
