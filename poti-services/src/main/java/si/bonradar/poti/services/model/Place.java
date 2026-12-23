package si.bonradar.poti.services.model;

import java.util.Objects;

/** Točka na poti. {@code name} in {@code stopId} sta lahko {@code null}, če točka ni postaja. */
public record Place(String name, String stopId, GeoPoint location) {

    public Place {
        Objects.requireNonNull(location, "location");
    }
}
