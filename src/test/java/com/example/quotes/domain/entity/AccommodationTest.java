package com.example.quotes.domain.entity;

import com.example.quotes.domain.exception.InvalidAccommodationException;
import com.example.quotes.domain.valueobject.AccommodationId;
import com.example.quotes.domain.valueobject.Money;
import com.example.quotes.domain.valueobject.SchoolId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccommodationTest {

    static Accommodation.AccommodationBuilder validBuilder() {
        return Accommodation.builder()
                .id(new AccommodationId("acc-1"))
                .name("Host family")
                .address("5 Baker Street, London")
                .startDate(LocalDate.of(2027, 1, 10))
                .endDate(LocalDate.of(2027, 2, 6))
                .unitPrice(new Money(new BigDecimal("120.00")))
                .schoolId(new SchoolId("school-1"));
    }

    @Test
    void build_createsAccommodation_whenAllFieldsArePresent() {
        assertDoesNotThrow(() -> validBuilder().build());
    }

    @Test
    void build_keepsValues() {
        Accommodation accommodation = validBuilder().build();

        assertEquals(new AccommodationId("acc-1"), accommodation.getId());
        assertEquals("Host family", accommodation.getName());
        assertEquals("5 Baker Street, London", accommodation.getAddress());
        assertEquals(LocalDate.of(2027, 1, 10), accommodation.getStartDate());
        assertEquals(LocalDate.of(2027, 2, 6), accommodation.getEndDate());
        assertEquals(new Money(new BigDecimal("120")), accommodation.getUnitPrice());
        assertEquals(new SchoolId("school-1"), accommodation.getSchoolId());
    }

    @Test
    void build_throwsInvalidAccommodationException_whenAllFieldsAreMissing() {
        assertThrows(InvalidAccommodationException.class, () -> Accommodation.builder().build());
    }

    @Test
    void build_throwsInvalidAccommodationException_whenIdIsMissingOrBlank() {
        assertThrows(InvalidAccommodationException.class, () -> validBuilder().id(null).build());
        assertThrows(InvalidAccommodationException.class, () -> validBuilder().id(new AccommodationId(null)).build());
        assertThrows(InvalidAccommodationException.class, () -> validBuilder().id(new AccommodationId(" ")).build());
    }

    @Test
    void build_throwsInvalidAccommodationException_whenNameIsMissingOrBlank() {
        assertThrows(InvalidAccommodationException.class, () -> validBuilder().name(null).build());
        assertThrows(InvalidAccommodationException.class, () -> validBuilder().name(" ").build());
    }

    @Test
    void build_throwsInvalidAccommodationException_whenAddressIsMissingOrBlank() {
        assertThrows(InvalidAccommodationException.class, () -> validBuilder().address(null).build());
        assertThrows(InvalidAccommodationException.class, () -> validBuilder().address(" ").build());
    }

    @Test
    void build_throwsInvalidAccommodationException_whenStartDateIsMissing() {
        assertThrows(InvalidAccommodationException.class, () -> validBuilder().startDate(null).build());
    }

    @Test
    void build_throwsInvalidAccommodationException_whenEndDateIsMissing() {
        assertThrows(InvalidAccommodationException.class, () -> validBuilder().endDate(null).build());
    }

    @Test
    void build_throwsInvalidAccommodationException_whenUnitPriceIsMissing() {
        assertThrows(InvalidAccommodationException.class, () -> validBuilder().unitPrice(null).build());
    }

    @Test
    void build_allowsEndDateEqualToStartDate() {
        LocalDate day = LocalDate.of(2027, 1, 10);
        assertDoesNotThrow(() -> validBuilder().startDate(day).endDate(day).build());
    }

    @Test
    void build_throwsInvalidAccommodationException_whenEndDateIsBeforeStartDate() {
        LocalDate start = LocalDate.of(2027, 1, 10);
        assertThrows(InvalidAccommodationException.class,
                () -> validBuilder().startDate(start).endDate(start.minusDays(1)).build());
    }

    @Test
    void build_allowsZeroUnitPrice() {
        assertDoesNotThrow(() -> validBuilder().unitPrice(Money.ZERO).build());
    }

    @Test
    void build_throwsInvalidAccommodationException_whenUnitPriceIsNegative() {
        assertThrows(InvalidAccommodationException.class,
                () -> validBuilder().unitPrice(new Money(new BigDecimal("-0.01"))).build());
    }

    @Test
    void build_throwsInvalidAccommodationException_whenSchoolIdIsMissingOrBlank() {
        assertThrows(InvalidAccommodationException.class, () -> validBuilder().schoolId(null).build());
        assertThrows(InvalidAccommodationException.class, () -> validBuilder().schoolId(new SchoolId(" ")).build());
    }
}
