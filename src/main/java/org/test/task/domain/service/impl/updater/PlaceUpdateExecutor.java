package org.test.task.domain.service.impl.updater;

import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.stereotype.Component;
import org.test.task.api.dto.PlaceUpdateDto;
import org.test.task.db.model.Place;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PlaceUpdateExecutor {
    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);
    private final List<PlaceUpdater> updaters = List.of(
        (p, d) -> { if (d.getName() != null) p.setName(d.getName()); },
        (p, d) -> { if (d.getType() != null) p.setType(d.getType()); },
        (p, d) -> { if (d.getDescription() != null) p.setDescription(d.getDescription()); },
        (p, d) -> { if (d.getLat() != null && d.getLon() != null) 
            p.setLocation(geometryFactory.createPoint(new Coordinate(d.getLon(), d.getLat()))); }
    );

    public void apply(Place place, PlaceUpdateDto dto) {
        updaters.forEach(updater -> updater.update(place, dto));
    }
}