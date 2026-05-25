package org.test.task.domain.service.geometry;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.test.task.api.dto.PolygonPoint;

import java.util.List;

public interface GeometryService {

    Point createPoint(double lon, double lat);

    Polygon createPolygon(List<Coordinate> coordinates);
}