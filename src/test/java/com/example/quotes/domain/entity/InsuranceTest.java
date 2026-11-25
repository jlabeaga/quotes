package com.example.quotes.domain.entity;

import com.example.quotes.domain.exception.InvalidInsuranceException;
import com.example.quotes.domain.valueobject.InsuranceId;
import com.example.quotes.domain.valueobject.Money;
import com.example.quotes.domain.valueobject.SchoolId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InsuranceTest {

    static Insurance.InsuranceBuilder validBuilder() {
        return Insurance.builder()
                .id(new InsuranceId("ins-1"))
                .name("Health and accident")
                .description("Covers health and accidents")
                .startDate(LocalDate.of(2027, 1, 10))
                .endDate(LocalDate.of(2027, 2, 6))
                .unitPrice(new Money(new BigDecimal("15.00")))
                .schoolId(new SchoolId("school-1"));
    }

    @Test
    void build_createsInsurance_whenAllFieldsArePresent() {
        assertDoesNotThrow(() -> validBuilder().build());
    }

    @Test
    void build_keepsValues() {
        Insurance insurance = validBuilder().build();

        assertEquals(new InsuranceId("ins-1"), insurance.getId());
        assertEquals("Health and accident", insurance.getName());
        assertEquals("Covers health and accidents", insurance.getDescription());
        assertEquals(LocalDate.of(2027, 1, 10), insurance.getStartDate());
        assertEquals(LocalDate.of(2027, 2, 6), insurance.getEndDate());
        assertEquals(new Money(new BigDecimal("15")), insurance.getUnitPrice());
        assertEquals(new SchoolId("school-1"), insurance.getSchoolId());
    }

    @Test
    void build_allowsMissingDescription() {
        Insurance insurance = assertDoesNotThrow(() -> validBuilder().description(null).build());

        assertNull(insurance.getDescription());
    }

    @Test
    void build_throwsInvalidInsuranceException_whenAllFieldsAreMissing() {
        assertThrows(InvalidInsuranceException.class, () -> Insurance.builder().build());
    }

    @Test
    void build_throwsInvalidInsuranceException_whenIdIsMissingOrBlank() {
        assertThrows(InvalidInsuranceException.class, () -> validBuilder().id(null).build());
        assertThrows(InvalidInsuranceException.class, () -> validBuilder().id(new InsuranceId(null)).build());
        assertThrows(InvalidInsuranceException.class, () -> validBuilder().id(new InsuranceId(" ")).build());
    }

    @Test
    void build_throwsInvalidInsuranceException_whenNameIsMissingOrBlank() {
        assertThrows(InvalidInsuranceException.class, () -> validBuilder().name(null).build());
        assertThrows(InvalidInsuranceException.class, () -> validBuilder().name(" ").build());
    }

    @Test
    void build_throwsInvalidInsuranceException_whenStartDateIsMissing() {
        assertThrows(InvalidInsuranceException.class, () -> validBuilder().startDate(null).build());
    }

    @Test
    void build_throwsInvalidInsuranceException_whenEndDateIsMissing() {
        assertThrows(InvalidInsuranceException.class, () -> validBuilder().endDate(null).build());
    }

    @Test
    void build_throwsInvalidInsuranceException_whenUnitPriceIsMissing() {
        assertThrows(InvalidInsuranceException.class, () -> validBuilder().unitPrice(null).build());
    }

    @Test
    void build_allowsEndDateEqualToStartDate() {
        LocalDate day = LocalDate.of(2027, 1, 10);
        assertDoesNotThrow(() -> validBuilder().startDate(day).endDate(day).build());
    }

    @Test
    void build_throwsInvalidInsuranceException_whenEndDateIsBeforeStartDate() {
        LocalDate start = LocalDate.of(2027, 1, 10);
        assertThrows(InvalidInsuranceException.class,
                () -> validBuilder().startDate(start).endDate(start.minusDays(1)).build());
    }

    @Test
    void build_allowsZeroUnitPrice() {
        assertDoesNotThrow(() -> validBuilder().unitPrice(Money.ZERO).build());
    }

    @Test
    void build_throwsInvalidInsuranceException_whenUnitPriceIsNegative() {
        assertThrows(InvalidInsuranceException.class,
                () -> validBuilder().unitPrice(new Money(new BigDecimal("-0.01"))).build());
    }

    @Test
    void build_throwsInvalidInsuranceException_whenSchoolIdIsMissingOrBlank() {
        assertThrows(InvalidInsuranceException.class, () -> validBuilder().schoolId(null).build());
        assertThrows(InvalidInsuranceException.class, () -> validBuilder().schoolId(new SchoolId(" ")).build());
    }
}
