package apitests.hooks;

import apitests.client.ApiClient;
import apitests.state.ScenarioContext;
import io.cucumber.java.Before;
import io.restassured.response.Response;

public class AuthenticationHooks {

    private final ApiClient apiClient;
    private final ScenarioContext context;

    public AuthenticationHooks(ApiClient apiClient, ScenarioContext context) {
        this.apiClient = apiClient;
        this.context = context;
    }

    @Before("@authenticated")
    public void authenticateScenario() {
        Response loginResponse = apiClient.login();
        context.setResponse(loginResponse);

        int statusCode = loginResponse.statusCode();
        if (statusCode < 200 || statusCode >= 300) {
            throw new IllegalStateException(
                    "Login failed with HTTP status " + statusCode
            );
        }

        String token = loginResponse.jsonPath().getString("token");
        if (token == null || token.isBlank()) {
            throw new IllegalStateException(
                    "Login response did not contain a non-empty token"
            );
        }

        context.setToken(token);
    }
}