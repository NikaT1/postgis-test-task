package org.test.task.domain.service.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.test.task.api.dto.NearbyPlaceDto;
import org.test.task.constants.enums.PlaceType;
import org.test.task.db.model.Place;
import org.test.task.db.repository.PlaceRepository;
import org.test.task.domain.service.GeoAnalyticsService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GeoAnalyticsServiceImpl implements GeoAnalyticsService {
    private final PlaceRepository placeRepository;
    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<NearbyPlaceDto> searchNearby(double lat, double lon, double radiusMeters, PlaceType type, Pageable pageable) {
        Point center = geometryFactory.createPoint(new Coordinate(lon, lat));
        Page<Object[]> results = placeRepository.findWithinRadius(center, radiusMeters, type, pageable);
        return results.map(row -> {
            Place p = (Place) row[0];
            double dist = (Double) row[1];
            return new NearbyPlaceDto(p.getId(), p.getName(), p.getType(), p.getDescription(),
                    p.getLocation().getY(), p.getLocation().getX(), dist);
        });
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Place> findInsidePolygon(List<List<Double>> polygonCoords) {
        if (polygonCoords.size() < 3) {
            throw new IllegalArgumentException("Polygon must have at least 3 points");
        }
        StringBuilder wkt = new StringBuilder("POLYGON((");
        for (List<Double> coord : polygonCoords) {
            wkt.append(coord.get(0)).append(" ").append(coord.get(1)).append(",");
        }
        List<Double> first = polygonCoords.get(0);
        wkt.append(first.get(0)).append(" ").append(first.get(1)).append("))");
        String polygonWKT = wkt.toString();

        Query query = entityManager.createNativeQuery(
            "SELECT * FROM places WHERE ST_Within(location, ST_GeomFromText(:polygon, 4326))", Place.class);
        query.setParameter("polygon", polygonWKT);
        return query.getResultList();
    }
}