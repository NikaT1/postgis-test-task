package org.test.task.unit.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.locationtech.jts.geom.*;
import org.test.task.api.dto.NearbyPlaceDto;
import org.test.task.api.dto.PolygonPoint;
import org.test.task.constants.enums.PlaceType;
import org.test.task.db.model.Place;
import org.test.task.db.repository.PlaceRepository;
import org.test.task.domain.service.geometry.GeometryService;
import org.test.task.domain.service.impl.GeoAnalyticsServiceImpl;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GeoAnalyticsServiceImplTest {

    @Mock
    private PlaceRepository placeRepository;

    @Mock
    private GeometryService geometryService;

    @InjectMocks
    private GeoAnalyticsServiceImpl analyticsService;

    @Test
    void searchNearby_ShouldReturnPageOfNearbyDto() {
        // given
        double lat = 55.0, lon = 37.0, radius = 500;
        PlaceType type = PlaceType.park;
        Pageable pageable = PageRequest.of(0, 10);
        Point center = mock(Point.class);
        when(geometryService.createPoint(lon, lat)).thenReturn(center);

        Place place = mock(Place.class);
        when(place.getLocation()).thenReturn(mock(Point.class));
        when(place.getLocation().getY()).thenReturn(55.1);
        when(place.getLocation().getX()).thenReturn(37.1);
        Object[] row = new Object[]{place, 123.45};
        List<Object[]> rows = Collections.singletonList(row); // теперь List<Object[]>
        Page<Object[]> mockPage = new PageImpl<>(rows, pageable, 1);
        when(placeRepository.findWithinRadius(center, radius, type, pageable)).thenReturn(mockPage);

        // when
        Page<NearbyPlaceDto> result = analyticsService.searchNearby(lat, lon, radius, type, pageable);

        // then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().getFirst().getDistanceMeters()).isEqualTo(123.45);
        verify(placeRepository).findWithinRadius(center, radius, type, pageable);
    }

    @Test
    void findInsidePolygon_ShouldReturnListOfPlaces() {
        // given
        List<PolygonPoint> polygonPoints = List.of(
                new PolygonPoint(30.0, 50.0),
                new PolygonPoint(40.0, 50.0),
                new PolygonPoint(35.0, 55.0)
        );
        List<Coordinate> coordinates = List.of(
                new Coordinate(30.0, 50.0),
                new Coordinate(40.0, 50.0),
                new Coordinate(35.0, 55.0)
        );
        Polygon polygon = mock(Polygon.class);
        when(geometryService.createPolygon(coordinates)).thenReturn(polygon);
        List<Place> expectedPlaces = List.of(mock(Place.class), mock(Place.class));
        when(placeRepository.findInsidePolygon(polygon)).thenReturn(expectedPlaces);

        // when
        List<Place> result = analyticsService.findInsidePolygon(polygonPoints);

        // then
        assertThat(result).hasSize(2);
        verify(placeRepository).findInsidePolygon(polygon);
    }
}