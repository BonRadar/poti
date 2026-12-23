package si.bonradar.poti.services.model;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class GeoPointTest {

    @Test
    void coordinatesOutOfRangeAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new GeoPoint(90.1, 14.5));
        assertThrows(IllegalArgumentException.class, () -> new GeoPoint(46.0, -180.1));
        assertThrows(IllegalArgumentException.class, () -> new GeoPoint(Double.NaN, 14.5));
    }
}
