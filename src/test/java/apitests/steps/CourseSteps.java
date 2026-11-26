package apitests.steps;

import apitests.client.ApiClient;
import apitests.state.ScenarioContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.io.IOException;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CourseSteps {

    private final ApiClient apiClient;
    private final ScenarioContext context;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public CourseSteps(ApiClient apiClient, ScenarioContext context) {
        this.apiClient = apiClient;
        this.context = context;
    }

    @When("I request the course list")
    public void iRequestTheCourseList() {
        context.setResponse(
                apiClient.authenticatedRequest(context.getToken())
                        .get("/api/Courses")
        );
    }

    @When("I request course {int}")
    public void iRequestCourse(int courseId) {
        context.setResponse(
                apiClient.authenticatedRequest(context.getToken())
                        .get("/api/Courses/" + courseId)
        );
    }

    @When("I request course with ID {string}")
    public void iRequestCourseWithId(String courseId) {
        context.setResponse(
                apiClient.authenticatedRequest(context.getToken())
                        .get("/api/Courses/" + courseId)
        );
    }

    @When("I request the course list without authentication")
    public void iRequestTheCourseListWithoutAuthentication() {
        context.setResponse(
                apiClient.request().get("/api/Courses")
        );
    }

    @Then("the response content type is JSON")
    public void theResponseContentTypeIsJson() {
        Response response = context.getResponse();
        assertNotNull(response, "No API response was stored");

        String contentType = response.getContentType();
        assertNotNull(contentType, "The response has no Content-Type header");

        String mediaType = contentType
                .split(";", 2)[0]
                .trim()
                .toLowerCase(Locale.ROOT);

        assertTrue(
                mediaType.equals("application/json") || mediaType.endsWith("+json"),
                "Expected a JSON media type but received: " + contentType
        );
    }

    @Then("the response body is a collection of courses")
    public void theResponseBodyIsACollectionOfCourses() {
        JsonNode courses = responseJson();

        assertTrue(courses.isArray(), "Expected the response body to be a JSON array");
        assertFalse(courses.isEmpty(), "Expected the course list not to be empty");
    }

    @Then("each course has an integer id")
    public void eachCourseHasAnIntegerId() {
        for (JsonNode course : responseJson()) {
            assertTrue(course.path("id").isIntegralNumber());
        }
    }

    @Then("each course has a string name")
    public void eachCourseHasAStringName() {
        for (JsonNode course : responseJson()) {
            assertTrue(course.path("name").isTextual());
        }
    }

    @Then("each course has a string stream")
    public void eachCourseHasAStringStream() {
        for (JsonNode course : responseJson()) {
            assertTrue(course.path("stream").isTextual());
        }
    }

    @Then("each course has a string trainer")
    public void eachCourseHasAStringTrainer() {
        for (JsonNode course : responseJson()) {
            assertTrue(course.path("trainer").isTextual());
        }
    }

    @Then("each course has a list of Spartan names")
    public void eachCourseHasAListOfSpartanNames() {
        for (JsonNode course : responseJson()) {
            JsonNode spartans = course.path("spartans");
            assertTrue(spartans.isArray());

            for (JsonNode spartan : spartans) {
                assertTrue(spartan.isTextual());
            }
        }
    }

    @Then("each course has string startDate and endDate fields")
    public void eachCourseHasStringStartDateAndEndDateFields() {
        for (JsonNode course : responseJson()) {
            assertTrue(course.path("startDate").isTextual());
            assertTrue(course.path("endDate").isTextual());
        }
    }

    @Then("the course id is {int}")
    public void theCourseIdIs(int expectedId) {
        JsonNode id = responseJson().path("id");

        assertTrue(id.isIntegralNumber());
        assertEquals(expectedId, id.asInt());
    }

    @Then("the course name is {string}")
    public void theCourseNameIs(String expectedName) {
        assertEquals(expectedName, responseJson().path("name").asText());
    }

    @Then("the course stream is {string}")
    public void theCourseStreamIs(String expectedStream) {
        assertEquals(expectedStream, responseJson().path("stream").asText());
    }

    @Then("the course trainer is {string}")
    public void theCourseTrainerIs(String expectedTrainer) {
        assertEquals(expectedTrainer, responseJson().path("trainer").asText());
    }

    @Then("the Spartans field is a list of strings")
    public void theSpartansFieldIsAListOfStrings() {
        JsonNode spartans = responseJson().path("spartans");
        assertTrue(spartans.isArray());

        for (JsonNode spartan : spartans) {
            assertTrue(spartan.isTextual());
        }
    }

    @Then("the startDate field is a string")
    public void theStartDateFieldIsAString() {
        assertTrue(responseJson().path("startDate").isTextual());
    }

    @Then("the endDate field is a string")
    public void theEndDateFieldIsAString() {
        assertTrue(responseJson().path("endDate").isTextual());
    }

    @Then("the validation error identifies the id field")
    public void theValidationErrorIdentifiesTheIdField() {
        JsonNode idErrors = responseJson().path("errors").path("id");

        assertTrue(idErrors.isArray());
        assertFalse(idErrors.isEmpty());
    }

    @Then("an API response is received")
    public void anApiResponseIsReceived() {
        assertNotNull(context.getResponse(), "No API response was stored");
    }

    private JsonNode responseJson() {
        Response response = context.getResponse();
        assertNotNull(response, "No API response was stored");

        try {
            return objectMapper.readTree(response.asString());
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not parse the API response as JSON",
                    exception
            );
        }
    }
}