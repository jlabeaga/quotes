package com.example.quotes.domain.valueobject;

import com.example.quotes.domain.exception.InvalidQuoteInputException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.OffsetDateTime;

import static com.example.quotes.domain.valueobject.SelectionFixtures.accommodation;
import static com.example.quotes.domain.valueobject.SelectionFixtures.course;
import static com.example.quotes.domain.valueobject.SelectionFixtures.insurance;
import static com.example.quotes.domain.valueobject.SelectionFixtures.transport;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QuoteInputTest {

    private static final LocalDate START = LocalDate.of(2027, 1, 11);
    private static final LocalDate END = LocalDate.of(2027, 2, 5);

    private static QuoteInput.QuoteInputBuilder validBuilder() {
        return QuoteInput.builder()
                .email(Email.of("john@example.com"))
                .quoteDate(OffsetDateTime.now())
                .countryOfResidence(Country.of("ES"))
                .course(new CourseSelection(course("school-1"), START, END));
    }

    private static AccommodationSelection accommodationSelection(String schoolId) {
        return new AccommodationSelection(accommodation(schoolId), START, END);
    }

    private static InsuranceSelection insuranceSelection(String schoolId) {
        return new InsuranceSelection(insurance(schoolId), START, END);
    }

    @Test
    void build_createsInput_whenRequiredFieldsArePresent() {
        assertDoesNotThrow(() -> validBuilder().build());
    }

    @Test
    void build_keepsValues() {
        QuoteInput input = validBuilder().build();

        assertEquals(Email.of("john@example.com"), input.getEmail());
        assertEquals(Country.of("ES"), input.getCountryOfResidence());
        assertEquals(START, input.getCourse().startDate());
        assertEquals(END, input.getCourse().endDate());
    }

    @Test
    void build_throwsInvalidQuoteInputException_whenAllFieldsAreMissing() {
        assertThrows(InvalidQuoteInputException.class, () -> QuoteInput.builder().build());
    }

    @Test
    void build_throwsInvalidQuoteInputException_whenEmailIsMissing() {
        assertThrows(InvalidQuoteInputException.class, () -> validBuilder().email(null).build());
    }

    @Test
    void build_throwsInvalidQuoteInputException_whenQuoteDateIsMissing() {
        assertThrows(InvalidQuoteInputException.class, () -> validBuilder().quoteDate(null).build());
    }

    @Test
    void build_throwsInvalidQuoteInputException_whenCountryOfResidenceIsMissing() {
        assertThrows(InvalidQuoteInputException.class, () -> validBuilder().countryOfResidence(null).build());
    }

    @Test
    void build_throwsInvalidQuoteInputException_whenCourseIsMissing() {
        assertThrows(InvalidQuoteInputException.class, () -> validBuilder().course(null).build());
    }

    // --- every product must belong to the course school ---------------------

    @Test
    void build_createsInput_whenAllProductsBelongToTheCourseSchool() {
        assertDoesNotThrow(() -> validBuilder()
                .accommodation(accommodationSelection("school-1"))
                .insurance(insuranceSelection("school-1"))
                .arrivalTransport(transport(TransportType.ARRIVAL, "school-1"))
                .departureTransport(transport(TransportType.DEPARTURE, "school-1"))
                .build());
    }

    @Test
    void build_throwsInvalidQuoteInputException_whenAccommodationBelongsToAnotherSchool() {
        assertThrows(InvalidQuoteInputException.class,
                () -> validBuilder().accommodation(accommodationSelection("school-2")).build());
    }

    @Test
    void build_throwsInvalidQuoteInputException_whenInsuranceBelongsToAnotherSchool() {
        assertThrows(InvalidQuoteInputException.class,
                () -> validBuilder().insurance(insuranceSelection("school-2")).build());
    }

    @Test
    void build_throwsInvalidQuoteInputException_whenArrivalTransportBelongsToAnotherSchool() {
        assertThrows(InvalidQuoteInputException.class,
                () -> validBuilder().arrivalTransport(transport(TransportType.ARRIVAL, "school-2")).build());
    }

    @Test
    void build_throwsInvalidQuoteInputException_whenDepartureTransportBelongsToAnotherSchool() {
        assertThrows(InvalidQuoteInputException.class,
                () -> validBuilder().departureTransport(transport(TransportType.DEPARTURE, "school-2")).build());
    }

    // --- transports must have the right type --------------------------------

    @Test
    void build_throwsInvalidQuoteInputException_whenArrivalTransportIsADepartureTransport() {
        assertThrows(InvalidQuoteInputException.class,
                () -> validBuilder().arrivalTransport(transport(TransportType.DEPARTURE, "school-1")).build());
    }

    @Test
    void build_throwsInvalidQuoteInputException_whenDepartureTransportIsAnArrivalTransport() {
        assertThrows(InvalidQuoteInputException.class,
                () -> validBuilder().departureTransport(transport(TransportType.ARRIVAL, "school-1")).build());
    }
}
