package com.example.quotes.domain.valueobject;

import com.example.quotes.domain.entity.Accommodation;
import com.example.quotes.domain.entity.Course;
import com.example.quotes.domain.entity.Insurance;
import com.example.quotes.domain.entity.School;
import com.example.quotes.domain.entity.Transport;

import java.math.BigDecimal;

/**
 * Test fixtures: valid catalog products belonging to a given school.
 */
final class SelectionFixtures {

    private SelectionFixtures() {
    }

    static Course course(String schoolId) {
        return Course.builder()
                .id(new CourseId("course-1"))
                .type(CourseType.FIXED_LENGTH)
                .name("General English")
                .unitPrice(new Money(new BigDecimal("250.00")))
                .school(School.builder()
                        .id(new SchoolId(schoolId))
                        .name("London School")
                        .country(Country.of("GB"))
                        .address("1 Oxford Street, London")
                        .build())
                .build();
    }

    static Accommodation accommodation(String schoolId) {
        return Accommodation.builder()
                .id(new AccommodationId("acc-1"))
                .name("Host family")
                .address("5 Baker Street, London")
                .unitPrice(new Money(new BigDecimal("20.00")))
                .schoolId(new SchoolId(schoolId))
                .build();
    }

    static Insurance insurance(String schoolId) {
        return Insurance.builder()
                .id(new InsuranceId("ins-1"))
                .name("Health and accident")
                .unitPrice(new Money(new BigDecimal("2.50")))
                .schoolId(new SchoolId(schoolId))
                .build();
    }

    static Transport transport(TransportType type, String schoolId) {
        return Transport.builder()
                .id(new TransportId("tr-" + type))
                .type(type)
                .name("Airport transfer")
                .unitPrice(new Money(new BigDecimal("40.00")))
                .schoolId(new SchoolId(schoolId))
                .build();
    }
}
