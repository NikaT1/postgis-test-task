package org.test.task.unit.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.locationtech.jts.geom.*;
import org.test.task.api.dto.PlaceCreateDto;
import org.test.task.api.dto.PlaceUpdateDto;
import org.test.task.constants.enums.PlaceType;
import org.test.task.db.model.Place;
import org.test.task.db.repository.PlaceRepository;
import org.test.task.domain.exception.PlaceNotFoundException;
import org.test.task.domain.service.geometry.GeometryService;
import org.test.task.domain.service.impl.PlaceServiceImpl;
import org.test.task.domain.service.updater.PlaceUpdateExecutor;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlaceServiceImplTest {

    @Mock
    private GeometryService geometryService;

    @Mock
    private PlaceRepository placeRepository;

    @Mock
    private PlaceUpdateExecutor placeUpdateExecutor;

    @InjectMocks
    private PlaceServiceImpl placeService;

    @Test
    void create_ShouldSaveAndReturnPlace() {
        // given
        PlaceCreateDto dto = new PlaceCreateDto();
        dto.setName("Test Park");
        dto.setType(PlaceType.park);
        dto.setLat(55.0);
        dto.setLon(37.0);
        Point point = mock(Point.class);
        when(geometryService.createPoint(dto.getLon(), dto.getLat())).thenReturn(point);

        Place savedPlace = new Place();
        savedPlace.setId(1L);
        savedPlace.setName("Test Park");
        when(placeRepository.save(any(Place.class))).thenReturn(savedPlace);

        // when
        Place result = placeService.create(dto);

        // then
        assertThat(result.getName()).isEqualTo("Test Park");
        verify(placeRepository).save(any(Place.class));
    }

    @Test
    void getAll_ShouldReturnPageFromRepository() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Place> expectedPage = new PageImpl<>(List.of(new Place()));
        when(placeRepository.findAll(pageable)).thenReturn(expectedPage);

        Page<Place> result = placeService.getAll(pageable);

        assertThat(result).isSameAs(expectedPage);
    }

    @Test
    void getById_WhenExists_ShouldReturnPlace() {
        Place place = new Place();
        place.setId(1L);
        when(placeRepository.findById(1L)).thenReturn(Optional.of(place));

        Place result = placeService.getById(1L);

        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void getById_WhenNotFound_ShouldThrowPlaceNotFoundException() {
        when(placeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> placeService.getById(99L))
                .isInstanceOf(PlaceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void update_ShouldApplyUpdatesAndSave() {
        // given
        Long id = 1L;
        Place existingPlace = new Place();
        existingPlace.setId(id);
        PlaceUpdateDto updateDto = new PlaceUpdateDto();
        updateDto.setName("Updated Name");

        when(placeRepository.findById(id)).thenReturn(Optional.of(existingPlace));
        when(placeRepository.save(existingPlace)).thenReturn(existingPlace);

        // when
        Place updated = placeService.update(id, updateDto);

        // then
        verify(placeUpdateExecutor).apply(existingPlace, updateDto);
        verify(placeRepository).save(existingPlace);
        assertThat(updated).isSameAs(existingPlace);
    }

    @Test
    void delete_ShouldCallRepositoryDeleteById() {
        placeService.delete(5L);
        verify(placeRepository).deleteById(5L);
    }
}