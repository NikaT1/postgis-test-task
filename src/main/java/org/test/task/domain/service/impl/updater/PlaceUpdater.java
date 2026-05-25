package org.test.task.domain.service.impl.updater;

import org.test.task.api.dto.PlaceUpdateDto;
import org.test.task.db.model.Place;

@FunctionalInterface
public interface PlaceUpdater {
    void update(Place place, PlaceUpdateDto dto);
}