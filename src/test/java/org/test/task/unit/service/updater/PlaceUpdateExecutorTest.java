package org.test.task.unit.service.updater;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.locationtech.jts.geom.Point;
import org.test.task.api.dto.PlaceUpdateDto;
import org.test.task.constants.enums.PlaceType;
import org.test.task.db.model.Place;
import org.test.task.domain.service.geometry.GeometryService;
import org.test.task.domain.service.updater.PlaceUpdateExecutor;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlaceUpdateExecutorTest {

    @Mock
    private GeometryService geometryService;

    @InjectMocks
    private PlaceUpdateExecutor executor;

    @Test
    void apply_ShouldUpdateName_WhenProvided() {
        Place place = new Place();
        place.setName("Old");
        PlaceUpdateDto dto = new PlaceUpdateDto();
        dto.setName("New");

        executor.apply(place, dto);

        assertThat(place.getName()).isEqualTo("New");
    }

    @Test
    void apply_ShouldUpdateType_WhenProvided() {
        Place place = new Place();
        place.setType(PlaceType.shop);
        PlaceUpdateDto dto = new PlaceUpdateDto();
        dto.setType(PlaceType.park);

        executor.apply(place, dto);

        assertThat(place.getType()).isEqualTo(PlaceType.park);
    }

    @Test
    void apply_ShouldUpdateDescription_WhenProvided() {
        Place place = new Place();
        place.setDescription("old desc");
        PlaceUpdateDto dto = new PlaceUpdateDto();
        dto.setDescription("new desc");

        executor.apply(place, dto);

        assertThat(place.getDescription()).isEqualTo("new desc");
    }

    @Test
    void apply_ShouldUpdateLocation_WhenBothLatAndLonProvided() {
        Place place = new Place();
        PlaceUpdateDto dto = new PlaceUpdateDto();
        dto.setLat(55.0);
        dto.setLon(37.0);
        Point mockPoint = mock(Point.class);
        when(geometryService.createPoint(37.0, 55.0)).thenReturn(mockPoint);

        executor.apply(place, dto);

        assertThat(place.getLocation()).isSameAs(mockPoint);
    }

    @Test
    void apply_ShouldNotUpdateLocation_WhenOnlyLatProvided() {
        Place place = new Place();
        Point originalPoint = mock(Point.class);
        place.setLocation(originalPoint);
        PlaceUpdateDto dto = new PlaceUpdateDto();
        dto.setLat(55.0);
        dto.setLon(null);

        executor.apply(place, dto);

        assertThat(place.getLocation()).isSameAs(originalPoint);
        verify(geometryService, never()).createPoint(anyDouble(), anyDouble());
    }

    @Test
    void apply_ShouldNotUpdateLocation_WhenOnlyLonProvided() {
        Place place = new Place();
        Point originalPoint = mock(Point.class);
        place.setLocation(originalPoint);
        PlaceUpdateDto dto = new PlaceUpdateDto();
        dto.setLat(null);
        dto.setLon(37.0);

        executor.apply(place, dto);

        assertThat(place.getLocation()).isSameAs(originalPoint);
        verify(geometryService, never()).createPoint(anyDouble(), anyDouble());
    }
}