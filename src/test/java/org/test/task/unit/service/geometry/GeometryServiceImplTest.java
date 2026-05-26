package org.test.task.unit.service.geometry;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.*;
import org.test.task.domain.service.geometry.GeometryServiceImpl;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class GeometryServiceImplTest {

    private GeometryServiceImpl geometryService;
    private GeometryFactory geometryFactory;

    @BeforeEach
    void setUp() {
        geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);
        geometryService = new GeometryServiceImpl(geometryFactory);
    }

    @Test
    void createPoint_ShouldReturnValidPoint() {
        Point point = geometryService.createPoint(37.618423, 55.751244);
        assertThat(point.getX()).isEqualTo(37.618423);
        assertThat(point.getY()).isEqualTo(55.751244);
        assertThat(point.getSRID()).isEqualTo(4326);
    }

    @Test
    void createPolygon_With3Points_ShouldCreateClosedPolygon() {
        List<Coordinate> coordinates = List.of(
                new Coordinate(30, 50),
                new Coordinate(40, 50),
                new Coordinate(35, 55)
        );
        Polygon polygon = geometryService.createPolygon(coordinates);
        assertThat(polygon.getCoordinates()).hasSize(4); // closed automatically
        assertThat(polygon.getCoordinates()[0]).isEqualTo(polygon.getCoordinates()[3]);
    }

    @Test
    void createPolygon_WithClosedPoints_ShouldNotAddExtraPoint() {
        List<Coordinate> coordinates = List.of(
                new Coordinate(30, 50),
                new Coordinate(40, 50),
                new Coordinate(35, 55),
                new Coordinate(30, 50)
        );
        Polygon polygon = geometryService.createPolygon(coordinates);
        assertThat(polygon.getCoordinates()).hasSize(4);
    }

    @Test
    void createPolygon_WithLessThan3Points_ShouldThrowException() {
        List<Coordinate> coordinates = List.of(
                new Coordinate(30, 50),
                new Coordinate(40, 50)
        );
        assertThatThrownBy(() -> geometryService.createPolygon(coordinates))
                .isInstanceOf(IllegalArgumentException.class);
    }
}