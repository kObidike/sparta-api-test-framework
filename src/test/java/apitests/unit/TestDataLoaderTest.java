package apitests.unit;

import apitests.data.TestDataLoader;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class TestDataLoaderTest {

    @Test
    void readsSpartanRecordByName() {
        TestDataLoader loader = new TestDataLoader();

        JsonNode record = loader.getSpartanByName("post500Observed");

        assertNotNull(record);
        assertEquals("Taylor", record.path("firstName").asText());
    }
}