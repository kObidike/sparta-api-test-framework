package apitests.config;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ApiConfigTest {

    @Test
    void usesDefaultBaseUrlWhenEnvironmentVariableIsMissing() {
        assertEquals(
                "http://localhost:8080",
                ApiConfig.baseUrl(Map.of())
        );
    }

    @Test
    void usesBaseUrlFromEnvironment() {
        assertEquals(
                "http://api.example.test",
                ApiConfig.baseUrl(
                        Map.of("API_BASE_URL", "http://api.example.test")
                )
        );
    }

    @Test
    void usesDefaultBaseUrlWhenEnvironmentValueIsBlank() {
        assertEquals(
                "http://localhost:8080",
                ApiConfig.baseUrl(Map.of("API_BASE_URL", " "))
        );
    }

    @Test
    void readsUsernameAndPasswordFromEnvironment() {
        Map<String, String> environment = Map.of(
                "API_USERNAME", "synthetic-user",
                "API_PASSWORD", "synthetic-password"
        );

        assertEquals("synthetic-user", ApiConfig.username(environment));
        assertEquals("synthetic-password", ApiConfig.password(environment));
    }

    @Test
    void rejectsMissingRequiredCredentials() {
        IllegalStateException usernameException = assertThrows(
                IllegalStateException.class,
                () -> ApiConfig.username(Map.of())
        );
        assertEquals(
                "Required environment variable is missing: API_USERNAME",
                usernameException.getMessage()
        );

        IllegalStateException passwordException = assertThrows(
                IllegalStateException.class,
                () -> ApiConfig.password(Map.of())
        );
        assertEquals(
                "Required environment variable is missing: API_PASSWORD",
                passwordException.getMessage()
        );
    }

    @Test
    void rejectsBlankRequiredCredentials() {
        IllegalStateException usernameException = assertThrows(
                IllegalStateException.class,
                () -> ApiConfig.username(Map.of("API_USERNAME", " "))
        );
        assertEquals(
                "Required environment variable is missing: API_USERNAME",
                usernameException.getMessage()
        );

        IllegalStateException passwordException = assertThrows(
                IllegalStateException.class,
                () -> ApiConfig.password(Map.of("API_PASSWORD", " "))
        );
        assertEquals(
                "Required environment variable is missing: API_PASSWORD",
                passwordException.getMessage()
        );
    }

    @Test
    void publicMethodsReadSystemEnvironment() {
        String configuredBaseUrl = System.getenv("API_BASE_URL");
        String expectedBaseUrl =
                configuredBaseUrl == null || configuredBaseUrl.isBlank()
                        ? "http://localhost:8080"
                        : configuredBaseUrl;

        assertEquals(expectedBaseUrl, ApiConfig.baseUrl());

        String configuredUsername = System.getenv("API_USERNAME");
        if (configuredUsername == null || configuredUsername.isBlank()) {
            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> ApiConfig.username()
            );
            assertEquals(
                    "Required environment variable is missing: API_USERNAME",
                    exception.getMessage()
            );
        } else {
            assertTrue(
                    configuredUsername.equals(ApiConfig.username()),
                    "ApiConfig.username() should read API_USERNAME"
            );
        }

        String configuredPassword = System.getenv("API_PASSWORD");
        if (configuredPassword == null || configuredPassword.isBlank()) {
            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> ApiConfig.password()
            );
            assertEquals(
                    "Required environment variable is missing: API_PASSWORD",
                    exception.getMessage()
            );
        } else {
            assertTrue(
                    configuredPassword.equals(ApiConfig.password()),
                    "ApiConfig.password() should read API_PASSWORD"
            );
        }
    }
}