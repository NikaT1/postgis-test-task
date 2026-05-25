package org.test.task.domain.service.geometry;

import org.locationtech.jts.geom.Point;

public interface GeometryService {

    Point createPoint(double lon, double lat);
}