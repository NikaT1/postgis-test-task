package org.test.task.db.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.test.task.db.model.Place;

import java.util.List;

public interface PlaceRepository extends JpaRepository<Place, Long> {
    @Query(value = """
            SELECT p.*, ST_Distance(p.location, ST_GeomFromText(:centerWkt, 4326)) AS distance
            FROM places p
            WHERE ST_DWithin(p.location, ST_GeomFromText(:centerWkt, 4326), :radiusMeters)
            AND (:type IS NULL OR p.type = CAST(:type AS text))
            ORDER BY distance
            """, countQuery = """
            SELECT COUNT(*)
            FROM places p
            WHERE ST_DWithin(p.location, ST_GeomFromText(:centerWkt, 4326), :radiusMeters)
            AND (:type IS NULL OR p.type = CAST(:type AS text))
            """, nativeQuery = true)
    Page<Object[]> findWithinRadius(@Param("centerWkt") String center,
                                    @Param("radiusMeters") double radiusMeters,
                                    @Param("type") String type,
                                    Pageable pageable);

    @Query(value = """
            SELECT * FROM places
            WHERE ST_Within(location, ST_GeomFromText(:polygonWkt, 4326))
            """, nativeQuery = true)
    List<Place> findInsidePolygon(@Param("polygonWkt") String polygon);
}