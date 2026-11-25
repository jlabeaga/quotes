package com.example.quotes.domain.valueobject;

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
 * The course, accommodation and insurance are selections: a catalog product plus the dates
 * chosen by the student. Every optional product that is present must belong to the same
 * school as the course.
 */
@Getter
public class QuoteInput {
    private static final Checks<InvalidQuoteInputException> CHECK = Checks.throwing(InvalidQuoteInputException::new);

    private final Email email;
    private final OffsetDateTime quoteDate;
    private final Country countryOfResidence;
    private final CourseSelection course;
    private final AccommodationSelection accommodation;
    private final InsuranceSelection insurance;
    private final Transport arrivalTransport;
    private final Transport departureTransport;

    /**
     * @throws InvalidQuoteInputException if any of the required fields (email, quoteDate,
     *                                    countryOfResidence, course) is null, or if any accommodation,
     *                                    insurance or transport belongs to a different school than the course
     */
    @Builder
    private QuoteInput(Email email,
                       OffsetDateTime quoteDate,
                       Country countryOfResidence,
                       CourseSelection course,
                       AccommodationSelection accommodation,
                       InsuranceSelection insurance,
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

        SchoolId courseSchoolId = course.course().getSchool().getId();
        if (accommodation != null) {
            checkSameSchool("Accommodation", accommodation.accommodation().getSchoolId(), courseSchoolId);
        }
        if (insurance != null) {
            checkSameSchool("Insurance", insurance.insurance().getSchoolId(), courseSchoolId);
        }
        if (arrivalTransport != null) {
            checkSameSchool("Arrival transport", arrivalTransport.getSchoolId(), courseSchoolId);
        }
        if (departureTransport != null) {
            checkSameSchool("Departure transport", departureTransport.getSchoolId(), courseSchoolId);
        }
    }

    private static void checkSameSchool(String productName, SchoolId productSchoolId, SchoolId courseSchoolId) {
        if (!productSchoolId.equals(courseSchoolId)) {
            throw new InvalidQuoteInputException(
                    productName + " school (" + productSchoolId.getValue()
                            + ") must be the same as the course school (" + courseSchoolId.getValue() + ")");
        }
    }
}
