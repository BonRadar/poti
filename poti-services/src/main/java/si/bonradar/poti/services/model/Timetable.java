package si.bonradar.poti.services.model;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** Izsek voznega reda: postaje po identifikatorju in povezave, urejene po času odhoda. */
public record Timetable(Map<String, Stop> stops, List<Connection> connections) {

    public Timetable {
        stops = Map.copyOf(stops);
        connections = connections.stream()
                .sorted(Comparator.comparing(Connection::departAt))
                .toList();
        for (Connection connection : connections) {
            if (!stops.containsKey(connection.fromStopId()) || !stops.containsKey(connection.toStopId())) {
                throw new IllegalArgumentException("Povezava kaže na neznano postajo: " + connection);
            }
        }
    }
}
