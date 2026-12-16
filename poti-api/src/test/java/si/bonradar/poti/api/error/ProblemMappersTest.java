package si.bonradar.poti.api.error;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class ProblemMappersTest {

    private static final String PROBLEM_JSON = "application/problem+json";
    private static final String TYPES = "https://api.bonradar.si/problems/";

    @Test
    void invalidParametersReturn422WithAllViolations() {
        given().queryParam("lat", 95)
            .when().get("/api/v1/error-test/validation")
            .then().statusCode(422)
            .contentType(PROBLEM_JSON)
            .body("type", equalTo(TYPES + "validation"))
            .body("status", equalTo(422))
            .body("instance", equalTo("/api/v1/error-test/validation"))
            .body("errors", hasSize(2))
            .body("errors.pointer", containsInAnyOrder("lat", "lon"));
    }

    @Test
    void malformedParameterReturns400() {
        given().queryParam("value", "abc")
            .when().get("/api/v1/error-test/number")
            .then().statusCode(400)
            .contentType(PROBLEM_JSON)
            .body("type", equalTo(TYPES + "bad-request"))
            .body("status", equalTo(400));
    }

    @Test
    void unknownPathReturns404() {
        given().when().get("/api/v1/does-not-exist")
            .then().statusCode(404)
            .contentType(PROBLEM_JSON)
            .body("type", equalTo(TYPES + "not-found"))
            .body("status", equalTo(404));
    }

    @Test
    void upstreamFailureReturns502() {
        given().when().get("/api/v1/error-test/upstream")
            .then().statusCode(502)
            .contentType(PROBLEM_JSON)
            .body("type", equalTo(TYPES + "upstream-unavailable"))
            .body("status", equalTo(502));
    }

    @Test
    void unexpectedErrorReturns500WithoutDetails() {
        given().when().get("/api/v1/error-test/unexpected")
            .then().statusCode(500)
            .contentType(PROBLEM_JSON)
            .body("type", equalTo(TYPES + "internal-error"))
            .body("status", equalTo(500))
            .body(not(containsString("secret internal detail")));
    }
}
