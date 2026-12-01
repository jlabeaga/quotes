package com.example.quotes.domain.valueobject;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * The amounts of a quote converted to another currency (the currency of the country of residence),
 * so that the student can see what the products cost in her own currency. As in {@link QuoteOutput},
 * the subtotal of a product that was not requested is null.
 *
 * @param currency          the currency the amounts are expressed in
 * @param rate              the exchange rate that was applied (1 unit of the original currency in this currency)
 * @param rateEffectiveDate the date of the exchange rate that was applied
 */
public record ConvertedQuote(
        Currency currency,
        BigDecimal rate,
        LocalDate rateEffectiveDate,
        Money courseSubtotal,
        Money accommodationSubtotal,
        Money insuranceSubtotal,
        Money arrivalTransportSubtotal,
        Money departureTransportSubtotal,
        Money total) {
}
