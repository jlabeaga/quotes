package com.example.quotes.domain.valueobject;

import com.example.quotes.domain.entity.Course;
import com.example.quotes.domain.entity.School;
import com.example.quotes.domain.exception.InvalidQuoteInputException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QuoteInputTest {

    private static QuoteInput.QuoteInputBuilder validBuilder() {
        return QuoteInput.builder()
                .email(Email.of("john@example.com"))
                .quoteDate(OffsetDateTime.now())
                .countryOfResidence(Country.of("ES"))
                .course(validCourse());
    }

    private static Course validCourse() {
        return Course.builder()
                .id(new CourseId("course-1"))
                .type(CourseType.FIXED_LENGTH)
                .name("General English")
                .startDate(LocalDate.of(2027, 1, 11))
                .endDate(LocalDate.of(2027, 2, 5))
                .unitPrice(new Money(new BigDecimal("250.00")))
                .school(School.builder()
                        .id(new SchoolId("school-1"))
                        .name("London School")
                        .country(Country.of("GB"))
                        .address("1 Oxford Street, London")
                        .build())
                .build();
    }

    @Test
    void build_createsInput_whenRequiredFieldsArePresent() {
        assertDoesNotThrow(() -> validBuilder().build());
    }

    @Test
    void build_keepsValues() {
        QuoteInput input = validBuilder().build();

        assertEquals(Email.of("john@example.com"), input.getEmail());
        assertEquals(Country.of("ES"), input.getCountryOfResidence());
    }

    @Test
    void build_throwsInvalidQuoteInputException_whenAllFieldsAreMissing() {
        assertThrows(InvalidQuoteInputException.class, () -> QuoteInput.builder().build());
    }

    @Test
    void build_throwsInvalidQuoteInputException_whenEmailIsMissing() {
        assertThrows(InvalidQuoteInputException.class, () -> validBuilder().email(null).build());
    }

    @Test
    void build_throwsInvalidQuoteInputException_whenQuoteDateIsMissing() {
        assertThrows(InvalidQuoteInputException.class, () -> validBuilder().quoteDate(null).build());
    }

    @Test
    void build_throwsInvalidQuoteInputException_whenCountryOfResidenceIsMissing() {
        assertThrows(InvalidQuoteInputException.class, () -> validBuilder().countryOfResidence(null).build());
    }

    @Test
    void build_throwsInvalidQuoteInputException_whenCourseIsMissing() {
        assertThrows(InvalidQuoteInputException.class, () -> validBuilder().course(null).build());
    }
}
