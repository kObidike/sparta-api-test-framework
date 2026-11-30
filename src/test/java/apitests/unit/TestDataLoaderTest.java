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
        TestDataLoader loader = TestDataLoader.fromResourcePath(path);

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
        TestDataLoader loader = TestDataLoader.fromResourcePath(
                "testdata/bad-spartan.json"
        );

        UncheckedIOException exception = assertThrows(
                UncheckedIOException.class,
                () -> loader.getSpartanByName("post500Observed")
        );

        assertEquals(
                "Could not read Spartan test data",
                exception.getMessage()
        );
    }

    @Test
    void rejectsNullOrBlankResourcePath() {
        assertThrows(
                IllegalArgumentException.class,
                () -> TestDataLoader.fromResourcePath(null)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> TestDataLoader.fromResourcePath(" ")
        );
    }

    @Test
    void rejectsNullOrBlankRecordName() {
        TestDataLoader loader = new TestDataLoader();

        assertThrows(
                IllegalArgumentException.class,
                () -> loader.getSpartanByName(null)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> loader.getSpartanByName(" ")
        );
    }

    @Test
    void rejectsAnEmptyDataFile() {
        TestDataLoader loader = TestDataLoader.fromResourcePath(
                "testdata/empty-spartans.json"
        );

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> loader.getSpartanByName("anyRecord")
        );

        assertEquals(
                "Test data must be a JSON object keyed by record name",
                exception.getMessage()
        );
    }

    @Test
    void rejectsADataFileWhoseRootIsNotAnObject() {
        TestDataLoader loader = TestDataLoader.fromResourcePath(
                "testdata/array-root.json"
        );

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> loader.getSpartanByName("anyRecord")
        );

        assertEquals(
                "Test data must be a JSON object keyed by record name",
                exception.getMessage()
        );
    }

    @Test
    void rejectsANamedRecordThatIsNotAnObject() {
        TestDataLoader loader = TestDataLoader.fromResourcePath(
                "testdata/non-object-record.json"
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> loader.getSpartanByName("notAnObject")
        );

        assertEquals(
                "No Spartan test record named: notAnObject",
                exception.getMessage()
        );
    }
}