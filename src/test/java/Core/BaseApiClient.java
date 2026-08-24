package Core;

import io.restassured.response.Response;
import static io.restassured.RestAssured.given;

public class BaseApiClient {

    protected final String baseUrl;

    public BaseApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    protected Response get(String endpoint) {
        return given()
                .relaxedHTTPSValidation()
                .when()
                .get(baseUrl + endpoint);
    }

    protected Response post(String endpoint, Object body) {
        return given()
                .relaxedHTTPSValidation()
                .contentType("application/json")
                .body(body)
                .when()
                .post(baseUrl + endpoint);
    }

    protected Response put(String endpoint, Object body) {
        return given()
                .relaxedHTTPSValidation()
                .contentType("application/json")
                .body(body)
                .when()
                .put(baseUrl + endpoint);
    }

    protected Response delete(String endpoint) {
        return given()
                .relaxedHTTPSValidation()
                .when()
                .delete(baseUrl + endpoint);
    }
}
