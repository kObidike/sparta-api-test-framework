package apitests.steps;

import apitests.client.ApiClient;
import apitests.state.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class CourseSteps {

    private final ApiClient apiClient;
    private final ScenarioContext context;

    public CourseSteps(ApiClient apiClient, ScenarioContext context) {
        this.apiClient = apiClient;
        this.context = context;
    }

    @When("I request the course list without authentication")
    public void iRequestTheCourseListWithoutAuthentication() {
        context.setResponse(apiClient.request().get("/api/Courses"));
    }

    @Then("an API response is received")
    public void anApiResponseIsReceived() {
        assertNotNull(context.getResponse(), "The API should return a response");
    }
}