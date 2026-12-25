package si.bonradar.poti.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.equalTo;

import io.quarkus.test.junit.QuarkusTest;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

@QuarkusTest
class RoutesResourceTest {

    private static final Map<String, String> VALID_QUERY = Map.of(
            "originLat", "46.05", "originLon", "14.47",
            "destLat", "46.06", "destLon", "14.51",
            "departAt", "2026-12-28T12:00:00+01:00");

    @Test
    void validRequestReturns501UntilImplemented() {
        given().queryParams(VALID_QUERY)
            .when().get("/api/v1/routes")
            .then().statusCode(501)
            .contentType("application/problem+json")
            .body("status", equalTo(501));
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
        var query = new HashMap<>(VALID_QUERY);
        query.put("departAt", "jutri");

        given().queryParams(query)
            .when().get("/api/v1/routes")
            .then().statusCode(400);
    }
}
