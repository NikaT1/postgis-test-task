package org.test.task.domain.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.test.task.api.dto.PlaceUpdateDto;
import org.test.task.db.model.Place;

public interface PlaceService {

    Page<Place> getAll(Pageable pageable);

    Place getById(Long id);

    Place update(Long id, PlaceUpdateDto dto);

    void delete(Long id);
}