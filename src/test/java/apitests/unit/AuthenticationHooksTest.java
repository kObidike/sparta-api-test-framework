package apitests.unit;

import apitests.client.ApiClient;
import apitests.hooks.AuthenticationHooks;
import apitests.state.ScenarioContext;
import io.restassured.builder.ResponseBuilder;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AuthenticationHooksTest {

    @Test
    void storesTokenAfterSuccessfulLogin() {
        ApiClient apiClient = mock(ApiClient.class);
        ScenarioContext context = new ScenarioContext();

        Response loginResponse = new ResponseBuilder()
                .setStatusCode(200)
                .setContentType("application/json")
                .setBody("{\"token\":\"unit-test-token\"}")
                .build();

        when(apiClient.login()).thenReturn(loginResponse);

        AuthenticationHooks hooks =
                new AuthenticationHooks(apiClient, context);

        hooks.authenticateScenario();

        assertSame(loginResponse, context.getResponse());
        assertEquals("unit-test-token", context.getToken());
        verify(apiClient, times(1)).login();
    }

    @Test
    void throwsWhenLoginFails() {
        ApiClient apiClient = mock(ApiClient.class);
        ScenarioContext context = new ScenarioContext();

        Response loginResponse = new ResponseBuilder()
                .setStatusCode(401)
                .setBody("{}")
                .build();

        when(apiClient.login()).thenReturn(loginResponse);

        AuthenticationHooks hooks =
                new AuthenticationHooks(apiClient, context);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                hooks::authenticateScenario
        );

        assertEquals("Login failed with HTTP status 401", exception.getMessage());
        assertNull(context.getToken());
        verify(apiClient, times(1)).login();
    }

    @Test
    void throwsWhenSuccessfulLoginHasNoToken() {
        ApiClient apiClient = mock(ApiClient.class);
        ScenarioContext context = new ScenarioContext();

        Response loginResponse = new ResponseBuilder()
                .setStatusCode(200)
                .setContentType("application/json")
                .setBody("{\"token\":\"\"}")
                .build();

        when(apiClient.login()).thenReturn(loginResponse);

        AuthenticationHooks hooks =
                new AuthenticationHooks(apiClient, context);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                hooks::authenticateScenario
        );

        assertEquals(
                "Login response did not contain a non-empty token",
                exception.getMessage()
        );
        assertNull(context.getToken());
        verify(apiClient, times(1)).login();
    }

    @Test
    void throwsWhenSuccessfulLoginHasNoTokenField() {
        ApiClient apiClient = mock(ApiClient.class);
        ScenarioContext context = new ScenarioContext();

        Response loginResponse = new ResponseBuilder()
                .setStatusCode(200)
                .setContentType("application/json")
                .setBody("{}")
                .build();

        when(apiClient.login()).thenReturn(loginResponse);

        AuthenticationHooks hooks =
                new AuthenticationHooks(apiClient, context);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                hooks::authenticateScenario
        );

        assertEquals(
                "Login response did not contain a non-empty token",
                exception.getMessage()
        );
        assertNull(context.getToken());
        verify(apiClient, times(1)).login();
    }
    @Test
    void throwsWhenLoginReturnsStatusBelow200() {
        ApiClient apiClient = mock(ApiClient.class);
        ScenarioContext context = new ScenarioContext();

        Response loginResponse = new ResponseBuilder()
                .setStatusCode(199)
                .setBody("{}")
                .build();

        when(apiClient.login()).thenReturn(loginResponse);

        AuthenticationHooks hooks =
                new AuthenticationHooks(apiClient, context);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                hooks::authenticateScenario
        );

        assertEquals("Login failed with HTTP status 199", exception.getMessage());
        assertNull(context.getToken());
        verify(apiClient, times(1)).login();
    }
}