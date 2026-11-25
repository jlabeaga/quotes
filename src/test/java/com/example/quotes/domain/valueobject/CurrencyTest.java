package com.example.quotes.domain.valueobject;

import com.example.quotes.domain.exception.InvalidCurrencyException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CurrencyTest {

    @Test
    void of_createsCurrency_whenCodeIsValid() {
        assertEquals("EUR", Currency.of("EUR").code());
    }

    @Test
    void of_normalizesCodeToUpperCase() {
        assertEquals(Currency.of("GBP"), Currency.of(" gbp "));
    }

    @Test
    void name_returnsEnglishDisplayName() {
        assertEquals("Euro", Currency.of("EUR").name());
        assertEquals("British Pound", Currency.of("gbp").name());
    }

    @Test
    void of_throwsInvalidCurrencyException_whenCodeIsNull() {
        assertThrows(InvalidCurrencyException.class, () -> Currency.of(null));
    }

    @Test
    void of_throwsInvalidCurrencyException_whenCodeIsNotAnIsoCode() {
        assertThrows(InvalidCurrencyException.class, () -> Currency.of("XXY"));
        assertThrows(InvalidCurrencyException.class, () -> Currency.of("EU"));
        assertThrows(InvalidCurrencyException.class, () -> Currency.of(""));
    }

    @Test
    void equals_isBasedOnCode() {
        assertEquals(Currency.of("USD"), Currency.of("USD"));
    }
}
