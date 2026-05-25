package org.test.task.db.repository;

import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.test.task.constants.enums.PlaceType;
import org.test.task.db.model.Place;

import java.util.List;

public interface PlaceRepository extends JpaRepository<Place, Long> {
    @Query(value = """
            SELECT p, ST_Distance(p.location, :center) AS distance
            FROM Place p
            WHERE ST_DWithin(p.location, :center, :radiusInMeters)
            AND (:type IS NULL OR p.type = :type)
            ORDER BY distance
            """)
    Page<Object[]> findWithinRadius(@Param("center") Point center,
                                    @Param("radiusInMeters") double radiusInMeters,
                                    @Param("type") PlaceType type,
                                    Pageable pageable);

    @Query("SELECT p FROM Place p WHERE within(p.location, :polygon) = true")
    List<Place> findInsidePolygon(@Param("polygon") Polygon polygon);
}