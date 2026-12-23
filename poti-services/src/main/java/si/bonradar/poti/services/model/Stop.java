package si.bonradar.poti.services.model;

import java.util.Objects;

/** Avtobusna postaja. */
public record Stop(String id, String name, GeoPoint location) {

    public Stop {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(location, "location");
    }

    public Place toPlace() {
        return new Place(name, id, location);
    }
}
