package com.example.quotes.domain.valueobject;

import com.example.quotes.domain.entity.Accommodation;
import com.example.quotes.domain.entity.Course;
import com.example.quotes.domain.entity.Insurance;
import com.example.quotes.domain.entity.Transport;
import com.example.quotes.domain.exception.InvalidQuoteInputException;
import com.example.quotes.domain.validation.Checks;
import lombok.Builder;
import lombok.Getter;

import java.time.OffsetDateTime;

/**
 * The data needed to calculate a quote.
 * Required: email, quoteDate, countryOfResidence and course.
 * Optional: accommodation, insurance, arrivalTransport and departureTransport.
 */
@Getter
public class QuoteInput {
    private static final Checks<InvalidQuoteInputException> CHECK = Checks.throwing(InvalidQuoteInputException::new);

    private final Email email;
    private final OffsetDateTime quoteDate;
    private final Country countryOfResidence;
    private final Course course;
    private final Accommodation accommodation;
    private final Insurance insurance;
    private final Transport arrivalTransport;
    private final Transport departureTransport;

    /**
     * @throws InvalidQuoteInputException if any of the required fields (email, quoteDate,
     *                                    countryOfResidence, course) is null
     */
    @Builder
    private QuoteInput(Email email,
                       OffsetDateTime quoteDate,
                       Country countryOfResidence,
                       Course course,
                       Accommodation accommodation,
                       Insurance insurance,
                       Transport arrivalTransport,
                       Transport departureTransport) {
        this.email = CHECK.required(email, "Email");
        this.quoteDate = CHECK.required(quoteDate, "Quote date");
        this.countryOfResidence = CHECK.required(countryOfResidence, "Country of residence");
        this.course = CHECK.required(course, "Course");
        this.accommodation = accommodation;
        this.insurance = insurance;
        this.arrivalTransport = arrivalTransport;
        this.departureTransport = departureTransport;
    }
}
