package uk.ac.ed.ilp_cw1;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests (pure JUnit version).
 * These verify consistency across endpoints:
 * - /nextPosition output distance matches expected 0.00015 movement
 * - /nextPosition and /isCloseTo agree logically
 * - Distant positions are not close
 */
@SpringBootTest
@AutoConfigureMockMvc
public class IntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void testNextPositionAndDistanceConsistency() throws Exception {
        // Gte next position from starting point (/nextPosition)
        String nextPosJson = """
            { "start": { "lng": -3.192473, "lat": 55.946233 }, "angle": 90 }
            """;

        String response = mockMvc.perform(post("/api/v1/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nextPosJson))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Get coordinates from response
        JsonNode node = mapper.readTree(response);
        double newLng = node.get("lng").asDouble();
        double newLat = node.get("lat").asDouble();

        // Measure distance between original and new positions
        String distJson = String.format("""
            {
              "position1": {"lng": -3.192473, "lat": 55.946233},
              "position2": {"lng": %.12f, "lat": %.12f}
            }
            """, newLng, newLat);

        String distResponse = mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(distJson))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        double distance = Double.parseDouble(distResponse);

        //Distance is within 0.00015
        assertEquals(0.00015, distance, 1e-8,
                "Expected next position to move 0.00015 degrees");
    }

    @Test
    void testNextPositionAndIsCloseConsistency() throws Exception {
        //Get next position
        String nextPosJson = """
            { "start": { "lng": -3.192473, "lat": 55.946233 }, "angle": 0 }
            """;

        String response = mockMvc.perform(post("/api/v1/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nextPosJson))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode node = mapper.readTree(response);
        double newLng = node.get("lng").asDouble();
        double newLat = node.get("lat").asDouble();

        // Check closeness between start and next position
        String json = String.format("""
            {
              "position1": {"lng": -3.192473, "lat": 55.946233},
              "position2": {"lng": %.12f, "lat": %.12f}
            }
            """, newLng, newLat);

        String result = mockMvc.perform(post("/api/v1/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Because distance == 0.00015 exactly, expect false
        assertEquals("false", result.trim(),
                "Expected isCloseTo to return false when distance == 0.00015");
    }

    @Test
    void testNextPositionAndIsCloseFalseCase() throws Exception {
        // Points far apart, should not be close
        String json = """
            {
              "position1": {"lng": -3.192473, "lat": 55.946233},
              "position2": {"lng": -3.182473, "lat": 55.946233}
            }
            """;

        String result = mockMvc.perform(post("/api/v1/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertEquals("false", result.trim(),
                "Expected isCloseTo to return false for distant points");
    }

    // Test for all 16 valid angles
    @Test
    void testAllValidAngles() throws Exception {
        double[] angles = {0, 22.5, 45, 67.5, 90, 112.5, 135, 157.5,
                180, 202.5, 225, 247.5, 270, 292.5, 315, 337.5};

        for (double angle : angles) {
            String json = String.format("""
            { "start": {"lng": -3.192473, "lat": 55.946233}, "angle": %.1f }
            """, angle);

            String response = mockMvc.perform(post("/api/v1/nextPosition")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            JsonNode node = mapper.readTree(response);
            double newLng = node.get("lng").asDouble();
            double newLat = node.get("lat").asDouble();

            // Verify distance is correct for all 16 directions
            String distJson = String.format("""
            {"position1":{"lng":-3.192473,"lat":55.946233},
             "position2":{"lng":%.12f,"lat":%.12f}}
            """, newLng, newLat);

            String distResponse = mockMvc.perform(post("/api/v1/distanceTo")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(distJson))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            double distance = Double.parseDouble(distResponse);
            assertEquals(0.00015, distance, 1e-8,
                    "Expected 0.00015 movement at angle " + angle);
        }
    }

    //Test angle not 22.5 multiple
    @Test
    void testNextPositionInvalidAngle() throws Exception {
        String json = """
        {"start":{"lng":-3.192473,"lat":55.946233},"angle":11.25}
        """;

        mockMvc.perform(post("/api/v1/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testNextPositionThenIsInRegion() throws Exception {
        // Move slightly within region
        String nextJson = """
        {"start":{"lng":-3.188,"lat":55.9439},"angle":90}
        """;
        String nextResponse = mockMvc.perform(post("/api/v1/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nextJson))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode node = mapper.readTree(nextResponse);
        double newLng = node.get("lng").asDouble();
        double newLat = node.get("lat").asDouble();

        // Check if within a test region
        String regionJson = String.format("""
        {
          "position": {"lng": %.12f, "lat": %.12f},
          "region": {
            "vertices": [
              {"lng": -3.1905, "lat": 55.9440},
              {"lng": -3.1890, "lat": 55.9428},
              {"lng": -3.1871, "lat": 55.9433},
              {"lng": -3.1877, "lat": 55.9444},
              {"lng": -3.1905, "lat": 55.9440}
            ]
          }
        }
        """, newLng, newLat);

        mockMvc.perform(post("/api/v1/isInRegion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(regionJson))
                .andExpect(status().isOk());
    }


}
