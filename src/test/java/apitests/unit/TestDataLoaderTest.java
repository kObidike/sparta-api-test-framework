package apitests.unit;

import apitests.data.TestDataLoader;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;

import java.io.UncheckedIOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TestDataLoaderTest {

    @Test
    void readsSpartanRecordByName() {
        TestDataLoader loader = new TestDataLoader();

        JsonNode record = loader.getSpartanByName("post500Observed");

        assertNotNull(record);
        assertEquals("Taylor", record.path("firstName").asText());
    }

    @Test
    void throwsWhenRecordNameDoesNotExist() {
        TestDataLoader loader = new TestDataLoader();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> loader.getSpartanByName("noSuchRecord")
        );

        assertEquals(
                "No Spartan test record named: noSuchRecord",
                exception.getMessage()
        );
    }

    @Test
    void throwsWhenDataFileIsMissing() {
        String path = "testdata/no-such-file.json";
        TestDataLoader loader = new TestDataLoader(path);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> loader.getSpartanByName("post500Observed")
        );

        assertEquals(
                "Test data resource not found: " + path,
                exception.getMessage()
        );
    }

    @Test
    void throwsWhenDataFileContainsMalformedJson() {
        TestDataLoader loader =
                new TestDataLoader("testdata/bad-spartans.json");

        UncheckedIOException exception = assertThrows(
                UncheckedIOException.class,
                () -> loader.getSpartanByName("post500Observed")
        );

        assertEquals(
                "Could not read Spartan test data",
                exception.getMessage()
        );
    }
}