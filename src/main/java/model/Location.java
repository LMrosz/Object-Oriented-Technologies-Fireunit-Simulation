package model;

/** Położenie w układzie WGS-84 (stopnie dziesiętne). */
public record Location(double lat, double lon) {

    private static final double EARTH_RADIUS_KM = 6371.0;

    /** Odległość w linii prostej po powierzchni Ziemi (wzór haversine). */
    public double distanceKm(Location other) {
        var dLat = Math.toRadians(other.lat - lat);
        var dLon = Math.toRadians(other.lon - lon);
        var a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(lat)) * Math.cos(Math.toRadians(other.lat))
                * Math.pow(Math.sin(dLon / 2), 2);
        return 2 * EARTH_RADIUS_KM * Math.asin(Math.sqrt(a));
    }
}
