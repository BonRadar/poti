package si.bonradar.poti.services.lpp;

import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;
import si.bonradar.poti.services.TransitProvider;
import si.bonradar.poti.services.exceptions.UpstreamUnavailableException;
import si.bonradar.poti.services.model.Timetable;

/** Vozni red iz datoteke GTFS, ki jo prenese ob zagonu in nato osvežuje. */
@ApplicationScoped
public class GtfsTransitProvider implements TransitProvider {

    private static final Logger LOG = Logger.getLogger(GtfsTransitProvider.class);
    private static final Duration MAX_AGE = Duration.ofHours(24);

    private final LppClient client;
    private final Clock clock;

    // volatile: piše nit razporejevalnika, berejo niti zahtevkov
    private volatile GtfsFeed feed;
    private Instant loadedAt;

    GtfsTransitProvider(@RestClient LppClient client, Clock clock) {
        this.client = client;
        this.clock = clock;
    }

    @Override
    public Timetable timetable(Instant from, Instant until) {
        var current = feed;
        if (current == null) {
            throw new UpstreamUnavailableException("Vozni red še ni naložen.", null);
        }
        return current.timetable(from, until);
    }

    @Override
    public boolean isReady() {
        return feed != null;
    }

    /**
     * Prvič teče ob zagonu. Pogosto preverjanje poskrbi, da se neuspešen prenos hitro ponovi;
     * prenese pa le, če podatkov ni ali so starejši od enega dne.
     */
    @Scheduled(every = "{bonradar.gtfs.check-interval}", concurrentExecution = Scheduled.ConcurrentExecution.SKIP)
    void refreshIfStale() {
        if (feed != null && clock.instant().isBefore(loadedAt.plus(MAX_AGE))) {
            return;
        }
        try {
            var file = client.downloadGtfs().toPath();
            try {
                feed = GtfsFeed.read(file);
                loadedAt = clock.instant();
                LOG.info("Vozni red LPP je naložen.");
            } finally {
                Files.deleteIfExists(file);
            }
        } catch (IOException | RuntimeException e) {
            // obdržimo zadnje uspešno prebrane podatke
            LOG.warn("Osvežitev voznega reda LPP ni uspela.", e);
        }
    }
}
