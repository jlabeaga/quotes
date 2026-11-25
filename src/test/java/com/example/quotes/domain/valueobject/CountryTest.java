package com.example.quotes.domain.valueobject;

import com.example.quotes.domain.exception.InvalidCountryException;
import com.example.quotes.domain.exception.InvalidCurrencyException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CountryTest {

    @Test
    void of_createsCountry_whenCodeIsValid() {
        assertEquals("ES", Country.of("ES").code());
    }

    @Test
    void of_normalizesCodeToUpperCase() {
        assertEquals(Country.of("GB"), Country.of(" gb "));
    }

    @Test
    void name_returnsEnglishDisplayName() {
        assertEquals("Spain", Country.of("ES").name());
        assertEquals("United Kingdom", Country.of("gb").name());
    }

    @Test
    void currency_returnsOfficialCurrency() {
        assertEquals(Currency.of("EUR"), Country.of("ES").currency());
        assertEquals(Currency.of("GBP"), Country.of("gb").currency());
    }

    @Test
    void currency_throwsInvalidCurrencyException_whenCountryHasNoCurrency() {
        assertThrows(InvalidCurrencyException.class, () -> Country.of("AQ").currency());
    }

    @Test
    void of_throwsInvalidCountryException_whenCodeIsNull() {
        assertThrows(InvalidCountryException.class, () -> Country.of(null));
    }

    @Test
    void of_throwsInvalidCountryException_whenCodeIsNotAnIsoCode() {
        assertThrows(InvalidCountryException.class, () -> Country.of("XX"));
        assertThrows(InvalidCountryException.class, () -> Country.of("ESP"));
        assertThrows(InvalidCountryException.class, () -> Country.of(""));
    }

    @Test
    void equals_isBasedOnCode() {
        assertEquals(Country.of("FR"), Country.of("FR"));
    }
}
