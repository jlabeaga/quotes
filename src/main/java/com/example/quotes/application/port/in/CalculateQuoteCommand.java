package com.example.quotes.application.port.in;

import com.example.quotes.domain.exception.InvalidQuoteInputException;
import com.example.quotes.domain.validation.Checks;
import com.example.quotes.domain.valueobject.AccommodationId;
import com.example.quotes.domain.valueobject.Country;
import com.example.quotes.domain.valueobject.CourseId;
import com.example.quotes.domain.valueobject.Email;
import com.example.quotes.domain.valueobject.InsuranceId;
import com.example.quotes.domain.valueobject.TransportId;

import java.time.LocalDate;

/**
 * Request to calculate a quote: who asks for it and which catalog products (identified by id)
 * the student wants, with the dates chosen for each of them. Prices and the rest of the product
 * data are not part of the command: they are retrieved from the catalog.
 * <p>
 * The email, the country of residence and the course are required. The accommodation, the insurance
 * and the transports are optional (null when they are not requested).
 *
 * @throws InvalidQuoteInputException if a required value is missing or a period has an end date before its start date
 */
public record CalculateQuoteCommand(
        Email email,
        Country countryOfResidence,
        CourseChoice course,
        AccommodationChoice accommodation,
        InsuranceChoice insurance,
        TransportId arrivalTransportId,
        TransportId departureTransportId) {

    private static final Checks<InvalidQuoteInputException> CHECK = Checks.throwing(InvalidQuoteInputException::new);

    public CalculateQuoteCommand {
        CHECK.required(email, "Email");
        CHECK.required(countryOfResidence, "Country of residence");
        CHECK.required(course, "Course");
    }

    public record CourseChoice(CourseId courseId, LocalDate startDate, LocalDate endDate) {
        public CourseChoice {
            CHECK.requiredId(courseId, "Course id");
            CHECK.requiredDateRange(startDate, endDate, "Course");
        }
    }

    public record AccommodationChoice(AccommodationId accommodationId, LocalDate startDate, LocalDate endDate) {
        public AccommodationChoice {
            CHECK.requiredId(accommodationId, "Accommodation id");
            CHECK.requiredDateRange(startDate, endDate, "Accommodation");
        }
    }

    public record InsuranceChoice(InsuranceId insuranceId, LocalDate startDate, LocalDate endDate) {
        public InsuranceChoice {
            CHECK.requiredId(insuranceId, "Insurance id");
            CHECK.requiredDateRange(startDate, endDate, "Insurance");
        }
    }
}
