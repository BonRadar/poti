package si.bonradar.poti.services.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class LegTest {

    private final Place a = new Place(null, null, new GeoPoint(46.05, 14.50));
    private final Place b = new Place("Bavarski dvor", "1", new GeoPoint(46.06, 14.51));
    private final Instant noon = Instant.parse("2026-12-23T11:00:00Z");

    @Test
    void durationIsTimeBetweenDepartureAndArrival() {
        var leg = Leg.walk(a, b, noon, noon.plusSeconds(90), 100);

        assertEquals(Duration.ofSeconds(90), leg.duration());
    }

    @Test
    void arrivalBeforeDepartureIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> Leg.bus(a, b, noon, noon.minusSeconds(1), "6"));
    }

    @Test
    void walkNeedsNonNegativeDistance() {
        assertThrows(IllegalArgumentException.class, () -> Leg.walk(a, b, noon, noon, -1));
    }

    @Test
    void busNeedsLine() {
        assertThrows(IllegalArgumentException.class, () -> Leg.bus(a, b, noon, noon, null));
    }
}
