package si.bonradar.poti.api;

import java.time.Clock;
import java.time.OffsetDateTime;
import si.bonradar.poti.api.model.Route;
import si.bonradar.poti.services.RouteService;
import si.bonradar.poti.services.model.GeoPoint;

public class RoutesResource implements RoutesApi {

    private final RouteService routeService;
    private final Clock clock;

    RoutesResource(RouteService routeService, Clock clock) {
        this.routeService = routeService;
        this.clock = clock;
    }

    @Override
    public Route getRoute(Double originLat, Double originLon, Double destLat, Double destLon,
            OffsetDateTime departAt) {
        var route = routeService.findRoute(new GeoPoint(originLat, originLon),
                new GeoPoint(destLat, destLon), departAt.toInstant());
        return RouteApiMapper.toDto(route, clock.getZone());
    }
}
