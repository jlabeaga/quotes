package com.example.quotes.application.port.in;

import com.example.quotes.application.port.in.CalculateQuoteCommand.AccommodationChoice;
import com.example.quotes.application.port.in.CalculateQuoteCommand.CourseChoice;
import com.example.quotes.application.port.in.CalculateQuoteCommand.InsuranceChoice;
import com.example.quotes.domain.exception.InvalidQuoteInputException;
import com.example.quotes.domain.valueobject.AccommodationId;
import com.example.quotes.domain.valueobject.Country;
import com.example.quotes.domain.valueobject.CourseId;
import com.example.quotes.domain.valueobject.Email;
import com.example.quotes.domain.valueobject.InsuranceId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CalculateQuoteCommandTest {

    private static final LocalDate START = LocalDate.of(2027, 1, 11);
    private static final LocalDate END = LocalDate.of(2027, 2, 5);

    private static final Email EMAIL = Email.of("john@example.com");
    private static final Country COUNTRY = Country.of("ES");
    private static final CourseChoice COURSE = new CourseChoice(new CourseId("course-1"), START, END);

    @Test
    void create_acceptsOnlyTheRequiredValues() {
        assertDoesNotThrow(() -> new CalculateQuoteCommand(EMAIL, COUNTRY, COURSE, null, null, null, null));
    }

    @Test
    void create_throwsInvalidQuoteInputException_whenARequiredValueIsMissing() {
        assertThrows(InvalidQuoteInputException.class,
                () -> new CalculateQuoteCommand(null, COUNTRY, COURSE, null, null, null, null));
        assertThrows(InvalidQuoteInputException.class,
                () -> new CalculateQuoteCommand(EMAIL, null, COURSE, null, null, null, null));
        assertThrows(InvalidQuoteInputException.class,
                () -> new CalculateQuoteCommand(EMAIL, COUNTRY, null, null, null, null, null));
    }

    @Test
    void courseChoice_throwsInvalidQuoteInputException_whenIdOrDatesAreInvalid() {
        assertThrows(InvalidQuoteInputException.class, () -> new CourseChoice(null, START, END));
        assertThrows(InvalidQuoteInputException.class, () -> new CourseChoice(new CourseId(" "), START, END));
        assertThrows(InvalidQuoteInputException.class, () -> new CourseChoice(new CourseId("c"), null, END));
        assertThrows(InvalidQuoteInputException.class, () -> new CourseChoice(new CourseId("c"), START, null));
        assertThrows(InvalidQuoteInputException.class,
                () -> new CourseChoice(new CourseId("c"), START, START.minusDays(1)));
    }

    @Test
    void accommodationChoice_throwsInvalidQuoteInputException_whenIdOrDatesAreInvalid() {
        assertThrows(InvalidQuoteInputException.class, () -> new AccommodationChoice(null, START, END));
        assertThrows(InvalidQuoteInputException.class,
                () -> new AccommodationChoice(new AccommodationId("a"), START, START.minusDays(1)));
    }

    @Test
    void insuranceChoice_throwsInvalidQuoteInputException_whenIdOrDatesAreInvalid() {
        assertThrows(InvalidQuoteInputException.class, () -> new InsuranceChoice(null, START, END));
        assertThrows(InvalidQuoteInputException.class,
                () -> new InsuranceChoice(new InsuranceId("i"), START, START.minusDays(1)));
    }

    @Test
    void choices_allowEndDateEqualToStartDate() {
        assertDoesNotThrow(() -> new CourseChoice(new CourseId("c"), START, START));
        assertDoesNotThrow(() -> new AccommodationChoice(new AccommodationId("a"), START, START));
        assertDoesNotThrow(() -> new InsuranceChoice(new InsuranceId("i"), START, START));
    }
}
