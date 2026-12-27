package si.bonradar.poti.services;

import jakarta.enterprise.context.ApplicationScoped;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import si.bonradar.poti.services.model.Connection;
import si.bonradar.poti.services.model.GeoPoint;
import si.bonradar.poti.services.model.Leg;
import si.bonradar.poti.services.model.Place;
import si.bonradar.poti.services.model.Route;
import si.bonradar.poti.services.model.Stop;
import si.bonradar.poti.services.model.Timetable;

/**
 * Pot od A do B z najzgodnejšim prihodom: samo hoja ali hoja, ena avtobusna linija in hoja.
 * Prestopanja ni.
 */
@ApplicationScoped
public class RouteService {

    /** Ulice niso ravne, zato zračno razdaljo pomnožimo s tem faktorjem. */
    private static final double DETOUR_FACTOR = 1.3;
    private static final double WALKING_METERS_PER_SECOND = 1.3;
    private static final int MAX_WALK_TO_STOP_METERS = 800;
    private static final int MAX_WALK_ONLY_METERS = 2500;
    private static final Duration SEARCH_WINDOW = Duration.ofHours(2);

    private final TransitProvider transitProvider;

    RouteService(TransitProvider transitProvider) {
        this.transitProvider = transitProvider;
    }

    /** Najdena vožnja: povezava, s katero vstopimo, in povezava, s katero izstopimo. */
    private record Ride(Connection boarding, Connection alighting, Instant arriveAtDestination) {
    }

    public Route findRoute(GeoPoint origin, GeoPoint destination, Instant departAt) {
        var start = new Place(null, null, origin);
        var end = new Place(null, null, destination);
        var timetable = transitProvider.timetable(departAt, departAt.plus(SEARCH_WINDOW));

        int directMeters = walkingMeters(origin, destination);
        Instant walkArrival = directMeters <= MAX_WALK_ONLY_METERS
                ? departAt.plus(walkingTime(directMeters))
                : null;

        var originWalks = walksToStops(timetable, origin);
        var destinationWalks = walksToStops(timetable, destination);
        var ride = findRide(timetable, originWalks, destinationWalks, departAt);

        if (ride != null && (walkArrival == null || ride.arriveAtDestination().isBefore(walkArrival))) {
            return busRoute(timetable, start, end, departAt, ride, originWalks, destinationWalks);
        }
        if (walkArrival != null) {
            return Route.found(departAt, List.of(Leg.walk(start, end, departAt, walkArrival, directMeters)));
        }
        return Route.noRoute();
    }

    /**
     * Enkrat prehodi povezave, urejene po času odhoda (connection scan brez prestopov).
     * Povezave iste vožnje so zato v pravem vrstnem redu.
     */
    private static Ride findRide(Timetable timetable, Map<String, Integer> originWalks,
            Map<String, Integer> destinationWalks, Instant departAt) {
        // za vsako vožnjo, na katero lahko vstopimo: vstop z najkrajšo hojo
        var boardings = new HashMap<String, Connection>();
        Ride best = null;
        for (var connection : timetable.connections()) {
            if (best != null && !connection.departAt().isBefore(best.arriveAtDestination())) {
                break;
            }
            Integer walkToStop = originWalks.get(connection.fromStopId());
            if (walkToStop != null && !departAt.plus(walkingTime(walkToStop)).isAfter(connection.departAt())) {
                var current = boardings.get(connection.tripId());
                if (current == null || walkToStop < originWalks.get(current.fromStopId())) {
                    boardings.put(connection.tripId(), connection);
                }
            }
            var boarding = boardings.get(connection.tripId());
            Integer walkFromStop = destinationWalks.get(connection.toStopId());
            if (boarding != null && walkFromStop != null) {
                var arrival = connection.arriveAt().plus(walkingTime(walkFromStop));
                if (best == null || arrival.isBefore(best.arriveAtDestination())) {
                    best = new Ride(boarding, connection, arrival);
                }
            }
        }
        return best;
    }

    private static Route busRoute(Timetable timetable, Place start, Place end, Instant departAt, Ride ride,
            Map<String, Integer> originWalks, Map<String, Integer> destinationWalks) {
        Stop from = timetable.stops().get(ride.boarding().fromStopId());
        Stop to = timetable.stops().get(ride.alighting().toStopId());
        var legs = new ArrayList<Leg>();

        int before = originWalks.get(from.id());
        if (before > 0) {
            // od doma gremo šele, ko je treba
            var leaveAt = ride.boarding().departAt().minus(walkingTime(before));
            legs.add(Leg.walk(start, from.toPlace(), leaveAt, ride.boarding().departAt(), before));
        }
        legs.add(Leg.bus(from.toPlace(), to.toPlace(), ride.boarding().departAt(),
                ride.alighting().arriveAt(), ride.boarding().line()));
        int after = destinationWalks.get(to.id());
        if (after > 0) {
            legs.add(Leg.walk(to.toPlace(), end, ride.alighting().arriveAt(), ride.arriveAtDestination(), after));
        }
        return Route.found(departAt, legs);
    }

    /** Postaje, do katerih lahko pridemo peš, in dolžina hoje do njih. */
    private static Map<String, Integer> walksToStops(Timetable timetable, GeoPoint point) {
        var walks = new HashMap<String, Integer>();
        for (var stop : timetable.stops().values()) {
            int meters = walkingMeters(point, stop.location());
            if (meters <= MAX_WALK_TO_STOP_METERS) {
                walks.put(stop.id(), meters);
            }
        }
        return walks;
    }

    private static int walkingMeters(GeoPoint from, GeoPoint to) {
        return (int) Math.round(from.distanceTo(to) * DETOUR_FACTOR);
    }

    private static Duration walkingTime(int meters) {
        return Duration.ofSeconds((long) Math.ceil(meters / WALKING_METERS_PER_SECOND));
    }
}
