package si.bonradar.poti.services;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import si.bonradar.poti.services.model.Connection;
import si.bonradar.poti.services.model.GeoPoint;
import si.bonradar.poti.services.model.Leg;
import si.bonradar.poti.services.model.Route;
import si.bonradar.poti.services.model.RouteStatus;
import si.bonradar.poti.services.model.Stop;
import si.bonradar.poti.services.model.Timetable;
import si.bonradar.poti.services.model.TravelMode;

class RouteServiceTest {

    private static final Instant NOON = Instant.parse("2026-12-28T11:00:00Z");
    // postaje so na istem poldnevniku; 0,01° širine je okoli 1,1 km
    private static final Map<String, Stop> STOPS = Map.of(
            "a", new Stop("a", "A", new GeoPoint(46.00, 14.50)),
            "b", new Stop("b", "B", new GeoPoint(46.03, 14.50)),
            "c", new Stop("c", "C", new GeoPoint(46.06, 14.50)));

    private final GeoPoint nearA = new GeoPoint(45.999, 14.50);
    private final GeoPoint nearC = new GeoPoint(46.061, 14.50);

    @Test
    void takesBusAndWalksAtBothEnds() {
        var route = find(nearA, nearC,
                connection("t", "6", "a", "b", 300, 600), connection("t", "6", "b", "c", 600, 900));

        assertEquals(List.of(TravelMode.WALK, TravelMode.BUS, TravelMode.WALK), modes(route));
        var bus = route.legs().get(1);
        assertEquals("a", bus.from().stopId());
        assertEquals("c", bus.to().stopId());
        assertEquals(NOON.plusSeconds(900), bus.arriveAt());
        assertEquals(NOON, route.departAt());
        // od doma gremo tik pred avtobusom
        assertEquals(bus.departAt(), route.legs().getFirst().arriveAt());
    }

    @Test
    void choosesEarliestArrivalNotEarliestDeparture() {
        var route = find(nearA, nearC,
                connection("slow", "1", "a", "c", 200, 1500), connection("fast", "2", "a", "c", 400, 900));

        assertEquals("2", route.legs().get(1).line());
    }

    @Test
    void skipsBusThatCannotBeReachedInTime() {
        // do postaje je okoli 110 s hoje
        var route = find(nearA, nearC,
                connection("gone", "1", "a", "c", 60, 500), connection("next", "2", "a", "c", 600, 1200));

        assertEquals("2", route.legs().get(1).line());
    }

    @Test
    void shortDistanceIsWalked() {
        var route = find(nearA, new GeoPoint(46.001, 14.50));

        assertEquals(List.of(TravelMode.WALK), modes(route));
        assertEquals(289, route.legs().getFirst().distanceMeters());
    }

    @Test
    void busInWrongDirectionGivesNoRoute() {
        var route = find(nearA, nearC, connection("back", "6", "c", "a", 300, 900));

        assertEquals(RouteStatus.NO_ROUTE, route.status());
    }

    @Test
    void transferIsNotSupported() {
        var route = find(nearA, nearC,
                connection("first", "1", "a", "b", 300, 600), connection("second", "2", "b", "c", 700, 900));

        assertEquals(RouteStatus.NO_ROUTE, route.status());
    }

    private static Route find(GeoPoint origin, GeoPoint destination, Connection... connections) {
        var provider = new TransitProvider() {
            @Override
            public Timetable timetable(Instant from, Instant until) {
                return new Timetable(STOPS, List.of(connections));
            }

            @Override
            public boolean isReady() {
                return true;
            }
        };
        return new RouteService(provider).findRoute(origin, destination, NOON);
    }

    private static Connection connection(String trip, String line, String from, String to,
            int departSeconds, int arriveSeconds) {
        return new Connection(trip, line, from, to,
                NOON.plusSeconds(departSeconds), NOON.plusSeconds(arriveSeconds));
    }

    private static List<TravelMode> modes(Route route) {
        return route.legs().stream().map(Leg::mode).toList();
    }
}
