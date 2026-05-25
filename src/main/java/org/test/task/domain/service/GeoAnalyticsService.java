package org.test.task.domain.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.test.task.api.dto.NearbyPlaceDto;
import org.test.task.api.dto.PolygonPoint;
import org.test.task.constants.enums.PlaceType;
import org.test.task.db.model.Place;

import java.util.List;

public interface GeoAnalyticsService {

    Page<NearbyPlaceDto> searchNearby(double lat, double lon, double radiusMeters, PlaceType type,
                                      Pageable pageable);

    List<Place> findInsidePolygon(List<PolygonPoint> polygonPoints);
}