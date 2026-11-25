package com.example.quotes.domain.valueobject;

import com.example.quotes.domain.entity.Accommodation;
import com.example.quotes.domain.exception.InvalidQuoteInputException;
import com.example.quotes.domain.validation.Checks;

import java.time.LocalDate;

/**
 * A catalog accommodation chosen by the student for a period of time.
 * The accommodation and both dates are required and the end date must not be before the start date.
 *
 * @throws InvalidQuoteInputException if the accommodation or any date is null, or the end date is before the start date
 */
public record AccommodationSelection(Accommodation accommodation, LocalDate startDate, LocalDate endDate) {

    private static final Checks<InvalidQuoteInputException> CHECK = Checks.throwing(InvalidQuoteInputException::new);

    public AccommodationSelection {
        CHECK.required(accommodation, "Accommodation");
        CHECK.requiredDateRange(startDate, endDate, "Accommodation");
    }
}
