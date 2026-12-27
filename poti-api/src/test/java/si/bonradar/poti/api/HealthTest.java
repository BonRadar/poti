package si.bonradar.poti.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class HealthTest {

    @Inject
    FakeTransitProvider transitProvider;

    @AfterEach
    void restoreProvider() {
        transitProvider.setUnavailable(false);
    }

    @Test
    void readyWhenTimetableIsLoaded() {
        given().when().get("/q/health/ready")
            .then().statusCode(200)
            .body("status", equalTo("UP"))
            .body("checks.find { it.name == 'timetable' }.status", equalTo("UP"));
    }

    @Test
    void notReadyWithoutTimetable() {
        transitProvider.setUnavailable(true);

        given().when().get("/q/health/ready")
            .then().statusCode(503)
            .body("status", equalTo("DOWN"));
    }

    @Test
    void liveWithoutTimetable() {
        transitProvider.setUnavailable(true);

        given().when().get("/q/health/live")
            .then().statusCode(200)
            .body("status", equalTo("UP"));
    }
}
