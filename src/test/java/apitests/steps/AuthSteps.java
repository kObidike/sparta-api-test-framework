package apitests.steps;

import apitests.state.ScenarioContext;
import io.cucumber.java.en.Then;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class AuthSteps {

    private final ScenarioContext context;

    public AuthSteps(ScenarioContext context) {
        this.context = context;
    }

    @Then("an authentication token is available")
    public void anAuthenticationTokenIsAvailable() {
        String token = context.getToken();

        assertNotNull(token, "The authenticated hook should store a token");
        assertFalse(token.isBlank(), "The stored token should not be blank");
    }

    @Then("no authentication token is stored")
    public void noAuthenticationTokenIsStored() {
        assertNull(context.getToken(), "This scenario should not obtain a token");
    }
}