package com.example.quotes.adapter.out.persistence;

import com.example.quotes.TestcontainersConfiguration;
import com.example.quotes.domain.entity.Accommodation;
import com.example.quotes.domain.entity.Course;
import com.example.quotes.domain.entity.Insurance;
import com.example.quotes.domain.entity.Transport;
import com.example.quotes.domain.valueobject.AccommodationId;
import com.example.quotes.domain.valueobject.Country;
import com.example.quotes.domain.valueobject.CourseId;
import com.example.quotes.domain.valueobject.CourseType;
import com.example.quotes.domain.valueobject.InsuranceId;
import com.example.quotes.domain.valueobject.Money;
import com.example.quotes.domain.valueobject.SchoolId;
import com.example.quotes.domain.valueobject.TransportId;
import com.example.quotes.domain.valueobject.TransportType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Runs the four repository adapters against a real PostgreSQL (Testcontainers) with the Flyway schema.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({
        TestcontainersConfiguration.class,
        CourseRepositoryAdapter.class,
        AccommodationRepositoryAdapter.class,
        InsuranceRepositoryAdapter.class,
        TransportRepositoryAdapter.class})
@Sql("/sql/seed-catalog.sql")
class RepositoryAdaptersTest {

    @Autowired
    private CourseRepositoryAdapter courses;
    @Autowired
    private AccommodationRepositoryAdapter accommodations;
    @Autowired
    private InsuranceRepositoryAdapter insurances;
    @Autowired
    private TransportRepositoryAdapter transports;

    private static Money money(String amount) {
        return new Money(new BigDecimal(amount));
    }

    @Test
    void courses_findById_returnsTheCourseWithItsSchool() {
        Course course = courses.findById(new CourseId("course-flex")).orElseThrow();

        assertEquals(new CourseId("course-flex"), course.getId());
        assertEquals(CourseType.FLEXIBLE_DURATION, course.getType());
        assertEquals("Flexible English", course.getName());
        assertEquals(money("100"), course.getUnitPrice());
        assertEquals(new SchoolId("school-1"), course.getSchool().getId());
        assertEquals("London School", course.getSchool().getName());
        assertEquals(Country.of("GB"), course.getSchool().getCountry());
        assertEquals("1 Oxford Street, London", course.getSchool().getAddress());
    }

    @Test
    void courses_findById_returnsEmpty_whenTheCourseDoesNotExist() {
        assertTrue(courses.findById(new CourseId("nope")).isEmpty());
    }

    @Test
    void accommodations_findById_returnsTheAccommodation() {
        Accommodation accommodation = accommodations.findById(new AccommodationId("acc-1")).orElseThrow();

        assertEquals("Host family", accommodation.getName());
        assertEquals("5 Baker Street, London", accommodation.getAddress());
        assertEquals(money("20"), accommodation.getUnitPrice());
        assertEquals(new SchoolId("school-1"), accommodation.getSchoolId());
    }

    @Test
    void accommodations_findById_returnsEmpty_whenTheAccommodationDoesNotExist() {
        assertTrue(accommodations.findById(new AccommodationId("nope")).isEmpty());
    }

    @Test
    void insurances_findById_returnsTheInsurance() {
        Insurance insurance = insurances.findById(new InsuranceId("ins-1")).orElseThrow();

        assertEquals("Health and accident", insurance.getName());
        assertEquals("Covers health and accidents", insurance.getDescription());
        assertEquals(money("2.50"), insurance.getUnitPrice());
        assertEquals(new SchoolId("school-1"), insurance.getSchoolId());
    }

    @Test
    void insurances_findById_returnsEmpty_whenTheInsuranceDoesNotExist() {
        assertTrue(insurances.findById(new InsuranceId("nope")).isEmpty());
    }

    @Test
    void transports_findById_returnsTheTransportWithItsType() {
        Transport arrival = transports.findById(new TransportId("tr-arrival")).orElseThrow();
        Transport departure = transports.findById(new TransportId("tr-departure")).orElseThrow();

        assertEquals(TransportType.ARRIVAL, arrival.getType());
        assertEquals(money("40"), arrival.getUnitPrice());
        assertEquals(TransportType.DEPARTURE, departure.getType());
        assertEquals(money("45"), departure.getUnitPrice());
    }

    @Test
    void transports_findById_returnsEmpty_whenTheTransportDoesNotExist() {
        Optional<Transport> transport = transports.findById(new TransportId("nope"));

        assertTrue(transport.isEmpty());
    }
}
