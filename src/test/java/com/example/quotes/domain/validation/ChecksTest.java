package com.example.quotes.domain.validation;

import com.example.quotes.domain.valueobject.Money;
import com.example.quotes.domain.valueobject.SchoolId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ChecksTest {

    static class TestException extends RuntimeException {
        TestException(String message) {
            super(message);
        }
    }

    private final Checks<TestException> check = Checks.throwing(TestException::new);

    @Test
    void required_returnsValue_whenNotNull() {
        Object value = new Object();
        assertSame(value, check.required(value, "Field"));
    }

    @Test
    void required_throwsDomainException_whenNull() {
        TestException e = assertThrows(TestException.class, () -> check.required(null, "Field"));
        assertEquals("Field must not be empty", e.getMessage());
    }

    @Test
    void requiredText_returnsValue_whenNotBlank() {
        assertEquals("abc", check.requiredText("abc", "Field"));
    }

    @Test
    void requiredText_throwsDomainException_whenNullOrBlank() {
        assertThrows(TestException.class, () -> check.requiredText(null, "Field"));
        assertThrows(TestException.class, () -> check.requiredText("", "Field"));
        assertThrows(TestException.class, () -> check.requiredText("  ", "Field"));
    }

    @Test
    void requiredId_returnsId_whenValid() {
        SchoolId id = new SchoolId("school-1");
        assertSame(id, check.requiredId(id, "Id"));
    }

    @Test
    void requiredId_throwsDomainException_whenNullOrBlank() {
        assertThrows(TestException.class, () -> check.requiredId(null, "Id"));
        assertThrows(TestException.class, () -> check.requiredId(new SchoolId(null), "Id"));
        assertThrows(TestException.class, () -> check.requiredId(new SchoolId(" "), "Id"));
    }

    @Test
    void requiredNonNegative_allowsZeroAndPositive() {
        assertDoesNotThrow(() -> check.requiredNonNegative(Money.ZERO, "Price"));
        assertDoesNotThrow(() -> check.requiredNonNegative(new Money(BigDecimal.TEN), "Price"));
    }

    @Test
    void requiredNonNegative_throwsDomainException_whenNullOrNegative() {
        assertThrows(TestException.class, () -> check.requiredNonNegative(null, "Price"));
        TestException e = assertThrows(TestException.class,
                () -> check.requiredNonNegative(new Money(new BigDecimal("-0.01")), "Price"));
        assertEquals("Price must not be negative", e.getMessage());
    }

    @Test
    void requiredDateRange_allowsSameDayAndLaterEndDate() {
        LocalDate day = LocalDate.of(2027, 1, 11);
        assertDoesNotThrow(() -> check.requiredDateRange(day, day, "Thing"));
        assertDoesNotThrow(() -> check.requiredDateRange(day, day.plusDays(1), "Thing"));
    }

    @Test
    void requiredDateRange_throwsDomainException_whenEndDateIsBeforeStartDate() {
        LocalDate day = LocalDate.of(2027, 1, 11);
        assertThrows(TestException.class, () -> check.requiredDateRange(day, day.minusDays(1), "Thing"));
    }

    @Test
    void requiredDateRange_throwsDomainException_whenADateIsMissing() {
        LocalDate day = LocalDate.of(2027, 1, 11);
        TestException e = assertThrows(TestException.class, () -> check.requiredDateRange(null, day, "Thing"));
        assertEquals("Thing start date must not be empty", e.getMessage());
        e = assertThrows(TestException.class, () -> check.requiredDateRange(day, null, "Thing"));
        assertEquals("Thing end date must not be empty", e.getMessage());
    }
}
