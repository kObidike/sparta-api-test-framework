package apitests.data;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

public class TestDataLoader {

    private static final String RESOURCE_PATH = "testdata/spartans.json";

    private final ObjectMapper objectMapper = new ObjectMapper();

    public JsonNode getSpartanByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Record name must not be blank");
        }

        try (InputStream input = getClass()
                .getClassLoader()
                .getResourceAsStream(RESOURCE_PATH)) {

            if (input == null) {
                throw new IllegalStateException(
                        "Test data resource not found: " + RESOURCE_PATH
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