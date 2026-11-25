package com.example.quotes.domain.valueobject;

import com.example.quotes.domain.entity.Insurance;
import com.example.quotes.domain.exception.InvalidQuoteInputException;
import com.example.quotes.domain.validation.Checks;

import java.time.LocalDate;

/**
 * A catalog insurance chosen by the student for a period of time.
 * The insurance and both dates are required and the end date must not be before the start date.
 *
 * @throws InvalidQuoteInputException if the insurance or any date is null, or the end date is before the start date
 */
public record InsuranceSelection(Insurance insurance, LocalDate startDate, LocalDate endDate) {

    private static final Checks<InvalidQuoteInputException> CHECK = Checks.throwing(InvalidQuoteInputException::new);

    public InsuranceSelection {
        CHECK.required(insurance, "Insurance");
        CHECK.requiredDateRange(startDate, endDate, "Insurance");
    }
}
