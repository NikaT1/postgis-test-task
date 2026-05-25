package org.test.task.domain.service.updater;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.test.task.api.dto.PlaceUpdateDto;
import org.test.task.db.model.Place;
import org.test.task.domain.service.geometry.GeometryService;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PlaceUpdateExecutor {
    private final GeometryService geometryService;

    private final List<PlaceUpdater> updaters = List.of(
            (p, d) -> {
                if (d.getName() != null) p.setName(d.getName());
            },
            (p, d) -> {
                if (d.getType() != null) p.setType(d.getType());
            },
            (p, d) -> {
                if (d.getDescription() != null) p.setDescription(d.getDescription());
            }
    );

    public void apply(Place place, PlaceUpdateDto dto) {
        updaters.forEach(updater -> updater.update(place, dto));
        if (dto.getLat() != null && dto.getLon() != null) {
            place.setLocation(geometryService.createPoint(dto.getLon(), dto.getLat()));
        }
    }
}