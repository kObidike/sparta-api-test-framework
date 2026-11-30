package apitests.steps;

import apitests.client.ApiClient;
import apitests.data.TestDataLoader;
import apitests.state.ScenarioContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.io.IOException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SpartanSteps {

    private final ApiClient apiClient;
    private final TestDataLoader testDataLoader;
    private final ScenarioContext context;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public SpartanSteps(
            ApiClient apiClient,
            TestDataLoader testDataLoader,
            ScenarioContext context
    ) {
        this.apiClient = apiClient;
        this.testDataLoader = testDataLoader;
        this.context = context;
    }

    @When("I request the Spartan list")
    public void iRequestTheSpartanList() {
        context.setResponse(
                apiClient.authenticatedRequest(context.getToken())
                        .get("/api/Spartans")
        );
    }

    @Then("the response body is a JSON array")
    public void theResponseBodyIsAJsonArray() {
        assertTrue(
                responseJson().isArray(),
                "Expected the response body to be a JSON array"
        );
    }

    @Then("the response body contains at least one Spartan")
    public void theResponseBodyContainsAtLeastOneSpartan() {
        JsonNode spartans = responseJson();

        assertTrue(spartans.isArray(), "Expected a JSON array");
        assertFalse(spartans.isEmpty(), "Expected at least one Spartan");
    }

    @When("I request an existing Spartan selected from the Spartan list")
    public void iRequestAnExistingSpartanSelectedFromTheSpartanList() {
        Response listResponse = apiClient
                .authenticatedRequest(context.getToken())
                .get("/api/Spartans");

        assertTrue(
                listResponse.statusCode() >= 200
                        && listResponse.statusCode() < 300,
                "Could not retrieve the Spartan list; received HTTP "
                        + listResponse.statusCode()
        );

        JsonNode spartans = parseJson(listResponse);
        assertTrue(spartans.isArray(), "Expected the Spartan list to be a JSON array");
        assertFalse(spartans.isEmpty(), "No Spartans are available to select");

        JsonNode selectedSpartan = spartans.get(0);
        JsonNode id = selectedSpartan.path("id");

        assertTrue(id.isIntegralNumber(), "The selected Spartan has no integer ID");
        assertTrue(id.asInt() > 0, "The selected Spartan ID must be positive");

        context.setResponse(
                apiClient.authenticatedRequest(context.getToken())
                        .get("/api/Spartans/" + id.asInt())
        );
    }

    @When("I request Spartan with ID {string}")
    public void iRequestSpartanWithId(String spartanId) {
        context.setResponse(
                apiClient.authenticatedRequest(context.getToken())
                        .get("/api/Spartans/" + spartanId)
        );
    }

    @Then("the response field {string} is a positive number")
    public void theResponseFieldIsAPositiveNumber(String fieldName) {
        JsonNode field = responseJson().path(fieldName);

        assertTrue(
                field.isNumber() && field.asDouble() > 0,
                "Expected field '" + fieldName + "' to be a positive number"
        );
    }

    @Then("the response field {string} is a non-empty string")
    public void theResponseFieldIsANonEmptyString(String fieldName) {
        JsonNode field = responseJson().path(fieldName);

        assertTrue(
                field.isTextual() && !field.asText().isBlank(),
                "Expected field '" + fieldName + "' to be a non-empty string"
        );
    }

    @Then("the response field {string} is a string")
    public void theResponseFieldIsAString(String fieldName) {
        assertTrue(
                responseJson().path(fieldName).isTextual(),
                "Expected field '" + fieldName + "' to be a string"
        );
    }

    @Then("the response field {string} is a JSON object")
    public void theResponseFieldIsAJsonObject(String fieldName) {
        assertTrue(
                responseJson().path(fieldName).isObject(),
                "Expected field '" + fieldName + "' to be a JSON object"
        );
    }

    @Then("the response field {string} is a number")
    public void theResponseFieldIsANumber(String fieldName) {
        assertTrue(
                responseJson().path(fieldName).isNumber(),
                "Expected field '" + fieldName + "' to be a number"
        );
    }

    @Then("the response field {string} is a boolean")
    public void theResponseFieldIsABoolean(String fieldName) {
        assertTrue(
                responseJson().path(fieldName).isBoolean(),
                "Expected field '" + fieldName + "' to be a boolean"
        );
    }

    @Then("the response body is empty")
    public void theResponseBodyIsEmpty() {
        Response response = requireResponse();

        assertTrue(
                response.asString().isBlank(),
                "Expected an empty response body"
        );
    }

    @Given("I load the {string} Spartan test record with unique names")
    public void iLoadTheSpartanTestRecordWithUniqueNames(String recordName) {
        ObjectNode requestBody = (ObjectNode) testDataLoader
                .getSpartanByName(recordName)
                .deepCopy();

        String uniqueSuffix = UUID.randomUUID()
                .toString()
                .replace("-", "");

        requestBody.put(
                "firstName",
                requestBody.path("firstName").asText() + uniqueSuffix
        );
        requestBody.put(
                "lastName",
                requestBody.path("lastName").asText() + uniqueSuffix
        );

        context.setCreatedId(null);
        context.setCreateResponse(null);
        context.setSpartanTestData(requestBody);
    }

    @When("I submit the Spartan creation request")
    public void iSubmitTheSpartanCreationRequest() {
        JsonNode requestBody = context.getSpartanTestData();
        assertNotNull(requestBody, "No Spartan test data was loaded");

        Response createResponse = apiClient
                .authenticatedRequest(context.getToken())
                .body(requestBody)
                .post("/api/Spartans");

        context.setCreateResponse(createResponse);
        context.setResponse(createResponse);
    }

    @When("I retrieve the Spartan by those test names")
    public void iRetrieveTheSpartanByThoseTestNames() {
        JsonNode testData = context.getSpartanTestData();
        assertNotNull(testData, "No Spartan test data was loaded");

        String expectedFirstName = testData.path("firstName").asText();
        String expectedLastName = testData.path("lastName").asText();

        Response listResponse = apiClient
                .authenticatedRequest(context.getToken())
                .get("/api/Spartans");

        assertTrue(
                listResponse.statusCode() >= 200
                        && listResponse.statusCode() < 300,
                "Could not retrieve the Spartan list; received HTTP "
                        + listResponse.statusCode()
        );

        JsonNode spartans = parseJson(listResponse);
        assertTrue(spartans.isArray(), "Expected the Spartan list to be a JSON array");

        Integer matchingId = null;

        for (JsonNode spartan : spartans) {
            boolean namesMatch =
                    expectedFirstName.equals(spartan.path("firstName").asText())
                            && expectedLastName.equals(spartan.path("lastName").asText());

            if (namesMatch && spartan.path("id").canConvertToInt()) {
                matchingId = spartan.path("id").asInt();
                break;
            }
        }

        assertNotNull(
                matchingId,
                "The submitted Spartan was not found in the Spartan list"
        );

        context.setCreatedId(matchingId);
        context.setResponse(
                apiClient.authenticatedRequest(context.getToken())
                        .get("/api/Spartans/" + matchingId)
        );
    }

    @Then("the retrieved Spartan has those names")
    public void theRetrievedSpartanHasThoseNames() {
        Response response = requireResponse();
        assertEquals(200, response.statusCode(), "Expected the follow-up GET to return 200");

        JsonNode actualSpartan = responseJson();
        JsonNode expectedSpartan = context.getSpartanTestData();

        assertNotNull(expectedSpartan, "No Spartan test data was loaded");
        assertEquals(
                expectedSpartan.path("firstName").asText(),
                actualSpartan.path("firstName").asText()
        );
        assertEquals(
                expectedSpartan.path("lastName").asText(),
                actualSpartan.path("lastName").asText()
        );
    }

    @Then("the create response status is {int}")
    public void theCreateResponseStatusIs(int expectedStatus) {
        Response createResponse = context.getCreateResponse();
        assertNotNull(createResponse, "No create response was stored");

        assertEquals(expectedStatus, createResponse.statusCode());
    }

    @When("I update the retrieved Spartan's degree to {string}")
    public void iUpdateTheRetrievedSpartansDegreeTo(String updatedDegree) {
        Integer spartanId = context.getCreatedId();
        assertNotNull(spartanId, "No created Spartan ID was stored");

        JsonNode testData = context.getSpartanTestData();
        assertNotNull(testData, "No Spartan test data was loaded");

        ObjectNode updateBody = (ObjectNode) testData.deepCopy();
        updateBody.put("id", spartanId);
        updateBody.put("degree", updatedDegree);

        context.setResponse(
                apiClient.authenticatedRequest(context.getToken())
                        .body(updateBody)
                        .put("/api/Spartans/" + spartanId)
        );
    }

    @Then("the update response status is {int}")
    public void theUpdateResponseStatusIs(int expectedStatus) {
        assertEquals(expectedStatus, requireResponse().statusCode());
    }

    @When("I retrieve the Spartan by its created ID")
    public void iRetrieveTheSpartanByItsCreatedId() {
        Integer spartanId = context.getCreatedId();
        assertNotNull(spartanId, "No created Spartan ID was stored");

        context.setResponse(
                apiClient.authenticatedRequest(context.getToken())
                        .get("/api/Spartans/" + spartanId)
        );
    }

    @Then("the retrieved Spartan's degree is {string}")
    public void theRetrievedSpartansDegreeIs(String expectedDegree) {
        JsonNode degree = responseJson().path("degree");

        assertTrue(degree.isTextual(), "Expected the retrieved degree to be a string");
        assertEquals(expectedDegree, degree.asText());
    }
    @When("I delete the Spartan by its created ID")
    public void iDeleteTheSpartanByItsCreatedId() {
        Integer spartanId = context.getCreatedId();
        assertNotNull(spartanId, "No created Spartan ID was stored");

        context.setResponse(
                apiClient.authenticatedRequest(context.getToken())
                        .delete("/api/Spartans/" + spartanId)
        );
    }

    @Then("the delete response status is {int}")
    public void theDeleteResponseStatusIs(int expectedStatus) {
        assertEquals(expectedStatus, requireResponse().statusCode());
    }

    @Then("the optional response field {string} is absent, null, or a string")
    public void theOptionalResponseFieldIsAbsentNullOrString(String fieldName) {
        JsonNode body = responseJson();

        if (!body.has(fieldName)) {
            return;
        }

        JsonNode field = body.get(fieldName);

        assertTrue(
                field.isNull() || field.isTextual(),
                "Expected optional field '" + fieldName + "' to be absent, null, or a string"
        );
    }

    @Then("the optional response field {string} is absent, null, or an array of Link objects")
    public void theOptionalResponseFieldIsAbsentNullOrArrayOfLinkObjects(String fieldName) {
        JsonNode body = responseJson();

        if (!body.has(fieldName)) {
            return;
        }

        JsonNode links = body.get(fieldName);

        if (links.isNull()) {
            return;
        }

        assertTrue(links.isArray(), "Expected field '" + fieldName + "' to be an array");

        for (JsonNode link : links) {
            assertTrue(link.isObject(), "Expected each link to be a JSON object");

            for (String property : new String[]{"href", "rel", "method"}) {
                if (link.has(property)) {
                    JsonNode value = link.get(property);
                    assertTrue(
                            value.isNull() || value.isTextual(),
                            "Expected link field '" + property + "' to be absent, null, or a string"
                    );
                }
            }
        }
    }

    @Given("I set {string} to a unique value of length {int}")
    public void iSetFieldToUniqueValueOfLength(String fieldName, int length) {
        if (!fieldName.equals("firstName") && !fieldName.equals("lastName")) {
            throw new IllegalArgumentException(
                    "Name field must be firstName or lastName"
            );
        }

        if (length < 1) {
            throw new IllegalArgumentException("Name length must be positive");
        }

        JsonNode currentData = context.getSpartanTestData();
        assertNotNull(currentData, "No Spartan test data was loaded");

        ObjectNode requestBody = (ObjectNode) currentData.deepCopy();
        requestBody.put(fieldName, uniqueNameOfLength(length));
        context.setSpartanTestData(requestBody);
    }
    @Given("I set {string} to the string {string}")
    public void iSetFieldToStringValue(String fieldName, String value) {
        if (!fieldName.equals("graduated")) {
            throw new IllegalArgumentException(
                    "This invalid-type step currently supports graduated only"
            );
        }

        JsonNode currentData = context.getSpartanTestData();
        assertNotNull(currentData, "No Spartan test data was loaded");

        ObjectNode requestBody = (ObjectNode) currentData.deepCopy();
        requestBody.put(fieldName, value);
        context.setSpartanTestData(requestBody);
    }

    @Given("I set the course reference to a non-existent ID")
    public void iSetCourseReferenceToANonExistentId() {
        JsonNode currentData = context.getSpartanTestData();
        assertNotNull(currentData, "No Spartan test data was loaded");

        ObjectNode requestBody = (ObjectNode) currentData.deepCopy();
        JsonNode courseNode = requestBody.get("course");

        assertNotNull(courseNode, "The test record has no course object");
        assertTrue(courseNode.isObject(), "The course field must be a JSON object");

        ObjectNode course = (ObjectNode) courseNode;
        course.put("id", 999999);
        course.put("name", "Nonexistent Course");
        requestBody.put("courseId", 999999);

        context.setSpartanTestData(requestBody);
    }
    @Given("I set the course field to null and courseId to {int}")
    public void iSetCourseFieldToNullAndCourseId(int courseId) {
        JsonNode currentData = context.getSpartanTestData();
        assertNotNull(currentData, "No Spartan test data was loaded");

        ObjectNode requestBody = (ObjectNode) currentData.deepCopy();
        requestBody.putNull("course");
        requestBody.put("courseId", courseId);

        context.setSpartanTestData(requestBody);
    }

    @Then("a Spartan matching those test names is {string}")
    public void aSpartanMatchingThoseTestNamesIs(String expectedOutcome) {
        JsonNode testData = context.getSpartanTestData();
        assertNotNull(testData, "No Spartan test data was loaded");

        String expectedFirstName = testData.path("firstName").asText();
        String expectedLastName = testData.path("lastName").asText();

        Response listResponse = apiClient
                .authenticatedRequest(context.getToken())
                .get("/api/Spartans");

        assertTrue(
                listResponse.statusCode() >= 200 && listResponse.statusCode() < 300,
                "Could not retrieve the Spartan list; received HTTP "
                        + listResponse.statusCode()
        );

        JsonNode spartans = parseJson(listResponse);
        assertTrue(spartans.isArray(), "Expected the Spartan list to be a JSON array");

        Integer matchingId = null;

        for (JsonNode spartan : spartans) {
            boolean namesMatch =
                    expectedFirstName.equals(spartan.path("firstName").asText())
                            && expectedLastName.equals(spartan.path("lastName").asText());

            if (namesMatch) {
                assertTrue(
                        spartan.path("id").canConvertToInt(),
                        "The matching Spartan has no integer ID"
                );
                matchingId = spartan.path("id").asInt();
                break;
            }
        }

        if ("found".equalsIgnoreCase(expectedOutcome)) {
            assertNotNull(matchingId, "Expected the Spartan to be found");
            context.setCreatedId(matchingId);
        } else if ("not found".equalsIgnoreCase(expectedOutcome)) {
            assertTrue(matchingId == null, "Expected the Spartan not to be found");
            context.setCreatedId(null);
        } else {
            throw new IllegalArgumentException(
                    "Outcome must be 'found' or 'not found'"
            );
        }
    }
    @Given("I remove the {string} field from the Spartan request")
    public void iRemoveTheFieldFromTheSpartanRequest(String fieldName) {
        if (!fieldName.equals("firstName") && !fieldName.equals("lastName")) {
            throw new IllegalArgumentException(
                    "Only firstName or lastName can be removed"
            );
        }

        JsonNode currentData = context.getSpartanTestData();
        assertNotNull(currentData, "No Spartan test data was loaded");

        ObjectNode requestBody = (ObjectNode) currentData.deepCopy();
        assertTrue(requestBody.has(fieldName), "Request does not contain " + fieldName);

        requestBody.remove(fieldName);
        context.setSpartanTestData(requestBody);
    }

    @Then("the validation error identifies the {string} field")
    public void theValidationErrorIdentifiesTheField(String fieldName) {
        JsonNode errors = responseJson().path("errors");

        assertTrue(
                errors.has(fieldName),
                "Expected validation errors to identify field '" + fieldName + "'"
        );
    }

    @Then("no Spartan matching the remaining test name is found")
    public void noSpartanMatchingTheRemainingTestNameIsFound() {
        JsonNode testData = context.getSpartanTestData();
        assertNotNull(testData, "No Spartan test data was loaded");

        String searchField;
        if (testData.hasNonNull("firstName")) {
            searchField = "firstName";
        } else if (testData.hasNonNull("lastName")) {
            searchField = "lastName";
        } else {
            throw new AssertionError("No test name remains to check");
        }

        String searchName = testData.path(searchField).asText();

        Response listResponse = apiClient
                .authenticatedRequest(context.getToken())
                .get("/api/Spartans");

        assertTrue(
                listResponse.statusCode() >= 200 && listResponse.statusCode() < 300,
                "Could not retrieve the Spartan list; received HTTP "
                        + listResponse.statusCode()
        );

        JsonNode spartans = parseJson(listResponse);
        assertTrue(spartans.isArray(), "Expected the Spartan list to be a JSON array");

        for (JsonNode spartan : spartans) {
            assertFalse(
                    searchName.equals(spartan.path(searchField).asText()),
                    "A Spartan with the test " + searchField + " was created"
            );
        }
    }

    private String uniqueNameOfLength(int length) {
        String seed = UUID.randomUUID().toString().replace("-", "");
        StringBuilder name = new StringBuilder(length);

        while (name.length() < length) {
            name.append(seed);
        }

        return name.substring(0, length);
    }

    private JsonNode responseJson() {
        return parseJson(requireResponse());
    }

    private JsonNode parseJson(Response response) {
        try {
            return objectMapper.readTree(response.asString());
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not parse the API response as JSON",
                    exception
            );
        }
    }

    private Response requireResponse() {
        Response response = context.getResponse();
        assertNotNull(response, "No API response was stored");
        return response;
    }
}