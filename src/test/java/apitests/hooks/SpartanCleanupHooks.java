package apitests.hooks;

import apitests.client.ApiClient;
import apitests.state.ScenarioContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.After;
import io.restassured.response.Response;

import java.io.IOException;

public class SpartanCleanupHooks {

    private final ApiClient apiClient;
    private final ScenarioContext context;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public SpartanCleanupHooks(ApiClient apiClient, ScenarioContext context) {
        this.apiClient = apiClient;
        this.context = context;
    }

    @After("@authenticated")
    public void cleanUpCreatedSpartan() {
        JsonNode testData = context.getSpartanTestData();

        // Read-only scenarios have no test record to clean up.
        if (testData == null) {
            return;
        }

        String token = context.getToken();
        if (token == null || token.isBlank()) {
            throw new IllegalStateException(
                    "Cannot clean up the test Spartan without an authentication token"
            );
        }

        Integer spartanId = context.getCreatedId();
        if (spartanId == null) {
            spartanId = findSpartanIdByUniqueNames(token, testData);
        }

        // The API may have rejected the request without creating a record.
        if (spartanId == null) {
            return;
        }

        Response getResponse = apiClient.authenticatedRequest(token)
                .get("/api/Spartans/" + spartanId);

        if (getResponse.statusCode() == 200) {
            Response deleteResponse = apiClient.authenticatedRequest(token)
                    .delete("/api/Spartans/" + spartanId);

            if (deleteResponse.statusCode() < 200
                    || deleteResponse.statusCode() >= 300) {
                throw new IllegalStateException(
                        "Cleanup DELETE failed with HTTP "
                                + deleteResponse.statusCode()
                );
            }
        } else if (getResponse.statusCode() != 204
                && getResponse.statusCode() != 404) {
            throw new IllegalStateException(
                    "Cleanup GET failed with HTTP " + getResponse.statusCode()
            );
        }

        Response verificationResponse = apiClient.authenticatedRequest(token)
                .get("/api/Spartans/" + spartanId);

        if (verificationResponse.statusCode() != 204
                && verificationResponse.statusCode() != 404) {
            throw new IllegalStateException(
                    "The test Spartan still exists after cleanup; GET returned HTTP "
                            + verificationResponse.statusCode()
            );
        }
    }

    private Integer findSpartanIdByUniqueNames(String token, JsonNode testData) {
        Response listResponse = apiClient.authenticatedRequest(token)
                .get("/api/Spartans");

        if (listResponse.statusCode() != 200) {
            throw new IllegalStateException(
                    "Cleanup could not retrieve the Spartan list; HTTP "
                            + listResponse.statusCode()
            );
        }

        JsonNode spartans = parseJson(listResponse);
        if (!spartans.isArray()) {
            throw new IllegalStateException(
                    "Cleanup expected the Spartan list to be a JSON array"
            );
        }

        String firstName = testData.path("firstName").asText();
        String lastName = testData.path("lastName").asText();

        for (JsonNode spartan : spartans) {
            boolean namesMatch =
                    firstName.equals(spartan.path("firstName").asText())
                            && lastName.equals(spartan.path("lastName").asText());

            JsonNode id = spartan.path("id");
            if (namesMatch && id.canConvertToInt()) {
                return id.asInt();
            }
        }

        return null;
    }

    private JsonNode parseJson(Response response) {
        try {
            return objectMapper.readTree(response.asString());
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Cleanup could not parse the Spartan list as JSON",
                    exception
            );
        }
    }
}