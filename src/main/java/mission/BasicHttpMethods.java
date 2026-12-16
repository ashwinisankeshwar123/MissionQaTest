package mission;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class BasicHttpMethods {

        private static final String BASE_URI = "https://reqres.in/api";

        // Builds the base RequestSpecification with URI, headers
        protected RequestSpecification getRequestSpec() {
            Map<String, String> defaultHeaders = new HashMap<>();
            defaultHeaders.put("Accept", "application/json");
            defaultHeaders.put("x-api-key", "reqres-free-v1"); // Required for reqres.in endpoints

            return new RequestSpecBuilder()
                    .setBaseUri(BASE_URI)
                    .setContentType(ContentType.JSON)
                    .addHeaders(defaultHeaders)
                    .log(LogDetail.ALL) // Logs all request details (URI, headers, body)
                    .build();
        }

        // ==================== GET METHODS ====================

        public Response sendGetRequest(String endpoint) {
            return given()
                    .spec(getRequestSpec())
                    .when()
                    .get(endpoint)
                    .then()
                    .log().all() // Logs all response details
                    .extract().response();
        }

        public Response sendGetRequestWithQueryParams(String endpoint, Map<String, Object> queryParams) {
            return given()
                    .spec(getRequestSpec())
                    .queryParams(queryParams)
                    .when()
                    .get(endpoint)
                    .then()
                    .log().all()
                    .extract().response();
        }

        public Response sendGetRequestWithPathParams(String endpoint, Map<String, Object> pathParams) {
            return given()
                    .spec(getRequestSpec())
                    .pathParams(pathParams)
                    .when()
                    .get(endpoint)
                    .then()
                    .log().all()
                    .extract().response();
        }

        // ==================== POST METHOD ====================

        public Response sendPostRequest(String endpoint, Object requestBody) {
            return given()
                    .spec(getRequestSpec())
                    .body(requestBody)
                    .when()
                    .post(endpoint)
                    .then()
                    .log().all()
                    .extract().response();
        }

        // ==================== PUT METHOD ====================

        public Response sendPutRequest(String endpoint, Object requestBody) {
            return given()
                    .spec(getRequestSpec())
                    .body(requestBody)
                    .when()
                    .put(endpoint)
                    .then()
                    .log().all()
                    .extract().response();
        }

        // ==================== PATCH METHOD ====================

        public Response sendPatchRequest(String endpoint, Object requestBody) {
            return given()
                    .spec(getRequestSpec())
                    .body(requestBody)
                    .when()
                    .patch(endpoint)
                    .then()
                    .log().all()
                    .extract().response();
        }

        // ==================== DELETE METHOD ====================

        public Response sendDeleteRequest(String endpoint) {
            return given()
                    .spec(getRequestSpec())
                    .when()
                    .delete(endpoint)
                    .then()
                    .log().all()
                    .extract().response();
        }


}
