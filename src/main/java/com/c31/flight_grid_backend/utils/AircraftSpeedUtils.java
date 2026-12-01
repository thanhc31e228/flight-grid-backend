package com.c31.flight_grid_backend.utils;

import com.c31.flight_grid_backend.model.Point;

import java.util.List;

public final class AircraftSpeedUtils {

    private static final double EARTH_RADIUS_M = 6_371_000.0;

    // Thời gian giữa 2 point trong chế độ live
    public static final double SEGMENT_DURATION_SECONDS = 30.0;

    private AircraftSpeedUtils() {
    }

    /**
     * Tính khoảng cách giữa 2 point, đơn vị mét.
     */
    public static double calculateDistance(
            Point from,
            Point to
    ) {
        double lat1 = Math.toRadians(from.getLat());
        double lat2 = Math.toRadians(to.getLat());

        double deltaLat = Math.toRadians(
                to.getLat() - from.getLat()
        );

        double deltaLng = Math.toRadians(
                to.getLng() - from.getLng()
        );

        double a =
                Math.pow(Math.sin(deltaLat / 2), 2)
                        + Math.cos(lat1)
                        * Math.cos(lat2)
                        * Math.pow(Math.sin(deltaLng / 2), 2);

        a = Math.max(0.0, Math.min(1.0, a));

        double c = 2 * Math.atan2(
                Math.sqrt(a),
                Math.sqrt(1 - a)
        );

        return EARTH_RADIUS_M * c;
    }

    /**
     * Tính tốc độ giữa 2 point, đơn vị m/s.
     */
    public static double calculateSpeed(
            Point from,
            Point to
    ) {
        if (from == null || to == null) {
            return 0.0;
        }

        double distance = calculateDistance(from, to);

        return distance / SEGMENT_DURATION_SECONDS;
    }

    /**
     * Tính tốc độ theo 2 point cuối cùng.
     */
    public static double calculateSpeed(
            List<Point> points
    ) {
        if (points == null || points.size() < 2) {
            return 0.0;
        }

        int size = points.size();

        Point previousPoint = points.get(size - 2);
        Point currentPoint = points.get(size - 1);

        return calculateSpeed(
                previousPoint,
                currentPoint
        );
    }
}