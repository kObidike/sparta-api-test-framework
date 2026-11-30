package apitests.state;

import com.fasterxml.jackson.databind.JsonNode;
import io.restassured.response.Response;

public class ScenarioContext {

    private Response response;
    private Response createResponse;
    private String token;
    private Integer createdId;
    private JsonNode spartanTestData;

    public Response getResponse() {
        return response;
    }

    public void setResponse(Response response) {
        this.response = response;
    }

    public Response getCreateResponse() {
        return createResponse;
    }

    public void setCreateResponse(Response createResponse) {
        this.createResponse = createResponse;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Integer getCreatedId() {
        return createdId;
    }

    public void setCreatedId(Integer createdId) {
        this.createdId = createdId;
    }

    public JsonNode getSpartanTestData() {
        return spartanTestData;
    }

    public void setSpartanTestData(JsonNode spartanTestData) {
        this.spartanTestData = spartanTestData;
    }
}