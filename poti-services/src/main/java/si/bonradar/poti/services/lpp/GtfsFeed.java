package si.bonradar.poti.services.lpp;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipFile;
import si.bonradar.poti.services.model.Connection;
import si.bonradar.poti.services.model.GeoPoint;
import si.bonradar.poti.services.model.Stop;
import si.bonradar.poti.services.model.Timetable;

/** Prebrana datoteka GTFS v pomnilniku. */
final class GtfsFeed {

    private static final ZoneId ZONE = ZoneId.of("Europe/Ljubljana");

    /** Postanek vožnje; časa sta v sekundah od začetka voznega dne. */
    private record StopTime(int sequence, String stopId, int arrival, int departure) {
    }

    private record Trip(String id, String line, List<StopTime> stopTimes) {
    }

    private final Map<String, Stop> stops;
    /** Za vsak datum vožnje, ki takrat vozijo. */
    private final Map<LocalDate, List<Trip>> tripsByDate;

    private GtfsFeed(Map<String, Stop> stops, Map<LocalDate, List<Trip>> tripsByDate) {
        this.stops = stops;
        this.tripsByDate = tripsByDate;
    }

    static GtfsFeed read(Path file) throws IOException {
        try (var zip = new ZipFile(file.toFile())) {
            var stops = new HashMap<String, Stop>();
            CsvTable.read(zip, "stops.txt", row -> stops.put(row.apply("stop_id"),
                    new Stop(row.apply("stop_id"), row.apply("stop_name"), new GeoPoint(
                            Double.parseDouble(row.apply("stop_lat")),
                            Double.parseDouble(row.apply("stop_lon"))))));

            var lines = new HashMap<String, String>();
            CsvTable.read(zip, "routes.txt",
                    row -> lines.put(row.apply("route_id"), row.apply("route_short_name")));

            var trips = new HashMap<String, Trip>();
            var tripsByService = new HashMap<String, List<Trip>>();
            CsvTable.read(zip, "trips.txt", row -> {
                var trip = new Trip(row.apply("trip_id"), lines.get(row.apply("route_id")), new ArrayList<>());
                trips.put(trip.id(), trip);
                tripsByService.computeIfAbsent(row.apply("service_id"), id -> new ArrayList<>()).add(trip);
            });

            CsvTable.read(zip, "stop_times.txt", row -> trips.get(row.apply("trip_id")).stopTimes().add(
                    new StopTime(Integer.parseInt(row.apply("stop_sequence")),
                            // isti niz kot v postajah, da se ne podvaja v pomnilniku
                            stops.get(row.apply("stop_id")).id(),
                            seconds(row.apply("arrival_time")),
                            seconds(row.apply("departure_time")))));
            trips.values().forEach(trip -> trip.stopTimes().sort(Comparator.comparingInt(StopTime::sequence)));

            // LPP nima calendar.txt: vozni dnevi so našteti v calendar_dates.txt (exception_type 1)
            var tripsByDate = new HashMap<LocalDate, List<Trip>>();
            CsvTable.read(zip, "calendar_dates.txt", row -> {
                if (row.apply("exception_type").equals("1")) {
                    var date = LocalDate.parse(row.apply("date"), DateTimeFormatter.BASIC_ISO_DATE);
                    tripsByDate.computeIfAbsent(date, d -> new ArrayList<>())
                            .addAll(tripsByService.getOrDefault(row.apply("service_id"), List.of()));
                }
            });
            return new GtfsFeed(stops, tripsByDate);
        }
    }

    Timetable timetable(Instant from, Instant until) {
        var connections = new ArrayList<Connection>();
        // dan prej: vožnja s časom nad 24:00 pripada prejšnjemu voznemu dnevu
        var first = LocalDate.ofInstant(from, ZONE).minusDays(1);
        var last = LocalDate.ofInstant(until, ZONE);
        for (var date = first; !date.isAfter(last); date = date.plusDays(1)) {
            // po GTFS se časi štejejo od "poldne minus 12 ur", kar je pravilno tudi ob premiku ure
            var dayStart = date.atTime(12, 0).atZone(ZONE).toInstant().minusSeconds(12 * 3600);
            for (var trip : tripsByDate.getOrDefault(date, List.of())) {
                addConnections(connections, trip, date, dayStart, from, until);
            }
        }
        return new Timetable(stops, connections);
    }

    private static void addConnections(List<Connection> connections, Trip trip, LocalDate date,
            Instant dayStart, Instant from, Instant until) {
        var stopTimes = trip.stopTimes();
        for (int i = 1; i < stopTimes.size(); i++) {
            var departAt = dayStart.plusSeconds(stopTimes.get(i - 1).departure());
            if (!departAt.isBefore(from) && departAt.isBefore(until)) {
                // ista vožnja na različne dni mora imeti različen identifikator
                connections.add(new Connection(trip.id() + "/" + date, trip.line(),
                        stopTimes.get(i - 1).stopId(), stopTimes.get(i).stopId(),
                        departAt, dayStart.plusSeconds(stopTimes.get(i).arrival())));
            }
        }
    }

    /** "25:10:00" → sekunde; ure so lahko 24 ali več. */
    private static int seconds(String time) {
        var parts = time.split(":");
        return Integer.parseInt(parts[0]) * 3600 + Integer.parseInt(parts[1]) * 60 + Integer.parseInt(parts[2]);
    }
}
