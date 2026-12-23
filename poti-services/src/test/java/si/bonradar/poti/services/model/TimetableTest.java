package si.bonradar.poti.services.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class TimetableTest {

    private final Instant noon = Instant.parse("2026-12-23T11:00:00Z");
    private final Map<String, Stop> stops = Map.of(
            "a", new Stop("a", "A", new GeoPoint(46.05, 14.50)),
            "b", new Stop("b", "B", new GeoPoint(46.06, 14.51)));

    @Test
    void connectionsAreSortedByDeparture() {
        var later = new Connection("2", "6", "a", "b", noon.plusSeconds(600), noon.plusSeconds(900));
        var earlier = new Connection("1", "6", "a", "b", noon, noon.plusSeconds(300));

        var timetable = new Timetable(stops, List.of(later, earlier));

        assertEquals(List.of(earlier, later), timetable.connections());
    }

    @Test
    void unknownStopIsRejected() {
        var connection = new Connection("1", "6", "a", "x", noon, noon);

        assertThrows(IllegalArgumentException.class, () -> new Timetable(stops, List.of(connection)));
    }
}
