package si.bonradar.poti.services.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class RouteTest {

    private final Place a = new Place(null, null, new GeoPoint(46.05, 14.50));
    private final Place b = new Place(null, null, new GeoPoint(46.06, 14.51));
    private final Instant noon = Instant.parse("2026-12-23T11:00:00Z");

    @Test
    void durationIncludesWaitingBeforeFirstLeg() {
        var route = Route.found(noon, List.of(Leg.bus(a, b, noon.plusSeconds(60), noon.plusSeconds(300), "6")));

        assertEquals(noon.plusSeconds(300), route.arriveAt());
        assertEquals(Duration.ofSeconds(300), route.duration());
    }

    @Test
    void noRouteHasNoTimes() {
        var route = Route.noRoute();

        assertNull(route.departAt());
        assertNull(route.arriveAt());
        assertNull(route.duration());
    }

    @Test
    void foundRouteNeedsLegs() {
        assertThrows(IllegalArgumentException.class, () -> Route.found(noon, List.of()));
    }

    @Test
    void overlappingLegsAreRejected() {
        var first = Leg.walk(a, b, noon, noon.plusSeconds(120), 150);
        var second = Leg.bus(b, a, noon.plusSeconds(60), noon.plusSeconds(300), "6");

        assertThrows(IllegalArgumentException.class, () -> Route.found(noon, List.of(first, second)));
    }
}
