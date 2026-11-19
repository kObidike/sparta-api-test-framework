package apitests.config;

public final class ApiConfig {
    private static final String DEFAULT_BASE_URL = "http://localhost:8080";

    private ApiConfig() {
    }

    public static String baseUrl() {
        return envOrDefault("API_BASE_URL", DEFAULT_BASE_URL);
    }

    public static String username() {
        return requiredEnv("API_USERNAME");
    }

    public static String password() {
        return requiredEnv("API_PASSWORD");
    }

    private static String envOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }

    private static String requiredEnv(String name) {
        String value = System.getenv(name);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Required environment variable is missing: " + name
            );
        }

        return value;
    }
}