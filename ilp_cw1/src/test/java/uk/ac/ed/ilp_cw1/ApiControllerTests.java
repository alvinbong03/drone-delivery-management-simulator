package uk.ac.ed.ilp_cw1;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class ApiControllerTests {
    @Autowired
    private MockMvc mockMvc;

    //1. /actuator/health
    @Test
    void testHealthEndpointUp() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    //dont allow operation with post
    @Test
    void testHealthEndpointWrongMethod() throws Exception {
        mockMvc.perform(post("/actuator/health"))
                .andExpect(status().isMethodNotAllowed());
    }

    //2. /api/v1/uid
    @Test
    void testUidEndpoint() throws Exception {
        mockMvc.perform(get("/api/v1/uid"))
                .andExpect(status().isOk())
                .andExpect(content().string("s2549760"));
    }

    @Test
    void testUidEndpointWrongMethod() throws Exception {
        mockMvc.perform(post("/api/v1/uid"))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void testUidHasNoWhitespaceOrNewlines() throws Exception {
        mockMvc.perform(get("/api/v1/uid"))
                .andExpect(status().isOk())
                .andExpect(result ->
                        assertFalse(result.getResponse().getContentAsString().contains(" "),
                                "UID must not contain spaces or newlines"));
    }

    //3. /api/v1/distanceTo
    @Test
    void testDistanceToValid() throws Exception {
        String json = """
            {
              "position1": {"lng": -3.192473, "lat": 55.946233},
              "position2": {"lng": -3.192473, "lat": 55.946383}
            }
            """;
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isNumber());
    }

    //only 1 position
    @Test
    void testDistanceToMissingField() throws Exception {
        String json = """
            {
              "position1": {"lng": -3.192473, "lat": 55.946233}
            }
            """;
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testDistanceToMissingLat() throws Exception {
        String json = """
        {
          "position1": { "lng": -3.19 },
          "position2": { "lng": -3.19, "lat": 55.94 }
        }
        """;
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    //lng value outside valid range
    @Test
    void testDistanceToInvalidCoordinates() throws Exception {
        String json = """
            {
              "position1": {"lng": 500.0, "lat": 90.0},
              "position2": {"lng": -3.192473, "lat": 55.946233}
            }
            """;
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    //one of the field is null
    @Test
    void testDistanceToNull() throws Exception {
        String json = """
        {
          "position1": { "lng": null, "lat": 55.94 },
          "position2": { "lng": -3.19, "lat": 55.941 }
        }
        """;
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    //check all if cases
    @Test
    void testDistanceToPosition1Null() throws Exception {
        String json = """
        {"position1": null, "position2": {"lng": -3.19, "lat": 55.94}}
        """;
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testDistanceToPosition2Null() throws Exception {
        String json = """
        {"position1": {"lng": -3.19, "lat": 55.94}, "position2": null}
        """;
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    //both coor identical but valid
    @Test
    void testDistanceToIdenticalPositions() throws Exception {
        String json = """
        {"position1": {"lng": -3.19, "lat": 55.94},
         "position2": {"lng": -3.19, "lat": 55.94}}
        """;
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    double distance = Double.parseDouble(result.getResponse().getContentAsString());
                    assertEquals(0.0, distance, 1e-12);
                });
    }

    //edge case for latitudes
    @Test
    void testDistanceToEdgeLatitudes() throws Exception {
        String json = """
        {"position1":{"lng":0,"lat":90},"position2":{"lng":0,"lat":-90}}
        """;
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }


    @Test
    void testDistanceToNonNumericCoordinates() throws Exception {
        String json = """
        {
          "position1": { "lng": -3.19, "lat": "north" },
          "position2": { "lng": -3.19, "lat": 55.94 }
        }
        """;
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testDistanceToExtraNested() throws Exception {
        String json = """
        {
          "position1": { "coord": { "lng": -3.19, "lat": 55.94 } },
          "position2": { "lng": -3.19, "lat": 55.941 }
        }
        """;
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    //JSON body with syntax error
    @Test
    void testDistanceToJsonSyntaxError() throws Exception {
        String json = "{ \"position1\": { \"lng\": -3.19, \"lat\": 55.94 }, \"position2\": { \"lng\": -3.19, \"lat\": 55.941 }";
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testDistanceToEmptyBody() throws Exception {
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testDistanceToExceptionCatch() throws Exception {
        // Missing quotes, commas (invalid JSON format)
        String badJson = "{ position1: { lng: -3.19, lat: 55.94 }, position2: { lng: -3.19 lat: 55.941 }";
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testDistanceToExceptionNullBody() throws Exception {
        // JSON complete null
        mockMvc.perform(post("/api/v1/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("null"))
                .andExpect(status().isBadRequest());
    }

    //4. /api/v1/isCloseTo
    @Test
    void testIsCloseToTrueLng() throws Exception {
        String json = """
            {
              "position1": {"lng": -3.192473, "lat": 55.946233},
              "position2": {"lng": -3.192373, "lat": 55.946233}
            }
            """;
        mockMvc.perform(post("/api/v1/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    void testIsCloseToTrueLat() throws Exception {
        String json = """
        {"position1":{"lng":-3.0,"lat":55.0},
         "position2":{"lng":-3.0,"lat":55.0001}}
        """;
        mockMvc.perform(post("/api/v1/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    void testIsCloseToFalse() throws Exception {
        String json = """
            {
              "position1": {"lng": -3.192473, "lat": 55.946233},
              "position2": {"lng": -3.192473, "lat": 55.946933}
            }
            """;
        mockMvc.perform(post("/api/v1/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    void testIsCloseToMissingFields() throws Exception {
        mockMvc.perform(post("/api/v1/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"position1\":{\"lng\":1.0}}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testIsCloseToPosition2MissingField() throws Exception {
        String json = """
        {"position1":{"lng":-3.0,"lat":55.0},"position2":{}}
        """;
        mockMvc.perform(post("/api/v1/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testIsCloseToPosition1Null() throws Exception {
        String json = """
        {"position1": null, "position2": {"lng": -3.19, "lat": 55.94}}
        """;
        mockMvc.perform(post("/api/v1/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testIsCloseToPosition2Null() throws Exception {
        String json = """
        {"position1": {"lng": -3.19, "lat": 55.94}, "position2": null}
        """;
        mockMvc.perform(post("/api/v1/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testIsCloseToExceptionCatch() throws Exception {
        String badJson = "{ \"position1\": { \"lng\": -3.19, \"lat\": 55.94 }, \"position2\": ";
        mockMvc.perform(post("/api/v1/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badJson))
                .andExpect(status().isBadRequest());
    }


    //5. /api/v1/nextPosition
    @Test
    void testNextPositionValidAngleEast() throws Exception {
        String json = """
            {
              "start": {"lng": -3.192473, "lat": 55.946233},
              "angle": 0
            }
            """;
        mockMvc.perform(post("/api/v1/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lng").exists())
                .andExpect(jsonPath("$.lat").exists());
    }

    //angle not multiple of 22.5
    @Test
    void testNextPositionInvalidAngle() throws Exception {
        String json = """
            {
              "start": {"lng": -3.192473, "lat": 55.946233},
              "angle": 47
            }
            """;
        mockMvc.perform(post("/api/v1/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testNextPositionWrap() throws Exception {
        String json = """
        {"start":{"lng":-3.192473,"lat":55.946233},"angle":337.5}
        """;
        mockMvc.perform(post("/api/v1/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }

    //incomplete json
    @Test
    void testNextPositionMissingStart() throws Exception {
        String json = """
            {
              "angle": 90
            }
            """;
        mockMvc.perform(post("/api/v1/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testNextPositionStartNull() throws Exception {
        String json = """
        {"start": null, "angle": 0}
        """;
        mockMvc.perform(post("/api/v1/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testNextPositionNullAngle() throws Exception {
        String json = """
        {"start":{"lng":-3.19,"lat":55.94},"angle":null}
        """;
        mockMvc.perform(post("/api/v1/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testNextPositionExceptionCatch() throws Exception {
        // Angle given as string instead of number (wrong type)
        String json = """
        {"start":{"lng":-3.19,"lat":55.94},"angle":"notANumber"}
        """;
        mockMvc.perform(post("/api/v1/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }


    //6. /api/v1/isInRegion
    @Test
    void testIsInRegionInside() throws Exception {
        String json = """
            {
              "position": {"lng": -3.188, "lat": 55.9439},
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
            """;
        mockMvc.perform(post("/api/v1/isInRegion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    void testIsInRegionOutside() throws Exception {
        String json = """
            {
              "position": {"lng": -3.185, "lat": 55.945},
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
            """;
        mockMvc.perform(post("/api/v1/isInRegion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    //vertices not enough to form a shape
    @Test
    void testIsInRegionInvalidRegionFewVertices() throws Exception {
        String json = """
            {
              "position": {"lng": -3.188, "lat": 55.944},
              "region": {
                "vertices": [
                  {"lng": -3.1905, "lat": 55.9440}
                ]
              }
            }
            """;
        mockMvc.perform(post("/api/v1/isInRegion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testIsInRegionMissingPosition() throws Exception {
        String json = """
            {
              "region": {
                "vertices": [
                  {"lng": -3.1905, "lat": 55.9440},
                  {"lng": -3.1890, "lat": 55.9428},
                  {"lng": -3.1871, "lat": 55.9433}
                ]
              }
            }
            """;
        mockMvc.perform(post("/api/v1/isInRegion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testIsInRegionOnEdge() throws Exception {
        String json = """
        {"position":{"lng":0.5,"lat":0.0},
         "region":{"vertices":[
            {"lng":0.0,"lat":0.0},
            {"lng":1.0,"lat":0.0},
            {"lng":1.0,"lat":1.0},
            {"lng":0.0,"lat":1.0},
            {"lng":0.0,"lat":0.0}]}}
        """;
        mockMvc.perform(post("/api/v1/isInRegion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    void testIsInRegionEmptyVerticesArray() throws Exception {
        String json = """
        {"position":{"lng":-3.188,"lat":55.944},"region":{"vertices":[]}}
        """;
        mockMvc.perform(post("/api/v1/isInRegion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testIsInRegionMissingVertexLat() throws Exception {
        String json = """
        {"position":{"lng":0.5,"lat":0.5},
         "region":{"vertices":[
            {"lng":0.0},
            {"lng":1.0,"lat":0.0},
            {"lng":0.0,"lat":1.0}]}}
        """;
        mockMvc.perform(post("/api/v1/isInRegion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testIsInRegionExceptionCatch() throws Exception {
        // Missing close braces
        String json = """
        { "position": {"lng": -3.19, "lat": 55.94},
          "region": {"vertices": [
            {"lng": -3.19, "lat": 55.94},
            {"lng": -3.18, "lat": 55.95}
          ]
        """;
        mockMvc.perform(post("/api/v1/isInRegion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }
}
