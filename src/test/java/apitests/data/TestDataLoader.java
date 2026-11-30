package apitests.data;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

public class TestDataLoader {

    private static final String DEFAULT_RESOURCE_PATH =
            "testdata/spartans.json";

    private final String resourcePath;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public TestDataLoader() {
        this(DEFAULT_RESOURCE_PATH);
    }

    public static TestDataLoader fromResourcePath(String resourcePath) {
        return new TestDataLoader(resourcePath);
    }

    private TestDataLoader(String resourcePath) {
        if (resourcePath == null || resourcePath.isBlank()) {
            throw new IllegalArgumentException(
                    "Resource path must not be blank"
            );
        }

        this.resourcePath = resourcePath;
    }

    public JsonNode getSpartanByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Record name must not be blank"
            );
        }

        try (InputStream input = getClass()
                .getClassLoader()
                .getResourceAsStream(resourcePath)) {

            if (input == null) {
                throw new IllegalStateException(
                        "Test data resource not found: " + resourcePath
                );
            }

            JsonNode records = objectMapper.readTree(input);

            if (records == null || !records.isObject()) {
                throw new IllegalStateException(
                        "Test data must be a JSON object keyed by record name"
                );
            }

            JsonNode record = records.get(name);

            if (record == null || !record.isObject()) {
                throw new IllegalArgumentException(
                        "No Spartan test record named: " + name
                );
            }

            return record;
        } catch (IOException exception) {
            throw new UncheckedIOException(
                    "Could not read Spartan test data",
                    exception
            );
        }
    }
}