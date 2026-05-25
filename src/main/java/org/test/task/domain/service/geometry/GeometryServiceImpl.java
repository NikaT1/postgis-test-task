package org.test.task.domain.service.geometry;

import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.*;
import org.springframework.stereotype.Component;
import org.test.task.api.dto.PolygonPoint;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GeometryServiceImpl implements GeometryService {

    private final GeometryFactory geometryFactory;

    @Override
    public Point createPoint(double lon, double lat) {
        return geometryFactory.createPoint(new Coordinate(lon, lat));
    }

    @Override
    public Polygon createPolygon(List<Coordinate> coordinates) {
        if (coordinates.size() < 3) {
            throw new IllegalArgumentException("At least 3 points required");
        }

        List<Coordinate> closed = new ArrayList<>(coordinates);
        if (!closed.get(0).equals(closed.get(closed.size() - 1))) {
            closed.add(closed.get(0));
        }
        LinearRing ring = geometryFactory.createLinearRing(closed.toArray(new Coordinate[0]));
        return geometryFactory.createPolygon(ring);
    }
}
