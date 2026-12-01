package com.example.quotes.application.service;

import com.example.quotes.application.exception.AccommodationNotFoundException;
import com.example.quotes.application.exception.CourseNotFoundException;
import com.example.quotes.application.exception.CurrencyConversionException;
import com.example.quotes.application.exception.InsuranceNotFoundException;
import com.example.quotes.application.exception.TransportNotFoundException;
import com.example.quotes.application.port.in.CalculateQuoteCommand;
import com.example.quotes.application.port.in.CalculateQuoteCommand.AccommodationChoice;
import com.example.quotes.application.port.in.CalculateQuoteCommand.CourseChoice;
import com.example.quotes.application.port.in.CalculateQuoteCommand.InsuranceChoice;
import com.example.quotes.application.port.out.AccommodationRepository;
import com.example.quotes.application.port.out.CourseRepository;
import com.example.quotes.application.port.out.CurrencyConverter;
import com.example.quotes.application.port.out.InsuranceRepository;
import com.example.quotes.application.port.out.TransportRepository;
import com.example.quotes.domain.entity.Accommodation;
import com.example.quotes.domain.entity.Course;
import com.example.quotes.domain.entity.Insurance;
import com.example.quotes.domain.entity.School;
import com.example.quotes.domain.entity.Transport;
import com.example.quotes.domain.exception.InvalidQuoteInputException;
import com.example.quotes.domain.service.QuoteCalculator;
import com.example.quotes.domain.valueobject.AccommodationId;
import com.example.quotes.domain.valueobject.Country;
import com.example.quotes.domain.valueobject.CourseId;
import com.example.quotes.domain.valueobject.CourseType;
import com.example.quotes.domain.valueobject.Currency;
import com.example.quotes.domain.valueobject.Email;
import com.example.quotes.domain.valueobject.InsuranceId;
import com.example.quotes.domain.valueobject.Money;
import com.example.quotes.domain.valueobject.QuoteInput;
import com.example.quotes.domain.valueobject.QuoteOutput;
import com.example.quotes.domain.valueobject.SchoolId;
import com.example.quotes.domain.valueobject.TransportId;
import com.example.quotes.domain.valueobject.TransportType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class QuoteServiceTest {

    private static final SchoolId SCHOOL_ID = new SchoolId("school-1");
    private static final LocalDate START = LocalDate.of(2027, 1, 11);
    private static final LocalDate END = START.plusWeeks(4);
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-11-25T10:00:00Z"), ZoneOffset.UTC);

    private static final Email EMAIL = Email.of("john@example.com");
    private static final Country COUNTRY = Country.of("ES");

    private static final CourseId COURSE_ID = new CourseId("course-1");
    private static final AccommodationId ACCOMMODATION_ID = new AccommodationId("acc-1");
    private static final InsuranceId INSURANCE_ID = new InsuranceId("ins-1");
    private static final TransportId ARRIVAL_ID = new TransportId("tr-arrival");
    private static final TransportId DEPARTURE_ID = new TransportId("tr-departure");

    private final CourseRepository courses = mock(CourseRepository.class);
    private final AccommodationRepository accommodations = mock(AccommodationRepository.class);
    private final InsuranceRepository insurances = mock(InsuranceRepository.class);
    private final TransportRepository transports = mock(TransportRepository.class);
    private final CurrencyConverter converter = mock(CurrencyConverter.class);

    private final QuoteService service =
            new QuoteService(courses, accommodations, insurances, transports, new QuoteCalculator(), converter, CLOCK);

    @BeforeEach
    void converterIsDownByDefault() {
        doThrow(new CurrencyConversionException("down")).when(converter).convert(any(), any(), any());
    }

    // --- currency conversion -------------------------------------------------

    /** The converter doubles every amount, with the rate of 2027-01-01. */
    private void givenConverterDoublesAmounts() {
        doAnswer(invocation -> {
            Map<Money, Money> converted = new LinkedHashMap<>();
            for (Money amount : invocation.<java.util.Collection<Money>>getArgument(2)) {
                converted.put(amount, amount.multiply(2));
            }
            return new CurrencyConverter.Conversion(new BigDecimal("2"), LocalDate.of(2027, 1, 1), converted);
        }).when(converter).convert(any(), any(), any());
    }

    @Test
    void calculate_addsTheAmountsConvertedToTheCurrencyOfTheCountryOfResidence() {
        givenAllProductsExist();
        givenConverterDoublesAmounts();

        QuoteOutput output = service.calculate(fullCommand());

        assertEquals(Currency.of("GBP"), output.getCurrency());          // school in GB
        assertNotNull(output.getConverted());
        assertEquals(Currency.of("EUR"), output.getConverted().currency()); // resident in ES
        assertEquals(new BigDecimal("2"), output.getConverted().rate());
        assertEquals(LocalDate.of(2027, 1, 1), output.getConverted().rateEffectiveDate());
        assertEquals(money("1800"), output.getConverted().courseSubtotal());
        assertEquals(money("1120"), output.getConverted().accommodationSubtotal());
        assertEquals(money("3235"), output.getConverted().total());
        verify(converter).convert(eq(Currency.of("GBP")), eq(Currency.of("EUR")), any());
    }

    @Test
    void calculate_returnsTheQuoteWithoutConvertedAmounts_whenTheConverterFails() {
        givenAllProductsExist();
        doThrow(new CurrencyConversionException("down")).when(converter).convert(any(), any(), any());

        QuoteOutput output = service.calculate(fullCommand());

        assertEquals(money("1617.50"), output.getTotal());
        assertNull(output.getConverted());
    }

    @Test
    void calculate_doesNotCallTheConverter_whenBothCurrenciesAreTheSame() {
        givenAllProductsExist();
        CalculateQuoteCommand command = fullCommand();
        CalculateQuoteCommand britishResident = new CalculateQuoteCommand(command.email(), Country.of("GB"),
                command.course(), command.accommodation(), command.insurance(),
                command.arrivalTransportId(), command.departureTransportId());

        QuoteOutput output = service.calculate(britishResident);

        assertNull(output.getConverted());
        verify(converter, never()).convert(any(), any(), any());
    }

    // --- helpers -----------------------------------------------------------

    private static Money money(String amount) {
        return new Money(new BigDecimal(amount));
    }

    private static Course course() {
        return Course.builder()
                .id(COURSE_ID)
                .type(CourseType.FIXED_LENGTH)
                .name("General English")
                .unitPrice(money("900.00"))
                .school(School.builder()
                        .id(SCHOOL_ID)
                        .name("London School")
                        .country(Country.of("GB"))
                        .address("1 Oxford Street, London")
                        .build())
                .build();
    }

    private static Accommodation accommodation() {
        return Accommodation.builder()
                .id(ACCOMMODATION_ID)
                .name("Host family")
                .address("5 Baker Street, London")
                .unitPrice(money("20.00"))
                .schoolId(SCHOOL_ID)
                .build();
    }

    private static Insurance insurance() {
        return Insurance.builder()
                .id(INSURANCE_ID)
                .name("Health and accident")
                .unitPrice(money("2.50"))
                .schoolId(SCHOOL_ID)
                .build();
    }

    private static Transport transport(TransportId id, TransportType type, String unitPrice) {
        return Transport.builder()
                .id(id)
                .type(type)
                .name("Airport transfer")
                .unitPrice(money(unitPrice))
                .schoolId(SCHOOL_ID)
                .build();
    }

    private static CalculateQuoteCommand courseOnlyCommand() {
        return new CalculateQuoteCommand(EMAIL, COUNTRY,
                new CourseChoice(COURSE_ID, START, END), null, null, null, null);
    }

    private static CalculateQuoteCommand fullCommand() {
        return new CalculateQuoteCommand(EMAIL, COUNTRY,
                new CourseChoice(COURSE_ID, START, END),
                new AccommodationChoice(ACCOMMODATION_ID, START, END),
                new InsuranceChoice(INSURANCE_ID, START, END),
                ARRIVAL_ID,
                DEPARTURE_ID);
    }

    private void givenAllProductsExist() {
        when(courses.findById(COURSE_ID)).thenReturn(Optional.of(course()));
        when(accommodations.findById(ACCOMMODATION_ID)).thenReturn(Optional.of(accommodation()));
        when(insurances.findById(INSURANCE_ID)).thenReturn(Optional.of(insurance()));
        when(transports.findById(ARRIVAL_ID))
                .thenReturn(Optional.of(transport(ARRIVAL_ID, TransportType.ARRIVAL, "40.00")));
        when(transports.findById(DEPARTURE_ID))
                .thenReturn(Optional.of(transport(DEPARTURE_ID, TransportType.DEPARTURE, "45.00")));
    }

    // --- tests -------------------------------------------------------------

    @Test
    void calculate_throwsInvalidQuoteInputException_whenCommandIsNull() {
        assertThrows(InvalidQuoteInputException.class, () -> service.calculate(null));
    }

    @Test
    void calculate_quotesOnlyTheCourse_whenNoOtherProductIsRequested() {
        when(courses.findById(COURSE_ID)).thenReturn(Optional.of(course()));

        QuoteOutput output = service.calculate(courseOnlyCommand());

        assertEquals(money("900"), output.getCourseSubtotal());
        assertEquals(money("900"), output.getTotal());
        assertNull(output.getAccommodationSubtotal());
        assertNull(output.getInsuranceSubtotal());
        assertNull(output.getArrivalTransportSubtotal());
        assertNull(output.getDepartureTransportSubtotal());
        verifyNoInteractions(accommodations, insurances, transports);
    }

    @Test
    void calculate_usesCatalogPricesAndRequestedDates_forAllProducts() {
        givenAllProductsExist();

        QuoteOutput output = service.calculate(fullCommand());

        assertEquals(money("900"), output.getCourseSubtotal());
        assertEquals(money("560"), output.getAccommodationSubtotal());   // 28 days x 20
        assertEquals(money("72.50"), output.getInsuranceSubtotal());     // 29 days x 2.50
        assertEquals(money("40"), output.getArrivalTransportSubtotal());
        assertEquals(money("45"), output.getDepartureTransportSubtotal());
        assertEquals(money("1617.50"), output.getTotal());
    }

    @Test
    void calculate_buildsTheQuoteInputAndDelegatesToTheCalculator() {
        givenAllProductsExist();
        QuoteCalculator calculator = mock(QuoteCalculator.class);
        QuoteOutput expected = new QuoteOutput();
        expected.setCurrency(Currency.of("GBP"));
        doThrow(new CurrencyConversionException("down")).when(converter).convert(any(), any(), any());
        when(calculator.calculate(any())).thenReturn(expected);
        QuoteService serviceWithMock =
                new QuoteService(courses, accommodations, insurances, transports, calculator, converter, CLOCK);

        QuoteOutput output = serviceWithMock.calculate(fullCommand());

        assertSame(expected, output);
        ArgumentCaptor<QuoteInput> captor = ArgumentCaptor.forClass(QuoteInput.class);
        verify(calculator).calculate(captor.capture());
        QuoteInput input = captor.getValue();
        assertEquals(EMAIL, input.getEmail());
        assertEquals(COUNTRY, input.getCountryOfResidence());
        assertEquals(OffsetDateTime.now(CLOCK), input.getQuoteDate());
        assertEquals(COURSE_ID, input.getCourse().course().getId());
        assertEquals(START, input.getCourse().startDate());
        assertEquals(END, input.getCourse().endDate());
        assertEquals(ACCOMMODATION_ID, input.getAccommodation().accommodation().getId());
        assertEquals(INSURANCE_ID, input.getInsurance().insurance().getId());
        assertEquals(ARRIVAL_ID, input.getArrivalTransport().getId());
        assertEquals(DEPARTURE_ID, input.getDepartureTransport().getId());
    }

    @Test
    void calculate_throwsCourseNotFoundException_whenCourseDoesNotExist() {
        when(courses.findById(COURSE_ID)).thenReturn(Optional.empty());

        CourseNotFoundException e =
                assertThrows(CourseNotFoundException.class, () -> service.calculate(courseOnlyCommand()));
        assertEquals("Course not found: course-1", e.getMessage());
    }

    @Test
    void calculate_throwsAccommodationNotFoundException_whenAccommodationDoesNotExist() {
        givenAllProductsExist();
        when(accommodations.findById(ACCOMMODATION_ID)).thenReturn(Optional.empty());

        assertThrows(AccommodationNotFoundException.class, () -> service.calculate(fullCommand()));
    }

    @Test
    void calculate_throwsInsuranceNotFoundException_whenInsuranceDoesNotExist() {
        givenAllProductsExist();
        when(insurances.findById(INSURANCE_ID)).thenReturn(Optional.empty());

        assertThrows(InsuranceNotFoundException.class, () -> service.calculate(fullCommand()));
    }

    @Test
    void calculate_throwsTransportNotFoundException_whenArrivalTransportDoesNotExist() {
        givenAllProductsExist();
        when(transports.findById(ARRIVAL_ID)).thenReturn(Optional.empty());

        assertThrows(TransportNotFoundException.class, () -> service.calculate(fullCommand()));
    }

    @Test
    void calculate_throwsTransportNotFoundException_whenDepartureTransportDoesNotExist() {
        givenAllProductsExist();
        when(transports.findById(DEPARTURE_ID)).thenReturn(Optional.empty());

        assertThrows(TransportNotFoundException.class, () -> service.calculate(fullCommand()));
    }

    @Test
    void calculate_throwsInvalidQuoteInputException_whenAProductBelongsToAnotherSchool() {
        givenAllProductsExist();
        Accommodation fromAnotherSchool = Accommodation.builder()
                .id(ACCOMMODATION_ID)
                .name("Host family")
                .address("5 Baker Street, London")
                .unitPrice(money("20.00"))
                .schoolId(new SchoolId("school-2"))
                .build();
        when(accommodations.findById(ACCOMMODATION_ID)).thenReturn(Optional.of(fromAnotherSchool));

        assertThrows(InvalidQuoteInputException.class, () -> service.calculate(fullCommand()));
    }
}
