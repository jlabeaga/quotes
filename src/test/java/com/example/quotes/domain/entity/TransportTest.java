package com.example.quotes.domain.entity;

import com.example.quotes.domain.exception.InvalidTransportException;
import com.example.quotes.domain.valueobject.Money;
import com.example.quotes.domain.valueobject.SchoolId;
import com.example.quotes.domain.valueobject.TransportId;
import com.example.quotes.domain.valueobject.TransportType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransportTest {

    static Transport.TransportBuilder validBuilder() {
        return Transport.builder()
                .id(new TransportId("tr-1"))
                .type(TransportType.DEPARTURE)
                .name("Airport transfer")
                .unitPrice(new Money(new BigDecimal("40.00")))
                .schoolId(new SchoolId("school-1"));
    }

    @Test
    void build_createsTransport_whenAllFieldsArePresent() {
        assertDoesNotThrow(() -> validBuilder().build());
    }

    @Test
    void build_keepsValues() {
        Transport transport = validBuilder().build();

        assertEquals(new TransportId("tr-1"), transport.getId());
        assertEquals(TransportType.DEPARTURE, transport.getType());
        assertEquals("Airport transfer", transport.getName());
        assertEquals(new Money(new BigDecimal("40")), transport.getUnitPrice());
        assertEquals(new SchoolId("school-1"), transport.getSchoolId());
    }

    @Test
    void build_throwsInvalidTransportException_whenAllFieldsAreMissing() {
        assertThrows(InvalidTransportException.class, () -> Transport.builder().build());
    }

    @Test
    void build_throwsInvalidTransportException_whenIdIsMissingOrBlank() {
        assertThrows(InvalidTransportException.class, () -> validBuilder().id(null).build());
        assertThrows(InvalidTransportException.class, () -> validBuilder().id(new TransportId(null)).build());
        assertThrows(InvalidTransportException.class, () -> validBuilder().id(new TransportId(" ")).build());
    }

    @Test
    void build_throwsInvalidTransportException_whenTypeIsMissing() {
        assertThrows(InvalidTransportException.class, () -> validBuilder().type(null).build());
    }

    @Test
    void build_throwsInvalidTransportException_whenNameIsMissingOrBlank() {
        assertThrows(InvalidTransportException.class, () -> validBuilder().name(null).build());
        assertThrows(InvalidTransportException.class, () -> validBuilder().name(" ").build());
    }

    @Test
    void build_throwsInvalidTransportException_whenUnitPriceIsMissing() {
        assertThrows(InvalidTransportException.class, () -> validBuilder().unitPrice(null).build());
    }

    @Test
    void build_allowsZeroUnitPrice() {
        assertDoesNotThrow(() -> validBuilder().unitPrice(Money.ZERO).build());
    }

    @Test
    void build_throwsInvalidTransportException_whenUnitPriceIsNegative() {
        assertThrows(InvalidTransportException.class,
                () -> validBuilder().unitPrice(new Money(new BigDecimal("-0.01"))).build());
    }

    @Test
    void build_throwsInvalidTransportException_whenSchoolIdIsMissingOrBlank() {
        assertThrows(InvalidTransportException.class, () -> validBuilder().schoolId(null).build());
        assertThrows(InvalidTransportException.class, () -> validBuilder().schoolId(new SchoolId(" ")).build());
    }
}
