package com.example.books.health;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * Simple custom Actuator HealthIndicator exposed as "bookCatalog" under /actuator/health.
 */
@Component("bookCatalog")
public class BookCatalogHealthIndicator implements HealthIndicator {

    private final boolean catalogReady;

    public BookCatalogHealthIndicator(@Value("${app.health.catalog-ready:true}") boolean catalogReady) {
        this.catalogReady = catalogReady;
    }

    @Override
    public Health health() {
        if (catalogReady) {
            return Health.up()
                    .withDetail("catalogReady", true)
                    .withDetail("message", "Book catalog service is ready")
                    .build();
        }
        return Health.down()
                .withDetail("catalogReady", false)
                .withDetail("message", "Book catalog service is temporarily unavailable")
                .build();
    }
}
