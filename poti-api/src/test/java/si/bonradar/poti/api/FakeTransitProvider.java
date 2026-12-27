package si.bonradar.poti.api;

import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import si.bonradar.poti.services.TransitProvider;
import si.bonradar.poti.services.exceptions.UpstreamUnavailableException;
import si.bonradar.poti.services.model.Connection;
import si.bonradar.poti.services.model.GeoPoint;
import si.bonradar.poti.services.model.Stop;
import si.bonradar.poti.services.model.Timetable;

/** V testih nadomesti GTFS: ena linija med dvema postajama 5 minut po začetku okna. */
@Alternative
@Priority(1)
@ApplicationScoped
public class FakeTransitProvider implements TransitProvider {

    private boolean unavailable;

    void setUnavailable(boolean unavailable) {
        this.unavailable = unavailable;
    }

    @Override
    public boolean isReady() {
        return !unavailable;
    }

    @Override
    public Timetable timetable(Instant from, Instant until) {
        if (unavailable) {
            throw new UpstreamUnavailableException("Vozni red ni na voljo.", null);
        }
        var stops = Map.of(
                "a", new Stop("a", "A", new GeoPoint(46.00, 14.50)),
                "b", new Stop("b", "B", new GeoPoint(46.06, 14.50)));
        return new Timetable(stops, List.of(
                new Connection("t", "6", "a", "b", from.plusSeconds(300), from.plusSeconds(900))));
    }
}
