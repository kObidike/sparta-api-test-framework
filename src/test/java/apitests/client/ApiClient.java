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
        Map<String, String> credentials = Map.of(
                "username", ApiConfig.username(),
                "password", ApiConfig.password()
        );

        return newRequest()
                .body(credentials)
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