package com.example.quotes.domain.valueobject;

import com.example.quotes.domain.exception.InvalidCountryException;
import com.example.quotes.domain.exception.InvalidCurrencyException;

import java.util.Locale;
import java.util.Set;

/**
 * A country, identified by its ISO 3166-1 alpha-2 code (e.g. "ES", "GB").
 * The code is normalized to upper case.
 *
 * @throws InvalidCountryException if the code is null or not a valid ISO 3166-1 alpha-2 code
 */
public record Country(String code) {

    private static final Set<String> ISO_CODES = Set.of(Locale.getISOCountries());

    public Country {
        if (code == null) {
            throw new InvalidCountryException("Country code must not be null");
        }
        code = code.trim().toUpperCase(Locale.ROOT);
        if (!ISO_CODES.contains(code)) {
            throw new InvalidCountryException(
                    "Invalid ISO 3166-1 alpha-2 country code: '" + code + "'");
        }
    }

    /**
     * The English display name of the country (e.g. "Spain" for "ES"), derived from the code.
     */
    public String name() {
        return Locale.of("", code).getDisplayCountry(Locale.ENGLISH);
    }

    /**
     * The official currency of the country (e.g. EUR for "ES"), derived from the code.
     *
     * @throws InvalidCurrencyException if the country has no currency (e.g. Antarctica)
     */
    public Currency currency() {
        java.util.Currency currency = java.util.Currency.getInstance(Locale.of("", code));
        if (currency == null) {
            throw new InvalidCurrencyException("Country '" + code + "' has no currency");
        }
        return Currency.of(currency.getCurrencyCode());
    }

    public static Country of(String code) {
        return new Country(code);
    }
}
