package si.bonradar.poti.services.model;

/** Zemljepisna točka v decimalnih stopinjah. */
public record GeoPoint(double lat, double lon) {

    public GeoPoint {
        // zanikan pogoj zavrne tudi NaN
        if (!(lat >= -90 && lat <= 90)) {
            throw new IllegalArgumentException("lat mora biti med -90 in 90: " + lat);
        }
        if (!(lon >= -180 && lon <= 180)) {
            throw new IllegalArgumentException("lon mora biti med -180 in 180: " + lon);
        }
    }

    /** Zračna (haversine) razdalja v metrih. */
    public double distanceTo(GeoPoint other) {
        double latDelta = Math.toRadians(other.lat - lat);
        double lonDelta = Math.toRadians(other.lon - lon);
        double a = Math.pow(Math.sin(latDelta / 2), 2)
                + Math.cos(Math.toRadians(lat)) * Math.cos(Math.toRadians(other.lat))
                * Math.pow(Math.sin(lonDelta / 2), 2);
        return 2 * 6_371_000 * Math.asin(Math.sqrt(a));
    }
}
