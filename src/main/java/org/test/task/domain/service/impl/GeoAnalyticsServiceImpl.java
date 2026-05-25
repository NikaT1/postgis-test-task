package org.test.task.domain.service.impl;

import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.test.task.api.dto.NearbyPlaceDto;
import org.test.task.api.dto.PolygonPoint;
import org.test.task.constants.enums.PlaceType;
import org.test.task.db.model.Place;
import org.test.task.db.repository.PlaceRepository;
import org.test.task.domain.service.GeoAnalyticsService;
import org.test.task.domain.service.geometry.GeometryService;

import java.util.List;

import static org.test.task.domain.mapper.PlaceMapper.toCoordinates;
import static org.test.task.domain.mapper.PlaceMapper.toNearbyDto;

@Service
@RequiredArgsConstructor
public class GeoAnalyticsServiceImpl implements GeoAnalyticsService {
    private final PlaceRepository placeRepository;
    private final GeometryService geometryService;

    @Override
    public Page<NearbyPlaceDto> searchNearby(double lat, double lon, double radiusMeters,
                                             PlaceType type, Pageable pageable) {
        Point center = geometryService.createPoint(lon, lat);
        Page<Object[]> results = placeRepository.findWithinRadius(center.toText(), radiusMeters, type.name(), pageable);
        return results.map(row -> {
            Place place = (Place) row[0];
            double distance = (double) row[1];
            return toNearbyDto(place, distance);
        });
    }

    @Override
    public List<Place> findInsidePolygon(List<PolygonPoint> polygonPoints) {
        Polygon polygon = geometryService.createPolygon(toCoordinates(polygonPoints));
        return placeRepository.findInsidePolygon(polygon.toText());
    }
}