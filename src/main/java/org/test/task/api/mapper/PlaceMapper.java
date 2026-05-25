package org.test.task.api.mapper;

import lombok.experimental.UtilityClass;
import org.test.task.api.dto.PlaceResponseDto;
import org.test.task.db.model.Place;

@UtilityClass
public class PlaceMapper {



    public static PlaceResponseDto toPlaceResponseDto(Place place) {
        return new PlaceResponseDto(
                place.getId(),
                place.getName(),
                place.getType(),
                place.getDescription(),
                place.getLocation().getY(),
                place.getLocation().getX()
        );
    }
}
