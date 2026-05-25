package org.test.task.db.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DatabaseIndexInitializer {

    @PersistenceContext
    private EntityManager entityManager;

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void createGiSTIndex() {
        entityManager.createNativeQuery(
            "CREATE INDEX IF NOT EXISTS places_location_gix ON places USING GIST (location)"
        ).executeUpdate();
    }
}