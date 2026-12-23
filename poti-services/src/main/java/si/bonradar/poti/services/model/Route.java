package si.bonradar.poti.services.model;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Rezultat iskanja poti. Pri {@code NO_ROUTE} ni odhoda in ni odsekov.
 * {@code departAt} je odhod iz izhodišča, zato trajanje vključuje tudi čakanje na avtobus.
 */
public record Route(RouteStatus status, Instant departAt, List<Leg> legs) {

    public Route {
        Objects.requireNonNull(status, "status");
        legs = List.copyOf(legs);
        if (status == RouteStatus.NO_ROUTE && (departAt != null || !legs.isEmpty())) {
            throw new IllegalArgumentException("NO_ROUTE nima odhoda in odsekov.");
        }
        if (status == RouteStatus.OK) {
            if (departAt == null || legs.isEmpty()) {
                throw new IllegalArgumentException("Najdena pot ima odhod in vsaj en odsek.");
            }
            Instant previousArrival = departAt;
            for (Leg leg : legs) {
                if (leg.departAt().isBefore(previousArrival)) {
                    throw new IllegalArgumentException("Odseki si morajo slediti v času.");
                }
                previousArrival = leg.arriveAt();
            }
        }
    }

    public static Route found(Instant departAt, List<Leg> legs) {
        return new Route(RouteStatus.OK, departAt, legs);
    }

    public static Route noRoute() {
        return new Route(RouteStatus.NO_ROUTE, null, List.of());
    }

    /** Prihod na cilj ali {@code null}, če poti ni. */
    public Instant arriveAt() {
        return legs.isEmpty() ? null : legs.getLast().arriveAt();
    }

    /** Skupno trajanje ali {@code null}, če poti ni. */
    public Duration duration() {
        return legs.isEmpty() ? null : Duration.between(departAt, arriveAt());
    }
}
