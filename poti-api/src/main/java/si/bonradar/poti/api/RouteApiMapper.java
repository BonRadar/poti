package si.bonradar.poti.api;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import si.bonradar.poti.api.model.Leg;
import si.bonradar.poti.api.model.Place;
import si.bonradar.poti.api.model.Route;
import si.bonradar.poti.api.model.RouteStatus;
import si.bonradar.poti.api.model.TravelMode;

/** Preslikava domene v DTO iz pogodbe. Časi so izraženi v podanem časovnem pasu. */
final class RouteApiMapper {

    private RouteApiMapper() {
    }

    static Route toDto(si.bonradar.poti.services.model.Route route, ZoneId zone) {
        var dto = new Route().status(RouteStatus.valueOf(route.status().name()));
        if (route.status() == si.bonradar.poti.services.model.RouteStatus.NO_ROUTE) {
            // generiran DTO ima privzeto prazen seznam, pogodba pa pravi, da polja ni
            return dto.legs(null);
        }
        return dto.departAt(time(route.departAt(), zone))
                .arriveAt(time(route.arriveAt(), zone))
                .durationSeconds((int) route.duration().toSeconds())
                .legs(route.legs().stream().map(leg -> toDto(leg, zone)).toList());
    }

    private static Leg toDto(si.bonradar.poti.services.model.Leg leg, ZoneId zone) {
        return new Leg()
                .mode(TravelMode.valueOf(leg.mode().name()))
                .from(toDto(leg.from()))
                .to(toDto(leg.to()))
                .departAt(time(leg.departAt(), zone))
                .arriveAt(time(leg.arriveAt(), zone))
                .durationSeconds((int) leg.duration().toSeconds())
                .distanceMeters(leg.distanceMeters())
                .line(leg.line());
    }

    private static Place toDto(si.bonradar.poti.services.model.Place place) {
        return new Place()
                .name(place.name())
                .stopId(place.stopId())
                .lat(place.location().lat())
                .lon(place.location().lon());
    }

    private static OffsetDateTime time(Instant instant, ZoneId zone) {
        return instant.atZone(zone).toOffsetDateTime();
    }
}
