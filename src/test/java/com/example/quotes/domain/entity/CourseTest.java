package com.example.quotes.domain.entity;

import com.example.quotes.domain.exception.InvalidCourseException;
import com.example.quotes.domain.valueobject.CourseId;
import com.example.quotes.domain.valueobject.CourseType;
import com.example.quotes.domain.valueobject.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CourseTest {

    static Course.CourseBuilder validBuilder() {
        return Course.builder()
                .id(new CourseId("course-1"))
                .type(CourseType.FIXED_LENGTH)
                .name("General English")
                .startDate(LocalDate.of(2027, 1, 11))
                .endDate(LocalDate.of(2027, 2, 5))
                .unitPrice(new Money(new BigDecimal("250.00")))
                .school(SchoolTest.validBuilder().build());
    }

    @Test
    void build_createsCourse_whenAllFieldsArePresent() {
        assertDoesNotThrow(() -> validBuilder().build());
    }

    @Test
    void build_keepsValues() {
        Course course = validBuilder().build();

        assertEquals(new CourseId("course-1"), course.getId());
        assertEquals(CourseType.FIXED_LENGTH, course.getType());
        assertEquals("General English", course.getName());
        assertEquals(LocalDate.of(2027, 1, 11), course.getStartDate());
        assertEquals(LocalDate.of(2027, 2, 5), course.getEndDate());
        assertEquals(new Money(new BigDecimal("250")), course.getUnitPrice());
    }

    @Test
    void build_throwsInvalidCourseException_whenAllFieldsAreMissing() {
        assertThrows(InvalidCourseException.class, () -> Course.builder().build());
    }

    @Test
    void build_throwsInvalidCourseException_whenIdIsMissingOrBlank() {
        assertThrows(InvalidCourseException.class, () -> validBuilder().id(null).build());
        assertThrows(InvalidCourseException.class, () -> validBuilder().id(new CourseId(null)).build());
        assertThrows(InvalidCourseException.class, () -> validBuilder().id(new CourseId(" ")).build());
    }

    @Test
    void build_throwsInvalidCourseException_whenTypeIsMissing() {
        assertThrows(InvalidCourseException.class, () -> validBuilder().type(null).build());
    }

    @Test
    void build_throwsInvalidCourseException_whenNameIsMissingOrBlank() {
        assertThrows(InvalidCourseException.class, () -> validBuilder().name(null).build());
        assertThrows(InvalidCourseException.class, () -> validBuilder().name("  ").build());
    }

    @Test
    void build_throwsInvalidCourseException_whenStartDateIsMissing() {
        assertThrows(InvalidCourseException.class, () -> validBuilder().startDate(null).build());
    }

    @Test
    void build_throwsInvalidCourseException_whenEndDateIsMissing() {
        assertThrows(InvalidCourseException.class, () -> validBuilder().endDate(null).build());
    }

    @Test
    void build_throwsInvalidCourseException_whenUnitPriceIsMissing() {
        assertThrows(InvalidCourseException.class, () -> validBuilder().unitPrice(null).build());
    }

    @Test
    void build_allowsEndDateEqualToStartDate() {
        LocalDate day = LocalDate.of(2027, 1, 11);
        assertDoesNotThrow(() -> validBuilder().startDate(day).endDate(day).build());
    }

    @Test
    void build_throwsInvalidCourseException_whenEndDateIsBeforeStartDate() {
        LocalDate start = LocalDate.of(2027, 1, 11);
        assertThrows(InvalidCourseException.class,
                () -> validBuilder().startDate(start).endDate(start.minusDays(1)).build());
    }

    @Test
    void build_allowsZeroUnitPrice() {
        assertDoesNotThrow(() -> validBuilder().unitPrice(Money.ZERO).build());
    }

    @Test
    void build_throwsInvalidCourseException_whenUnitPriceIsNegative() {
        assertThrows(InvalidCourseException.class,
                () -> validBuilder().unitPrice(new Money(new BigDecimal("-0.01"))).build());
    }

    @Test
    void build_throwsInvalidCourseException_whenSchoolIsMissing() {
        assertThrows(InvalidCourseException.class, () -> validBuilder().school(null).build());
    }
}
