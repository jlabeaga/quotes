package com.example.quotes.adapter.out.persistence.mapper;

import com.example.quotes.adapter.out.persistence.entity.AccommodationJpaEntity;
import com.example.quotes.adapter.out.persistence.entity.CourseJpaEntity;
import com.example.quotes.adapter.out.persistence.entity.InsuranceJpaEntity;
import com.example.quotes.adapter.out.persistence.entity.SchoolJpaEntity;
import com.example.quotes.adapter.out.persistence.entity.TransportJpaEntity;
import com.example.quotes.domain.entity.Accommodation;
import com.example.quotes.domain.entity.Course;
import com.example.quotes.domain.entity.Insurance;
import com.example.quotes.domain.entity.Transport;
import com.example.quotes.domain.exception.InvalidCourseException;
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

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CatalogJpaMapperTest {

    private static SchoolJpaEntity school() {
        SchoolJpaEntity school = new SchoolJpaEntity();
        school.setId("school-1");
        school.setName("London School");
        school.setCountry("GB");
        school.setAddress("1 Oxford Street, London");
        return school;
    }

    private static CourseJpaEntity course() {
        CourseJpaEntity course = new CourseJpaEntity();
        course.setId("course-1");
        course.setType(CourseType.PER_DAY);
        course.setName("Daily English");
        course.setUnitPrice(new BigDecimal("30.00"));
        course.setSchool(school());
        return course;
    }

    @Test
    void toDomain_mapsACourseWithItsSchool() {
        Course course = CatalogJpaMapper.toDomain(course());

        assertEquals(new CourseId("course-1"), course.getId());
        assertEquals(CourseType.PER_DAY, course.getType());
        assertEquals("Daily English", course.getName());
        assertEquals(new Money(new BigDecimal("30")), course.getUnitPrice());
        assertEquals(new SchoolId("school-1"), course.getSchool().getId());
        assertEquals("London School", course.getSchool().getName());
        assertEquals(Country.of("GB"), course.getSchool().getCountry());
        assertEquals("1 Oxford Street, London", course.getSchool().getAddress());
    }

    @Test
    void toDomain_mapsAnAccommodation() {
        AccommodationJpaEntity entity = new AccommodationJpaEntity();
        entity.setId("acc-1");
        entity.setName("Host family");
        entity.setAddress("5 Baker Street, London");
        entity.setUnitPrice(new BigDecimal("20.00"));
        entity.setSchoolId("school-1");

        Accommodation accommodation = CatalogJpaMapper.toDomain(entity);

        assertEquals(new AccommodationId("acc-1"), accommodation.getId());
        assertEquals("Host family", accommodation.getName());
        assertEquals("5 Baker Street, London", accommodation.getAddress());
        assertEquals(new Money(new BigDecimal("20")), accommodation.getUnitPrice());
        assertEquals(new SchoolId("school-1"), accommodation.getSchoolId());
    }

    @Test
    void toDomain_mapsAnInsurance_withAndWithoutDescription() {
        InsuranceJpaEntity entity = new InsuranceJpaEntity();
        entity.setId("ins-1");
        entity.setName("Health and accident");
        entity.setDescription("Covers health and accidents");
        entity.setUnitPrice(new BigDecimal("2.50"));
        entity.setSchoolId("school-1");

        Insurance insurance = CatalogJpaMapper.toDomain(entity);

        assertEquals(new InsuranceId("ins-1"), insurance.getId());
        assertEquals("Covers health and accidents", insurance.getDescription());
        assertEquals(new Money(new BigDecimal("2.50")), insurance.getUnitPrice());

        entity.setDescription(null);
        assertNull(CatalogJpaMapper.toDomain(entity).getDescription());
    }

    @Test
    void toDomain_mapsATransport() {
        TransportJpaEntity entity = new TransportJpaEntity();
        entity.setId("tr-1");
        entity.setType(TransportType.DEPARTURE);
        entity.setName("Accommodation to airport");
        entity.setUnitPrice(new BigDecimal("45.00"));
        entity.setSchoolId("school-1");

        Transport transport = CatalogJpaMapper.toDomain(entity);

        assertEquals(new TransportId("tr-1"), transport.getId());
        assertEquals(TransportType.DEPARTURE, transport.getType());
        assertEquals(new Money(new BigDecimal("45")), transport.getUnitPrice());
        assertEquals(new SchoolId("school-1"), transport.getSchoolId());
    }

    @Test
    void toDomain_failsWithTheDomainException_whenTheStoredDataIsInvalid() {
        CourseJpaEntity course = course();
        course.setUnitPrice(new BigDecimal("-1.00"));

        assertThrows(InvalidCourseException.class, () -> CatalogJpaMapper.toDomain(course));
    }
}
