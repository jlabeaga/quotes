package com.example.quotes.domain.service;

import com.example.quotes.domain.entity.Accommodation;
import com.example.quotes.domain.entity.Course;
import com.example.quotes.domain.entity.Insurance;
import com.example.quotes.domain.entity.School;
import com.example.quotes.domain.entity.Transport;
import com.example.quotes.domain.exception.InvalidQuoteInputException;
import com.example.quotes.domain.valueobject.AccommodationId;
import com.example.quotes.domain.valueobject.AccommodationSelection;
import com.example.quotes.domain.valueobject.CourseSelection;
import com.example.quotes.domain.valueobject.InsuranceSelection;
import com.example.quotes.domain.valueobject.Country;
import com.example.quotes.domain.valueobject.CourseId;
import com.example.quotes.domain.valueobject.CourseType;
import com.example.quotes.domain.valueobject.Email;
import com.example.quotes.domain.valueobject.InsuranceId;
import com.example.quotes.domain.valueobject.Money;
import com.example.quotes.domain.valueobject.QuoteInput;
import com.example.quotes.domain.valueobject.QuoteOutput;
import com.example.quotes.domain.valueobject.SchoolId;
import com.example.quotes.domain.valueobject.TransportId;
import com.example.quotes.domain.valueobject.TransportType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QuoteCalculatorTest {

    private static final SchoolId SCHOOL_ID = new SchoolId("school-1");
    private static final LocalDate START = LocalDate.of(2027, 1, 11);
    private static final LocalDate END_4_WEEKS = START.plusWeeks(4);

    private final QuoteCalculator calculator = new QuoteCalculator();

    // --- helpers -----------------------------------------------------------

    private static Money money(String amount) {
        return new Money(new BigDecimal(amount));
    }

    private static CourseSelection course(CourseType type, LocalDate start, LocalDate end, String unitPrice) {
        Course course = Course.builder()
                .id(new CourseId("course-1"))
                .type(type)
                .name("General English")
                .unitPrice(money(unitPrice))
                .school(School.builder()
                        .id(SCHOOL_ID)
                        .name("London School")
                        .country(Country.of("GB"))
                        .address("1 Oxford Street, London")
                        .build())
                .build();
        return new CourseSelection(course, start, end);
    }

    private static AccommodationSelection accommodation(LocalDate start, LocalDate end, String unitPrice) {
        Accommodation accommodation = Accommodation.builder()
                .id(new AccommodationId("acc-1"))
                .name("Host family")
                .address("5 Baker Street, London")
                .unitPrice(money(unitPrice))
                .schoolId(SCHOOL_ID)
                .build();
        return new AccommodationSelection(accommodation, start, end);
    }

    private static InsuranceSelection insurance(LocalDate start, LocalDate end, String unitPrice) {
        Insurance insurance = Insurance.builder()
                .id(new InsuranceId("ins-1"))
                .name("Health and accident")
                .unitPrice(money(unitPrice))
                .schoolId(SCHOOL_ID)
                .build();
        return new InsuranceSelection(insurance, start, end);
    }

    private static Transport transport(TransportType type, String unitPrice) {
        return Transport.builder()
                .id(new TransportId("tr-" + type))
                .type(type)
                .name("Airport transfer")
                .unitPrice(money(unitPrice))
                .schoolId(SCHOOL_ID)
                .build();
    }

    private static QuoteInput.QuoteInputBuilder inputWith(CourseSelection course) {
        return QuoteInput.builder()
                .email(Email.of("john@example.com"))
                .quoteDate(OffsetDateTime.now())
                .countryOfResidence(Country.of("ES"))
                .course(course);
    }

    // --- input validation --------------------------------------------------

    @Test
    void calculate_throwsInvalidQuoteInputException_whenInputIsNull() {
        assertThrows(InvalidQuoteInputException.class, () -> calculator.calculate(null));
    }

    // --- course ------------------------------------------------------------

    @Test
    void calculate_fixedLengthCourse_chargesUnitPriceRegardlessOfDates() {
        QuoteInput input = inputWith(course(CourseType.FIXED_LENGTH, START, END_4_WEEKS, "900.00")).build();

        QuoteOutput output = calculator.calculate(input);

        assertEquals(money("900"), output.getCourseSubtotal());
        assertEquals(money("900"), output.getTotal());
    }

    @Test
    void calculate_flexibleCourse_chargesUnitPricePerWeek() {
        QuoteInput input = inputWith(course(CourseType.FLEXIBLE_DURATION, START, END_4_WEEKS, "100.00")).build();

        QuoteOutput output = calculator.calculate(input);

        assertEquals(money("400"), output.getCourseSubtotal());
        assertEquals(money("400"), output.getTotal());
    }

    @Test
    void calculate_flexibleCourse_countsIncompleteWeekAsCompleteWeek() {
        // 9 days = 1 complete week + 2 days -> 2 weeks
        QuoteInput input = inputWith(
                course(CourseType.FLEXIBLE_DURATION, START, START.plusDays(9), "100.00")).build();

        assertEquals(money("200"), calculator.calculate(input).getCourseSubtotal());
    }

    @Test
    void calculate_flexibleCourse_countsOneDayAsOneWeek() {
        QuoteInput input = inputWith(
                course(CourseType.FLEXIBLE_DURATION, START, START.plusDays(1), "100.00")).build();

        assertEquals(money("100"), calculator.calculate(input).getCourseSubtotal());
    }

    @Test
    void calculate_flexibleCourse_doesNotRoundUpCompleteWeeks() {
        QuoteInput input = inputWith(
                course(CourseType.FLEXIBLE_DURATION, START, START.plusDays(14), "100.00")).build();

        assertEquals(money("200"), calculator.calculate(input).getCourseSubtotal());
    }

    @Test
    void calculate_flexibleCourse_countsAsOneWeek_whenStartAndEndAreTheSameDay() {
        QuoteInput input = inputWith(course(CourseType.FLEXIBLE_DURATION, START, START, "100.00")).build();

        assertEquals(money("100"), calculator.calculate(input).getCourseSubtotal());
    }

    @Test
    void calculate_perDayCourse_chargesUnitPricePerDayIncludingTheEndDay() {
        QuoteInput input = inputWith(course(CourseType.PER_DAY, START, END_4_WEEKS, "30.00")).build();

        QuoteOutput output = calculator.calculate(input);

        assertEquals(money("870"), output.getCourseSubtotal()); // 29 days x 30
        assertEquals(money("870"), output.getTotal());
    }

    @Test
    void calculate_perDayCourse_chargesOneDay_whenStartAndEndAreTheSameDay() {
        QuoteInput input = inputWith(course(CourseType.PER_DAY, START, START, "30.00")).build();

        assertEquals(money("30"), calculator.calculate(input).getCourseSubtotal());
    }

    // --- accommodation and insurance --------------------------------------

    @Test
    void calculate_accommodation_chargesUnitPricePerDay() {
        QuoteInput input = inputWith(course(CourseType.FIXED_LENGTH, START, END_4_WEEKS, "900.00"))
                .accommodation(accommodation(START, END_4_WEEKS, "20.00"))
                .build();

        QuoteOutput output = calculator.calculate(input);

        assertEquals(money("560"), output.getAccommodationSubtotal()); // 28 days x 20
        assertEquals(money("1460"), output.getTotal());
    }

    @Test
    void calculate_accommodation_doesNotChargeTheEndDay() {
        QuoteInput input = inputWith(course(CourseType.FIXED_LENGTH, START, END_4_WEEKS, "900.00"))
                .accommodation(accommodation(START, START, "20.00"))
                .build();

        assertEquals(money("0"), calculator.calculate(input).getAccommodationSubtotal());
    }

    @Test
    void calculate_insurance_chargesUnitPricePerDay() {
        QuoteInput input = inputWith(course(CourseType.FIXED_LENGTH, START, END_4_WEEKS, "900.00"))
                .insurance(insurance(START, END_4_WEEKS, "2.50"))
                .build();

        QuoteOutput output = calculator.calculate(input);

        assertEquals(money("72.50"), output.getInsuranceSubtotal()); // 29 days (end day included) x 2.50
        assertEquals(money("972.50"), output.getTotal());
    }

    @Test
    void calculate_insurance_chargesTheEndDay() {
        QuoteInput input = inputWith(course(CourseType.FIXED_LENGTH, START, END_4_WEEKS, "900.00"))
                .insurance(insurance(START, START, "2.50"))
                .build();

        assertEquals(money("2.50"), calculator.calculate(input).getInsuranceSubtotal());
    }

    // --- transports --------------------------------------------------------

    @Test
    void calculate_arrivalTransport_chargesUnitPrice() {
        QuoteInput input = inputWith(course(CourseType.FIXED_LENGTH, START, END_4_WEEKS, "900.00"))
                .arrivalTransport(transport(TransportType.ARRIVAL, "40.00"))
                .build();

        QuoteOutput output = calculator.calculate(input);

        assertEquals(money("40"), output.getArrivalTransportSubtotal());
        assertEquals(money("940"), output.getTotal());
    }

    @Test
    void calculate_departureTransport_chargesUnitPrice() {
        QuoteInput input = inputWith(course(CourseType.FIXED_LENGTH, START, END_4_WEEKS, "900.00"))
                .departureTransport(transport(TransportType.DEPARTURE, "45.00"))
                .build();

        QuoteOutput output = calculator.calculate(input);

        assertEquals(money("45"), output.getDepartureTransportSubtotal());
        assertEquals(money("945"), output.getTotal());
    }

    // --- optional services and total ---------------------------------------

    @Test
    void calculate_leavesOptionalSubtotalsNull_whenServicesAreNotRequested() {
        QuoteInput input = inputWith(course(CourseType.FIXED_LENGTH, START, END_4_WEEKS, "900.00")).build();

        QuoteOutput output = calculator.calculate(input);

        assertNull(output.getAccommodationSubtotal());
        assertNull(output.getInsuranceSubtotal());
        assertNull(output.getArrivalTransportSubtotal());
        assertNull(output.getDepartureTransportSubtotal());
    }

    @Test
    void calculate_totalIsTheSumOfAllSubtotals() {
        QuoteInput input = inputWith(course(CourseType.FLEXIBLE_DURATION, START, END_4_WEEKS, "100.00"))
                .accommodation(accommodation(START, END_4_WEEKS, "20.00"))
                .insurance(insurance(START, END_4_WEEKS, "2.50"))
                .arrivalTransport(transport(TransportType.ARRIVAL, "40.00"))
                .departureTransport(transport(TransportType.DEPARTURE, "45.00"))
                .build();

        QuoteOutput output = calculator.calculate(input);

        assertEquals(money("400"), output.getCourseSubtotal());
        assertEquals(money("560"), output.getAccommodationSubtotal());
        assertEquals(money("72.50"), output.getInsuranceSubtotal());
        assertEquals(money("40"), output.getArrivalTransportSubtotal());
        assertEquals(money("45"), output.getDepartureTransportSubtotal());
        assertEquals(money("1117.50"), output.getTotal());
    }
}
