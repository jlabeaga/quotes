package com.example.quotes.domain.valueobject;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class QuoteOutput {

    /** Currency of all the amounts: the one of the destination country (the school's country). */
    private Currency currency;

    private Money courseSubtotal;
    private Money accommodationSubtotal;
    private Money insuranceSubtotal;
    private Money arrivalTransportSubtotal;
    private Money departureTransportSubtotal;
    private Money total;

    /** The same amounts in the currency of the country of residence. Null if not needed or not available. */
    private ConvertedQuote converted;

}
