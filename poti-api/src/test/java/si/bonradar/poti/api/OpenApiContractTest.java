package si.bonradar.poti.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class OpenApiContractTest {

    @Test
    void publishesHandWrittenContract() {
        given().queryParam("format", "json")
            .when().get("/q/openapi")
            .then().statusCode(200)
            .body("info.title", equalTo("Poti API"))
            .body("servers[0].url", equalTo("http://localhost:8080/api/v1"))
            .body("paths.'/routes'.get.operationId", equalTo("getRoute"));
    }
}
