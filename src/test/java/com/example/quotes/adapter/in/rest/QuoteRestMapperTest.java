package com.example.quotes.adapter.in.rest;

import com.example.quotes.adapter.in.rest.QuoteRequest.ProductPeriod;
import com.example.quotes.application.port.in.CalculateQuoteCommand;
import com.example.quotes.domain.exception.InvalidCountryException;
import com.example.quotes.domain.exception.InvalidEmailException;
import com.example.quotes.domain.valueobject.AccommodationId;
import com.example.quotes.domain.valueobject.Country;
import com.example.quotes.domain.valueobject.CourseId;
import com.example.quotes.domain.valueobject.Email;
import com.example.quotes.domain.valueobject.InsuranceId;
import com.example.quotes.domain.valueobject.Money;
import com.example.quotes.domain.valueobject.QuoteOutput;
import com.example.quotes.domain.valueobject.TransportId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QuoteRestMapperTest {

    private static final LocalDate START = LocalDate.of(2027, 1, 11);
    private static final LocalDate END = LocalDate.of(2027, 2, 8);

    private static Money money(String amount) {
        return new Money(new BigDecimal(amount));
    }

    @Test
    void toCommand_mapsAllTheFields() {
        QuoteRequest request = new QuoteRequest(
                "john@example.com", "ES",
                new ProductPeriod("course-1", START, END),
                new ProductPeriod("acc-1", START, END.minusDays(1)),
                new ProductPeriod("ins-1", START, END),
                "tr-arrival", "tr-departure");

        CalculateQuoteCommand command = QuoteRestMapper.toCommand(request);

        assertEquals(Email.of("john@example.com"), command.email());
        assertEquals(Country.of("ES"), command.countryOfResidence());
        assertEquals(new CourseId("course-1"), command.course().courseId());
        assertEquals(START, command.course().startDate());
        assertEquals(END, command.course().endDate());
        assertEquals(new AccommodationId("acc-1"), command.accommodation().accommodationId());
        assertEquals(END.minusDays(1), command.accommodation().endDate());
        assertEquals(new InsuranceId("ins-1"), command.insurance().insuranceId());
        assertEquals(new TransportId("tr-arrival"), command.arrivalTransportId());
        assertEquals(new TransportId("tr-departure"), command.departureTransportId());
    }

    @Test
    void toCommand_leavesOptionalProductsNull_whenTheyAreNotRequested() {
        QuoteRequest request = new QuoteRequest(
                "john@example.com", "ES",
                new ProductPeriod("course-1", START, END),
                null, null, null, null);

        CalculateQuoteCommand command = QuoteRestMapper.toCommand(request);

        assertNull(command.accommodation());
        assertNull(command.insurance());
        assertNull(command.arrivalTransportId());
        assertNull(command.departureTransportId());
    }

    @Test
    void toCommand_throwsInvalidEmailException_whenEmailIsNotValid() {
        QuoteRequest request = new QuoteRequest(
                "not-an-email", "ES", new ProductPeriod("course-1", START, END), null, null, null, null);

        assertThrows(InvalidEmailException.class, () -> QuoteRestMapper.toCommand(request));
    }

    @Test
    void toCommand_throwsInvalidCountryException_whenCountryIsNotValid() {
        QuoteRequest request = new QuoteRequest(
                "john@example.com", "XX", new ProductPeriod("course-1", START, END), null, null, null, null);

        assertThrows(InvalidCountryException.class, () -> QuoteRestMapper.toCommand(request));
    }

    @Test
    void toResponse_mapsTheAmounts() {
        QuoteOutput output = new QuoteOutput();
        output.setCourseSubtotal(money("900"));
        output.setAccommodationSubtotal(money("560"));
        output.setInsuranceSubtotal(money("72.50"));
        output.setArrivalTransportSubtotal(money("40"));
        output.setDepartureTransportSubtotal(money("45"));
        output.setTotal(money("1617.50"));

        QuoteResponse response = QuoteRestMapper.toResponse(output);

        assertEquals(money("900").getAmount(), response.courseSubtotal());
        assertEquals(money("560").getAmount(), response.accommodationSubtotal());
        assertEquals(money("72.50").getAmount(), response.insuranceSubtotal());
        assertEquals(money("40").getAmount(), response.arrivalTransportSubtotal());
        assertEquals(money("45").getAmount(), response.departureTransportSubtotal());
        assertEquals(money("1617.50").getAmount(), response.total());
    }

    @Test
    void toResponse_leavesNotRequestedSubtotalsNull() {
        QuoteOutput output = new QuoteOutput();
        output.setCourseSubtotal(money("900"));
        output.setTotal(money("900"));

        QuoteResponse response = QuoteRestMapper.toResponse(output);

        assertNull(response.accommodationSubtotal());
        assertNull(response.insuranceSubtotal());
        assertNull(response.arrivalTransportSubtotal());
        assertNull(response.departureTransportSubtotal());
        assertEquals(money("900").getAmount(), response.total());
    }
}
