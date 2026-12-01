package com.example.quotes.application.port.out;

import com.example.quotes.application.exception.CurrencyConversionException;
import com.example.quotes.domain.valueobject.Currency;
import com.example.quotes.domain.valueobject.Money;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Map;

/**
 * Output port to the external currency converter service.
 */
public interface CurrencyConverter {

    /**
     * Converts amounts expressed in one currency to another one.
     *
     * @return the converted amount of each of the given amounts, plus the date of the rate applied
     * @throws CurrencyConversionException if the conversion could not be obtained
     */
    Conversion convert(Currency from, Currency to, Collection<Money> amounts);

    /**
     * @param rate              the exchange rate applied (may be null if the service did not report it)
     * @param rateEffectiveDate the date of the exchange rate applied
     * @param amounts           the converted amount for each original amount
     */
    record Conversion(BigDecimal rate, LocalDate rateEffectiveDate, Map<Money, Money> amounts) {
    }
}
