package apitests.client;

import apitests.config.ApiConfig;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

public class ApiClient {

    private RequestSpecification newRequest() {
        return RestAssured.given()
                .baseUri(ApiConfig.baseUrl())
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
    }

    public Response login() {
        return login(ApiConfig.username(), ApiConfig.password());
    }

    public Response login(String username, String password) {
        Map<String, String> credentials = Map.of(
                "username", username,
                "password", password
        );

        return newRequest()
                .body(credentials)
                .post("/Auth/login");
    }

    public Response loginWithoutCredentials() {
        return newRequest()
                .body(Map.<String, String>of())
                .post("/Auth/login");
    }

    public RequestSpecification request() {
        return newRequest();
    }

    public RequestSpecification authenticatedRequest(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Token must not be blank");
        }

        return newRequest()
                .auth()
                .oauth2(token);
    }
}