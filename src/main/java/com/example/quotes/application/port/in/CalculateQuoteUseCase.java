package com.example.quotes.application.port.in;

import com.example.quotes.application.exception.ResourceNotFoundException;
import com.example.quotes.domain.exception.InvalidQuoteInputException;
import com.example.quotes.domain.valueobject.QuoteOutput;

/**
 * Input port: calculates the quote of a language course and its optional services.
 */
public interface CalculateQuoteUseCase {

    /**
     * @throws InvalidQuoteInputException if the command is null or the requested products are inconsistent
     * @throws ResourceNotFoundException  if any of the requested products does not exist in the catalog
     */
    QuoteOutput calculate(CalculateQuoteCommand command);
}
