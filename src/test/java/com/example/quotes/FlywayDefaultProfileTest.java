package com.example.quotes;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.flyway.autoconfigure.FlywayProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Without the "dev" profile the dev sample data migration is not on the classpath, so Flyway must
 * be configured to tolerate it when a database was previously used with that profile.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class FlywayDefaultProfileTest {

    @Autowired
    private FlywayProperties flywayProperties;

    @Test
    void defaultProfile_ignoresMissingRepeatableMigrations() {
        assertEquals(List.of("*:future", "repeatable:missing"), flywayProperties.getIgnoreMigrationPatterns());
    }
}
