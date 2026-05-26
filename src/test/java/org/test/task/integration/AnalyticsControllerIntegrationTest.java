package org.test.task.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.test.task.integration.config.AbstractIntegrationTest;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.test.task.constants.enums.PlaceType;
import org.test.task.db.model.Place;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class AnalyticsControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @PersistenceContext
    private EntityManager entityManager;

    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);

    @BeforeEach
    void setUp() {
        entityManager.createNativeQuery("DELETE FROM places").executeUpdate();

        Place park = new Place();
        park.setName("Gorky Park");
        park.setType(PlaceType.park);
        park.setDescription("Central park");
        park.setLocation(createPoint(37.605, 55.731));
        entityManager.persist(park);

        Place cafe = new Place();
        cafe.setName("Cafe Pushkin");
        cafe.setType(PlaceType.cafe);
        cafe.setDescription("Famous cafe");
        cafe.setLocation(createPoint(37.610, 55.740));
        entityManager.persist(cafe);

        entityManager.flush();
    }

    private Point createPoint(double lon, double lat) {
        return geometryFactory.createPoint(new Coordinate(lon, lat));
    }

    @Test
    void searchNearby_ShouldFindParkWithinRadius() throws Exception {
        // Центр рядом с парком
        mockMvc.perform(get("/api/v1/analytics/search-nearby")
                        .param("lat", "55.730")
                        .param("lon", "37.600")
                        .param("radius", "500")
                        .param("type", "park")
                        .param("offset", "0")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Gorky Park"))
                .andExpect(jsonPath("$.content[0].distanceMeters").isNumber());
    }

    @Test
    void searchNearby_ShouldReturnEmptyForWrongType() throws Exception {
        mockMvc.perform(get("/api/v1/analytics/search-nearby")
                        .param("lat", "55.730")
                        .param("lon", "37.600")
                        .param("radius", "500")
                        .param("type", "shop")
                        .param("offset", "0")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(0));
    }

    @Test
    void searchNearby_WithInvalidRadius_ShouldReturn400() throws Exception {
        mockMvc.perform(get("/api/v1/analytics/search-nearby")
                        .param("lat", "55.730")
                        .param("lon", "37.600")
                        .param("radius", "-100"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("radius"));
    }

    @Test
    void polygonCheck_ShouldReturnPlacesInsidePolygon() throws Exception {
        // Полигон, охватывающий парк и кафе
        String polygonRequest = """
                {
                    "polygon": [
                       {"lon": 37.590, "lat": 55.720},
                       {"lon": 37.620, "lat": 55.720},
                       {"lon": 37.620, "lat": 55.750},
                       {"lon": 37.590, "lat": 55.750},
                       {"lon": 37.590, "lat": 55.720}
                    ]
                }
                """;

        mockMvc.perform(post("/api/v1/analytics/polygon-check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(polygonRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void polygonCheck_WithInvalidPoints_ShouldReturn400() throws Exception {
        String invalidPolygon = """
                {
                    "polygon": [
                       {"lon": 1, "lat": 2},
                       {"lon": 3, "lat": 4}
                    ]
                }
                """;
        mockMvc.perform(post("/api/v1/analytics/polygon-check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPolygon))
                .andExpect(status().isBadRequest());
    }
}