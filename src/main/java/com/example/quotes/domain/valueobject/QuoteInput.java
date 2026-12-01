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
 * school as the course, the arrival transport must be of type ARRIVAL and the departure
 * transport of type DEPARTURE.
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
     *                                    insurance or transport belongs to a different school than the course,
     *                                    or if a transport has the wrong type for its role (arrival/departure)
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
            checkTransportType("Arrival transport", arrivalTransport, TransportType.ARRIVAL);
            checkSameSchool("Arrival transport", arrivalTransport.getSchoolId(), courseSchoolId);
        }
        if (departureTransport != null) {
            checkTransportType("Departure transport", departureTransport, TransportType.DEPARTURE);
            checkSameSchool("Departure transport", departureTransport.getSchoolId(), courseSchoolId);
        }
    }

    /**
     * The country where the student will study: the country of the course's school.
     * The prices of all the products are expressed in its currency.
     */
    public Country getDestinationCountry() {
        return course.course().getSchool().getCountry();
    }

    private static void checkTransportType(String productName, Transport transport, TransportType expectedType) {
        if (transport.getType() != expectedType) {
            throw new InvalidQuoteInputException(
                    productName + " must be of type " + expectedType + " but is " + transport.getType());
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
