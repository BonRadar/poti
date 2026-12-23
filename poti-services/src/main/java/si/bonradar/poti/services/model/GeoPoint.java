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
}
