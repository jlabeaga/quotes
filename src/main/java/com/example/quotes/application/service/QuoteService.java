package com.example.quotes.application.service;

import com.example.quotes.application.exception.AccommodationNotFoundException;
import com.example.quotes.application.exception.CourseNotFoundException;
import com.example.quotes.application.exception.InsuranceNotFoundException;
import com.example.quotes.application.exception.TransportNotFoundException;
import com.example.quotes.application.port.in.CalculateQuoteCommand;
import com.example.quotes.application.port.in.CalculateQuoteUseCase;
import com.example.quotes.application.port.out.AccommodationRepository;
import com.example.quotes.application.exception.CurrencyConversionException;
import com.example.quotes.application.port.out.CourseRepository;
import com.example.quotes.application.port.out.CurrencyConverter;
import com.example.quotes.application.port.out.InsuranceRepository;
import com.example.quotes.application.port.out.TransportRepository;
import com.example.quotes.domain.entity.Transport;
import com.example.quotes.domain.exception.InvalidQuoteInputException;
import com.example.quotes.domain.service.QuoteCalculator;
import com.example.quotes.domain.valueobject.AccommodationSelection;
import com.example.quotes.domain.valueobject.ConvertedQuote;
import com.example.quotes.domain.valueobject.CourseSelection;
import com.example.quotes.domain.valueobject.Currency;
import com.example.quotes.domain.valueobject.InsuranceSelection;
import com.example.quotes.domain.valueobject.Money;
import com.example.quotes.domain.valueobject.QuoteInput;
import com.example.quotes.domain.valueobject.QuoteOutput;
import com.example.quotes.domain.valueobject.TransportId;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Application service: retrieves the requested products (and their prices) from the catalog,
 * combines them with the dates chosen by the student and delegates the calculation to the domain.
 * Then it enriches the result with the amounts converted to the currency of the country of residence.
 * The conversion is best effort: if the converter is not available the quote is returned without it.
 */
public class QuoteService implements CalculateQuoteUseCase {

    private static final Logger LOG = LoggerFactory.getLogger(QuoteService.class);

    private final CourseRepository courses;
    private final AccommodationRepository accommodations;
    private final InsuranceRepository insurances;
    private final TransportRepository transports;
    private final QuoteCalculator calculator;
    private final CurrencyConverter currencyConverter;
    private final Clock clock;

    public QuoteService(CourseRepository courses,
                        AccommodationRepository accommodations,
                        InsuranceRepository insurances,
                        TransportRepository transports,
                        QuoteCalculator calculator,
                        CurrencyConverter currencyConverter,
                        Clock clock) {
        this.courses = courses;
        this.accommodations = accommodations;
        this.insurances = insurances;
        this.transports = transports;
        this.calculator = calculator;
        this.currencyConverter = currencyConverter;
        this.clock = clock;
    }

    @Override
    public QuoteOutput calculate(CalculateQuoteCommand command) {
        if (command == null) {
            throw new InvalidQuoteInputException("Quote command must not be empty");
        }

        QuoteInput input = QuoteInput.builder()
                .email(command.email())
                .quoteDate(OffsetDateTime.now(clock))
                .countryOfResidence(command.countryOfResidence())
                .course(courseSelection(command.course()))
                .accommodation(accommodationSelection(command.accommodation()))
                .insurance(insuranceSelection(command.insurance()))
                .arrivalTransport(transport(command.arrivalTransportId()))
                .departureTransport(transport(command.departureTransportId()))
                .build();

        QuoteOutput output = calculator.calculate(input);
        output.setConverted(convert(output, input.getCountryOfResidence().currency()));
        return output;
    }

    /**
     * Converts the amounts (expressed in the destination country currency) to the given currency.
     *
     * @return the converted amounts, or null if no conversion is needed (same currency) or it is not available
     */
    private ConvertedQuote convert(QuoteOutput output, Currency target) {
        Currency source = output.getCurrency();
        if (source.equals(target)) {
            return null;
        }
        Set<Money> amounts = new LinkedHashSet<>();
        for (Money money : new Money[]{output.getCourseSubtotal(), output.getAccommodationSubtotal(),
                output.getInsuranceSubtotal(), output.getArrivalTransportSubtotal(),
                output.getDepartureTransportSubtotal(), output.getTotal()}) {
            if (money != null) {
                amounts.add(money);
            }
        }
        try {
            CurrencyConverter.Conversion conversion = currencyConverter.convert(source, target, amounts);
            return new ConvertedQuote(target, conversion.rate(), conversion.rateEffectiveDate(),
                    converted(conversion, output.getCourseSubtotal()),
                    converted(conversion, output.getAccommodationSubtotal()),
                    converted(conversion, output.getInsuranceSubtotal()),
                    converted(conversion, output.getArrivalTransportSubtotal()),
                    converted(conversion, output.getDepartureTransportSubtotal()),
                    converted(conversion, output.getTotal()));
        } catch (CurrencyConversionException e) {
            LOG.warn("Quote returned without converted amounts ({} to {}): {}", source.code(), target.code(),
                    e.getMessage());
            return null;
        }
    }

    private static Money converted(CurrencyConverter.Conversion conversion, Money original) {
        return original == null ? null : conversion.amounts().get(original);
    }

    private CourseSelection courseSelection(CalculateQuoteCommand.CourseChoice choice) {
        return new CourseSelection(
                courses.findById(choice.courseId())
                        .orElseThrow(() -> new CourseNotFoundException(choice.courseId())),
                choice.startDate(),
                choice.endDate());
    }

    private AccommodationSelection accommodationSelection(CalculateQuoteCommand.AccommodationChoice choice) {
        if (choice == null) {
            return null;
        }
        return new AccommodationSelection(
                accommodations.findById(choice.accommodationId())
                        .orElseThrow(() -> new AccommodationNotFoundException(choice.accommodationId())),
                choice.startDate(),
                choice.endDate());
    }

    private InsuranceSelection insuranceSelection(CalculateQuoteCommand.InsuranceChoice choice) {
        if (choice == null) {
            return null;
        }
        return new InsuranceSelection(
                insurances.findById(choice.insuranceId())
                        .orElseThrow(() -> new InsuranceNotFoundException(choice.insuranceId())),
                choice.startDate(),
                choice.endDate());
    }

    private Transport transport(TransportId id) {
        if (id == null) {
            return null;
        }
        return transports.findById(id)
                .orElseThrow(() -> new TransportNotFoundException(id));
    }
}
