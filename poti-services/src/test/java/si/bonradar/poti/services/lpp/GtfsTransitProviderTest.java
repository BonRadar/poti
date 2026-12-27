package si.bonradar.poti.services.lpp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.ws.rs.ProcessingException;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.Test;
import si.bonradar.poti.services.exceptions.UpstreamUnavailableException;
import si.bonradar.poti.services.model.Connection;

class GtfsTransitProviderTest {

    // vožnja t1: A 23:50 → B 24:05 → C 24:20, vozi 28. 12. (pozimi UTC+1)
    private static final Map<String, String> FEED = Map.of(
            "stops.txt", "stop_id,stop_name,stop_lat,stop_lon\na,\"Trg, A\",46.05,14.50\n"
                    + "b,B,46.06,14.51\nc,C,46.07,14.52\n",
            "routes.txt", "route_id,route_short_name\nr,6\n",
            "trips.txt", "route_id,service_id,trip_id\nr,s,t1\n",
            "stop_times.txt", "trip_id,arrival_time,departure_time,stop_id,stop_sequence\n"
                    + "t1,24:05:00,24:06:00,b,2\nt1,23:50:00,23:50:00,a,1\nt1,24:20:00,24:20:00,c,3\n",
            "calendar_dates.txt", "service_id,date,exception_type\ns,20261228,1\n");

    private final Clock clock = Clock.fixed(Instant.parse("2026-12-28T11:00:00Z"), ZoneOffset.UTC);
    private final Instant from = Instant.parse("2026-12-28T22:00:00Z");
    private final Instant until = Instant.parse("2026-12-29T02:00:00Z");

    @Test
    void readsConnectionsAcrossMidnight() {
        var provider = new GtfsTransitProvider(() -> zip(FEED), clock);
        provider.refreshIfStale();

        var timetable = provider.timetable(from, until);

        assertEquals("Trg, A", timetable.stops().get("a").name());
        assertEquals(List.of(
                new Connection("t1/2026-12-28", "6", "a", "b",
                        Instant.parse("2026-12-28T22:50:00Z"), Instant.parse("2026-12-28T23:05:00Z")),
                new Connection("t1/2026-12-28", "6", "b", "c",
                        Instant.parse("2026-12-28T23:06:00Z"), Instant.parse("2026-12-28T23:20:00Z"))),
                timetable.connections());
    }

    @Test
    void isReadyOnlyAfterTimetableIsLoaded() {
        var provider = new GtfsTransitProvider(() -> zip(FEED), clock);
        assertFalse(provider.isReady());

        provider.refreshIfStale();

        assertTrue(provider.isReady());
    }

    @Test
    void returnsOnlyDeparturesInsideTheWindow() {
        var provider = new GtfsTransitProvider(() -> zip(FEED), clock);
        provider.refreshIfStale();

        // naslednji dan po polnoči: vožnja prejšnjega voznega dne, le drugi skok
        var afterMidnight = provider.timetable(Instant.parse("2026-12-28T23:00:00Z"), until);
        var dayWithoutService = provider.timetable(until, until.plusSeconds(3600 * 24));

        assertEquals(1, afterMidnight.connections().size());
        assertEquals(List.of(), dayWithoutService.connections());
    }

    @Test
    void failedDownloadMeansTimetableIsUnavailable() {
        var provider = new GtfsTransitProvider(() -> {
            throw new ProcessingException("timeout");
        }, clock);
        provider.refreshIfStale();

        assertThrows(UpstreamUnavailableException.class, () -> provider.timetable(from, until));
    }

    @Test
    void brokenFileMeansTimetableIsUnavailable() {
        var provider = new GtfsTransitProvider(() -> zip(Map.of("stops.txt", "stop_id\n")), clock);
        provider.refreshIfStale();

        assertThrows(UpstreamUnavailableException.class, () -> provider.timetable(from, until));
    }

    private static File zip(Map<String, String> files) {
        try {
            var file = Files.createTempFile("gtfs", ".zip");
            try (var out = new ZipOutputStream(Files.newOutputStream(file))) {
                for (var entry : files.entrySet()) {
                    out.putNextEntry(new ZipEntry(entry.getKey()));
                    out.write(entry.getValue().getBytes(StandardCharsets.UTF_8));
                }
            }
            return file.toFile();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
