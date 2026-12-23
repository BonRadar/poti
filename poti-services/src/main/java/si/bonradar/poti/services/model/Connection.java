package si.bonradar.poti.services.model;

import java.time.Instant;
import java.util.Objects;

/** En skok vožnje med zaporednima postajama. */
public record Connection(String tripId, String line, String fromStopId, String toStopId,
        Instant departAt, Instant arriveAt) {

    public Connection {
        Objects.requireNonNull(tripId, "tripId");
        Objects.requireNonNull(line, "line");
        Objects.requireNonNull(fromStopId, "fromStopId");
        Objects.requireNonNull(toStopId, "toStopId");
        Objects.requireNonNull(departAt, "departAt");
        Objects.requireNonNull(arriveAt, "arriveAt");
        if (arriveAt.isBefore(departAt)) {
            throw new IllegalArgumentException("Prihod ne sme biti pred odhodom.");
        }
    }
}
