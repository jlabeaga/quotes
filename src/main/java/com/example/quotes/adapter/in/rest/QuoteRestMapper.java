package com.example.quotes.adapter.in.rest;

import com.example.quotes.application.port.in.CalculateQuoteCommand;
import com.example.quotes.application.port.in.CalculateQuoteCommand.AccommodationChoice;
import com.example.quotes.application.port.in.CalculateQuoteCommand.CourseChoice;
import com.example.quotes.application.port.in.CalculateQuoteCommand.InsuranceChoice;
import com.example.quotes.domain.exception.InvalidCountryException;
import com.example.quotes.domain.exception.InvalidEmailException;
import com.example.quotes.domain.valueobject.AccommodationId;
import com.example.quotes.domain.valueobject.ConvertedQuote;
import com.example.quotes.domain.valueobject.Country;
import com.example.quotes.domain.valueobject.CourseId;
import com.example.quotes.domain.valueobject.Email;
import com.example.quotes.domain.valueobject.InsuranceId;
import com.example.quotes.domain.valueobject.Money;
import com.example.quotes.domain.valueobject.QuoteOutput;
import com.example.quotes.domain.valueobject.TransportId;

import java.math.BigDecimal;

/**
 * Maps the REST DTOs to the application command and the domain output to the REST response.
 */
public final class QuoteRestMapper {

    private QuoteRestMapper() {
    }

    /**
     * @throws InvalidEmailException   if the email is not a valid address
     * @throws InvalidCountryException if the country is not a valid ISO 3166-1 alpha-2 code
     */
    public static CalculateQuoteCommand toCommand(QuoteRequest request) {
        return new CalculateQuoteCommand(
                Email.of(request.email()),
                Country.of(request.countryOfResidence()),
                courseChoice(request.course()),
                accommodationChoice(request.accommodation()),
                insuranceChoice(request.insurance()),
                transportId(request.arrivalTransportId()),
                transportId(request.departureTransportId()));
    }

    public static QuoteResponse toResponse(QuoteOutput output) {
        return new QuoteResponse(
                output.getCurrency() == null ? null : output.getCurrency().code(),
                amount(output.getCourseSubtotal()),
                amount(output.getAccommodationSubtotal()),
                amount(output.getInsuranceSubtotal()),
                amount(output.getArrivalTransportSubtotal()),
                amount(output.getDepartureTransportSubtotal()),
                amount(output.getTotal()),
                converted(output.getConverted()));
    }

    private static QuoteResponse.Converted converted(ConvertedQuote converted) {
        if (converted == null) {
            return null;
        }
        return new QuoteResponse.Converted(
                converted.currency().code(),
                converted.rate(),
                converted.rateEffectiveDate(),
                amount(converted.courseSubtotal()),
                amount(converted.accommodationSubtotal()),
                amount(converted.insuranceSubtotal()),
                amount(converted.arrivalTransportSubtotal()),
                amount(converted.departureTransportSubtotal()),
                amount(converted.total()));
    }

    private static CourseChoice courseChoice(QuoteRequest.ProductPeriod period) {
        return new CourseChoice(new CourseId(period.id()), period.startDate(), period.endDate());
    }

    private static AccommodationChoice accommodationChoice(QuoteRequest.ProductPeriod period) {
        if (period == null) {
            return null;
        }
        return new AccommodationChoice(new AccommodationId(period.id()), period.startDate(), period.endDate());
    }

    private static InsuranceChoice insuranceChoice(QuoteRequest.ProductPeriod period) {
        if (period == null) {
            return null;
        }
        return new InsuranceChoice(new InsuranceId(period.id()), period.startDate(), period.endDate());
    }

    private static TransportId transportId(String id) {
        return id == null ? null : new TransportId(id);
    }

    private static BigDecimal amount(Money money) {
        return money == null ? null : money.getAmount();
    }
}
