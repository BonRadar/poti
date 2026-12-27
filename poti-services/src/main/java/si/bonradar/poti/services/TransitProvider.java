package si.bonradar.poti.services;

import java.time.Instant;
import si.bonradar.poti.services.exceptions.UpstreamUnavailableException;
import si.bonradar.poti.services.model.Timetable;

/** Vrata do voznega reda. Izvedba bere datoteko GTFS (ADR-0005). */
public interface TransitProvider {

    /**
     * Vrne vse postaje in povezave z odhodom med {@code from} (vključno) in {@code until} (izključno).
     *
     * @throws UpstreamUnavailableException če vozni red ni na voljo
     */
    Timetable timetable(Instant from, Instant until);

    /** Ali je vozni red naložen. Ne sme klicati zunanjih storitev, ker ga uporablja readiness. */
    boolean isReady();
}
