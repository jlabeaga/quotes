package com.example.quotes;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.exception.FlywayValidateException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Checks that the development sample catalog (profile "dev") loads, is idempotent
 * and produces valid quotes.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Import(TestcontainersConfiguration.class)
class DevSampleDataTest {

    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private Flyway flyway;
    @Autowired
    private DataSource dataSource;
    @Autowired
    private MockMvc mockMvc;

    private int count(String table) {
        return jdbc.queryForObject("SELECT count(*) FROM " + table, Integer.class);
    }

    @Test
    void devProfile_loadsTheSampleCatalog() {
        assertEquals(3, count("school"));
        assertEquals(8, count("course"));
        assertEquals(4, count("accommodation"));
        assertEquals(4, count("insurance"));
        assertEquals(6, count("transport"));
    }

    @Test
    void migrate_isIdempotent_whenTheSampleDataIsAlreadyLoaded() {
        assertEquals(0, flyway.migrate().migrationsExecuted);
        assertEquals(8, count("course"));
    }

    /**
     * The database now has the dev repeatable migration applied. Without the "dev" profile that migration
     * is not on the classpath: a strict Flyway fails the validation, one that ignores missing repeatable
     * migrations (what application.properties configures) accepts it.
     */
    @Test
    void databaseUsedWithDevProfile_canBeValidatedWithoutIt_onlyIgnoringMissingRepeatableMigrations() {
        Flyway strict = Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration")
                .ignoreMigrationPatterns("*:future")
                .load();
        assertThrows(FlywayValidateException.class, strict::validate);

        Flyway tolerant = Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration")
                .ignoreMigrationPatterns("*:future", "repeatable:missing")
                .load();
        assertDoesNotThrow(tolerant::validate);
    }

    @Test
    void sampleCatalog_producesAQuote() throws Exception {
        mockMvc.perform(post("/api/quotes").contentType(MediaType.APPLICATION_JSON).content("""
                        {
                          "email": "john@example.com",
                          "countryOfResidence": "ES",
                          "course": {"id": "course-london-general-4w", "startDate": "2027-01-11", "endDate": "2027-02-08"},
                          "accommodation": {"id": "acc-london-host", "startDate": "2027-01-11", "endDate": "2027-02-08"},
                          "insurance": {"id": "ins-london-basic", "startDate": "2027-01-11", "endDate": "2027-02-08"},
                          "arrivalTransportId": "tr-london-arrival",
                          "departureTransportId": "tr-london-departure"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseSubtotal").value(1100.00))
                .andExpect(jsonPath("$.accommodationSubtotal").value(1064.00))   // 28 days x 38
                .andExpect(jsonPath("$.insuranceSubtotal").value(52.20))         // 29 days x 1.80
                .andExpect(jsonPath("$.total").value(2326.20));
    }
}
