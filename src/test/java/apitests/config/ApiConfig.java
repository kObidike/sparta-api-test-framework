package apitests.config;

import java.util.Map;

public final class ApiConfig {

    private static final String DEFAULT_BASE_URL = "http://localhost:8080";

    private ApiConfig() {
    }

    public static String baseUrl() {
        return baseUrl(System.getenv());
    }

    static String baseUrl(Map<String, String> environment) {
        return envOrDefault(
                environment,
                "API_BASE_URL",
                DEFAULT_BASE_URL
        );
    }

    public static String username() {
        return username(System.getenv());
    }

    static String username(Map<String, String> environment) {
        return requiredEnv(environment, "API_USERNAME");
    }

    public static String password() {
        return password(System.getenv());
    }

    static String password(Map<String, String> environment) {
        return requiredEnv(environment, "API_PASSWORD");
    }

    private static String envOrDefault(
            Map<String, String> environment,
            String name,
            String defaultValue
    ) {
        String value = environment.get(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }

    private static String requiredEnv(
            Map<String, String> environment,
            String name
    ) {
        String value = environment.get(name);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Required environment variable is missing: " + name
            );
        }

        return value;
    }
}