package org.test.task.domain.mapper;

import lombok.experimental.UtilityClass;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Point;
import org.test.task.api.dto.NearbyPlaceDto;
import org.test.task.api.dto.PlaceCreateDto;
import org.test.task.api.dto.PolygonPoint;
import org.test.task.db.model.Place;

import java.util.List;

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

    public static NearbyPlaceDto toNearbyDto(Place place, double distanceMeters) {
        return new NearbyPlaceDto(
                place.getId(),
                place.getName(),
                place.getType(),
                place.getDescription(),
                place.getLocation().getY(),
                place.getLocation().getX(),
                distanceMeters
        );
    }

    public static List<Coordinate> toCoordinates(List<PolygonPoint> polygonPoints) {
        return polygonPoints.stream()
                .map(point -> new Coordinate(point.getLon(), point.getLat()))
                .toList();
    }

}
