package org.test.task.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.test.task.constants.enums.PlaceType;
import org.test.task.db.model.Place;
import org.test.task.integration.config.AbstractIntegrationTest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class PlaceControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @PersistenceContext
    private EntityManager entityManager;

    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);

    private Long parkId;
    private Long cafeId;

    @BeforeEach
    void setUp() {
        entityManager.createNativeQuery("DELETE FROM places").executeUpdate();

        Place park = new Place();
        park.setName("Gorky Park");
        park.setType(PlaceType.park);
        park.setDescription("Central park");
        park.setLocation(createPoint(37.605, 55.731));
        entityManager.persist(park);
        parkId = park.getId();

        Place cafe = new Place();
        cafe.setName("Cafe Pushkin");
        cafe.setType(PlaceType.cafe);
        cafe.setDescription("Famous cafe");
        cafe.setLocation(createPoint(37.610, 55.740));
        entityManager.persist(cafe);
        cafeId = cafe.getId();

        entityManager.flush();
    }

    private Point createPoint(double lon, double lat) {
        return geometryFactory.createPoint(new Coordinate(lon, lat));
    }

    @Test
    void createPlace_ShouldReturnCreatedPlace() throws Exception {
        String request = """
                {
                    "name": "New Park",
                    "type": "park",
                    "description": "Test",
                    "lat": 55.75,
                    "lon": 37.62
                }
                """;

        mockMvc.perform(post("/api/v1/places")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("New Park"))
                .andExpect(jsonPath("$.type").value("park"))
                .andExpect(jsonPath("$.lat").value(55.75))
                .andExpect(jsonPath("$.lon").value(37.62));
    }

    @Test
    void createPlace_WithInvalidLat_ShouldReturnBadRequest() throws Exception {
        String request = """
                {
                    "name": "Invalid",
                    "type": "park",
                    "lat": 100,
                    "lon": 80
                }
                """;

        mockMvc.perform(post("/api/v1/places")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("lat"));
    }

    @Test
    void getPlaceById_ShouldReturnPlace() throws Exception {
        mockMvc.perform(get("/api/v1/places/{id}", parkId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Gorky Park"))
                .andExpect(jsonPath("$.type").value("park"));
    }

    @Test
    void getPlaceById_NotFound_ShouldReturn404() throws Exception {
        mockMvc.perform(get("/api/v1/places/{id}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Place with id 9999 not found"));
    }

    @Test
    void listPlaces_ShouldReturnPaginated() throws Exception {
        mockMvc.perform(get("/api/v1/places?offset=0&limit=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void updatePlace_ShouldModifyName() throws Exception {
        String update = """
                {
                    "name": "Updated Park"
                }
                """;

        mockMvc.perform(patch("/api/v1/places/{id}", parkId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(update))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Park"));
    }

    @Test
    void deletePlace_ShouldRemove() throws Exception {
        mockMvc.perform(delete("/api/v1/places/{id}", cafeId))
                .andExpect(status().isNoContent());

        // Проверяем, что удалено
        mockMvc.perform(get("/api/v1/places/{id}", cafeId))
                .andExpect(status().isNotFound());
    }

}