package si.bonradar.poti.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class RoutesResourceTest {

    // izhodišče ob postaji A, cilj ob postaji B (glej FakeTransitProvider)
    private static final Map<String, String> VALID_QUERY = Map.of(
            "originLat", "45.999", "originLon", "14.50",
            "destLat", "46.061", "destLon", "14.50",
            "departAt", "2026-12-28T12:00:00+01:00");

    @Inject
    FakeTransitProvider transitProvider;

    @AfterEach
    void restoreProvider() {
        transitProvider.setUnavailable(false);
    }

    @Test
    void returnsRouteWithBus() {
        given().queryParams(VALID_QUERY)
            .when().get("/api/v1/routes")
            .then().statusCode(200)
            .contentType("application/json")
            .body("status", equalTo("OK"))
            .body("departAt", equalTo("2026-12-28T12:00:00+01:00"))
            .body("legs.mode", contains("WALK", "BUS", "WALK"))
            .body("legs[1].line", equalTo("6"))
            .body("legs[1].from.stopId", equalTo("a"))
            .body("legs[1].departAt", equalTo("2026-12-28T12:05:00+01:00"))
            // prazna polja se ne izpišejo
            .body("legs[0]", not(hasKey("line")))
            .body("legs[1]", not(hasKey("distanceMeters")));
    }

    @Test
    void unreachableDestinationReturns200WithNoRoute() {
        given().queryParams(withParam("destLat", "46.5"))
            .when().get("/api/v1/routes")
            .then().statusCode(200)
            .body("status", equalTo("NO_ROUTE"))
            .body("$", not(hasKey("legs")))
            .body("$", not(hasKey("departAt")));
    }

    @Test
    void missingParametersReturn422WithAllViolations() {
        given().when().get("/api/v1/routes")
            .then().statusCode(422)
            .contentType("application/problem+json")
            .body("errors.pointer",
                    containsInAnyOrder("originLat", "originLon", "destLat", "destLon", "departAt"));
    }

    @Test
    void malformedDepartureTimeReturns400() {
        given().queryParams(withParam("departAt", "jutri"))
            .when().get("/api/v1/routes")
            .then().statusCode(400)
            .contentType("application/problem+json");
    }

    @Test
    void unavailableTimetableReturns502() {
        transitProvider.setUnavailable(true);

        given().queryParams(VALID_QUERY)
            .when().get("/api/v1/routes")
            .then().statusCode(502)
            .contentType("application/problem+json")
            .body("type", equalTo("https://api.bonradar.si/problems/upstream-unavailable"));
    }

    private static Map<String, String> withParam(String name, String value) {
        var query = new HashMap<>(VALID_QUERY);
        query.put(name, value);
        return query;
    }
}
