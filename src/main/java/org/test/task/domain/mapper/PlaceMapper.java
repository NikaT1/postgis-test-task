package org.test.task.domain.mapper;

import lombok.experimental.UtilityClass;
import org.locationtech.jts.geom.Point;
import org.test.task.api.dto.PlaceCreateDto;
import org.test.task.db.model.Place;

@UtilityClass
public class PlaceMapper {

    public static Place toPlace(PlaceCreateDto dto, Point point) {
        Place place = new Place();
        place.setName(dto.getName());
        place.setType(dto.getType());
        place.setDescription(dto.getDescription());
        place.setLocation(point);
        return place;
    }
}
