package si.bonradar.poti.services.model;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/** En odsek poti: hoja (z dolžino) ali vožnja z eno linijo (z oznako linije). */
public record Leg(TravelMode mode, Place from, Place to, Instant departAt, Instant arriveAt,
        Integer distanceMeters, String line) {

    public Leg {
        Objects.requireNonNull(mode, "mode");
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        Objects.requireNonNull(departAt, "departAt");
        Objects.requireNonNull(arriveAt, "arriveAt");
        if (arriveAt.isBefore(departAt)) {
            throw new IllegalArgumentException("Prihod ne sme biti pred odhodom.");
        }
        if (mode == TravelMode.WALK && (distanceMeters == null || distanceMeters < 0 || line != null)) {
            throw new IllegalArgumentException("Hoja ima nenegativno dolžino in nima linije.");
        }
        if (mode == TravelMode.BUS && (line == null || distanceMeters != null)) {
            throw new IllegalArgumentException("Vožnja ima linijo in nima dolžine.");
        }
    }

    public static Leg walk(Place from, Place to, Instant departAt, Instant arriveAt, int distanceMeters) {
        return new Leg(TravelMode.WALK, from, to, departAt, arriveAt, distanceMeters, null);
    }

    public static Leg bus(Place from, Place to, Instant departAt, Instant arriveAt, String line) {
        return new Leg(TravelMode.BUS, from, to, departAt, arriveAt, null, line);
    }

    public Duration duration() {
        return Duration.between(departAt, arriveAt);
    }
}
