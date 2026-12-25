package si.bonradar.poti.api;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.time.OffsetDateTime;
import si.bonradar.poti.api.model.Route;

public class RoutesResource implements RoutesApi {

    @Override
    public Route getRoute(Double originLat, Double originLon, Double destLat, Double destLon,
            OffsetDateTime departAt) {
        // začasno, dokler vir ne uporabi RouteService
        throw new WebApplicationException(Response.Status.NOT_IMPLEMENTED);
    }
}
