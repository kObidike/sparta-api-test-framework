package apitests.steps;

import apitests.client.ApiClient;
import apitests.config.ApiConfig;
import apitests.state.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AuthSteps {

    private static final String INVALID_TOKEN = "not-a-valid-token";

    private final ApiClient apiClient;
    private final ScenarioContext context;

    public AuthSteps(ApiClient apiClient, ScenarioContext context) {
        this.apiClient = apiClient;
        this.context = context;
    }

    @Then("the login response is successful and contains a token")
    public void theLoginResponseIsSuccessfulAndContainsAToken() {
        Response response = context.getResponse();
        assertNotNull(response, "The login hook should store its response");

        assertTrue(
                response.statusCode() >= 200 && response.statusCode() < 300,
                "Expected a successful login response, but received HTTP "
                        + response.statusCode()
        );

        String token = context.getToken();
        assertNotNull(token, "The login hook should store the token");
        assertFalse(token.isBlank(), "The stored token should not be blank");
    }

    @When("I submit invalid login credentials")
    public void iSubmitInvalidLoginCredentials() {
        String invalidPassword = ApiConfig.password() + "-invalid";

        context.setResponse(
                apiClient.login(ApiConfig.username(), invalidPassword)
        );
    }

    @When("I submit login without credentials")
    public void iSubmitLoginWithoutCredentials() {
        context.setResponse(apiClient.loginWithoutCredentials());
    }

    @When("I request courses with an invalid token")
    public void iRequestCoursesWithAnInvalidToken() {
        context.setResponse(
                apiClient.authenticatedRequest(INVALID_TOKEN)
                        .get("/api/Courses")
        );
    }

    @Then("the login response status is {int}")
    public void theLoginResponseStatusIs(int expectedStatus) {
        Response response = context.getResponse();
        assertNotNull(response, "No login response was stored");
        assertEquals(expectedStatus, response.statusCode());
    }

    @Then("the API response status is {int}")
    public void theApiResponseStatusIs(int expectedStatus) {
        Response response = context.getResponse();
        assertNotNull(response, "No API response was stored");
        assertEquals(expectedStatus, response.statusCode());
    }

    @Then("no authentication token is stored")
    public void noAuthenticationTokenIsStored() {
        assertNull(context.getToken());
    }
}