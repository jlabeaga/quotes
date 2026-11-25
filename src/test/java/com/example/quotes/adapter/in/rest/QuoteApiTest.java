package com.example.quotes.adapter.in.rest;

import com.example.quotes.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End to end: HTTP request -> controller -> use case -> JPA adapters -> PostgreSQL (Testcontainers)
 * -> domain calculation -> HTTP response. Every test rolls back its data.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
@Sql("/sql/seed-catalog.sql")
class QuoteApiTest {

    @Autowired
    private MockMvc mockMvc;

    private ResultActions postQuote(String body) throws Exception {
        return mockMvc.perform(post("/api/quotes").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void calculate_quotesAllTheProductsWithTheCatalogPricesAndTheRequestedDates() throws Exception {
        postQuote("""
                {
                  "email": "john@example.com",
                  "countryOfResidence": "ES",
                  "course": {"id": "course-fixed", "startDate": "2027-01-11", "endDate": "2027-02-08"},
                  "accommodation": {"id": "acc-1", "startDate": "2027-01-11", "endDate": "2027-02-08"},
                  "insurance": {"id": "ins-1", "startDate": "2027-01-11", "endDate": "2027-02-08"},
                  "arrivalTransportId": "tr-arrival",
                  "departureTransportId": "tr-departure"
                }
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseSubtotal").value(900.00))
                .andExpect(jsonPath("$.accommodationSubtotal").value(560.00))   // 28 days x 20
                .andExpect(jsonPath("$.insuranceSubtotal").value(72.50))        // 29 days x 2.50
                .andExpect(jsonPath("$.arrivalTransportSubtotal").value(40.00))
                .andExpect(jsonPath("$.departureTransportSubtotal").value(45.00))
                .andExpect(jsonPath("$.total").value(1617.50));
    }

    @Test
    void calculate_chargesAFlexibleCoursePerWeek() throws Exception {
        postQuote("""
                {
                  "email": "john@example.com",
                  "countryOfResidence": "ES",
                  "course": {"id": "course-flex", "startDate": "2027-01-11", "endDate": "2027-02-08"}
                }
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseSubtotal").value(400.00))   // 4 weeks x 100
                .andExpect(jsonPath("$.total").value(400.00))
                .andExpect(jsonPath("$.accommodationSubtotal").doesNotExist());
    }

    @Test
    void calculate_chargesAPerDayCourseIncludingTheEndDay() throws Exception {
        postQuote("""
                {
                  "email": "john@example.com",
                  "countryOfResidence": "ES",
                  "course": {"id": "course-day", "startDate": "2027-01-11", "endDate": "2027-01-15"}
                }
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(150.00));   // 5 days x 30
    }

    @Test
    void calculate_returns404_whenTheCourseDoesNotExist() throws Exception {
        postQuote("""
                {
                  "email": "john@example.com",
                  "countryOfResidence": "ES",
                  "course": {"id": "nope", "startDate": "2027-01-11", "endDate": "2027-02-08"}
                }
                """)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Course not found: nope"));
    }

    @Test
    void calculate_returns404_whenAnAccommodationDoesNotExist() throws Exception {
        postQuote("""
                {
                  "email": "john@example.com",
                  "countryOfResidence": "ES",
                  "course": {"id": "course-fixed", "startDate": "2027-01-11", "endDate": "2027-02-08"},
                  "accommodation": {"id": "nope", "startDate": "2027-01-11", "endDate": "2027-02-08"}
                }
                """)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Accommodation not found: nope"));
    }

    @Test
    void calculate_returns400_whenTheAccommodationBelongsToAnotherSchool() throws Exception {
        postQuote("""
                {
                  "email": "john@example.com",
                  "countryOfResidence": "ES",
                  "course": {"id": "course-fixed", "startDate": "2027-01-11", "endDate": "2027-02-08"},
                  "accommodation": {"id": "acc-other", "startDate": "2027-01-11", "endDate": "2027-02-08"}
                }
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail")
                        .value("Accommodation school (school-2) must be the same as the course school (school-1)"));
    }

    @Test
    void calculate_returns400_whenTheArrivalTransportIsADepartureTransport() throws Exception {
        postQuote("""
                {
                  "email": "john@example.com",
                  "countryOfResidence": "ES",
                  "course": {"id": "course-fixed", "startDate": "2027-01-11", "endDate": "2027-02-08"},
                  "arrivalTransportId": "tr-departure"
                }
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Arrival transport must be of type ARRIVAL but is DEPARTURE"));
    }

    @Test
    void calculate_returns400_whenTheRequestIsIncomplete() throws Exception {
        postQuote("{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());
    }
}
