package si.bonradar.poti.api.health;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;
import si.bonradar.poti.services.TransitProvider;

/** Storitev ni pripravljena, dokler vozni red ni naložen (ADR-0005). */
@Readiness
@ApplicationScoped
public class TimetableCheck implements HealthCheck {

    private final TransitProvider transitProvider;

    TimetableCheck(TransitProvider transitProvider) {
        this.transitProvider = transitProvider;
    }

    @Override
    public HealthCheckResponse call() {
        return HealthCheckResponse.named("timetable")
                .status(transitProvider.isReady())
                .build();
    }
}
