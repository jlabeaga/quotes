package com.example.quotes.application.service;

import com.example.quotes.application.exception.AccommodationNotFoundException;
import com.example.quotes.application.exception.CourseNotFoundException;
import com.example.quotes.application.exception.InsuranceNotFoundException;
import com.example.quotes.application.exception.TransportNotFoundException;
import com.example.quotes.application.port.in.CalculateQuoteCommand;
import com.example.quotes.application.port.in.CalculateQuoteUseCase;
import com.example.quotes.application.port.out.AccommodationRepository;
import com.example.quotes.application.port.out.CourseRepository;
import com.example.quotes.application.port.out.InsuranceRepository;
import com.example.quotes.application.port.out.TransportRepository;
import com.example.quotes.domain.entity.Transport;
import com.example.quotes.domain.exception.InvalidQuoteInputException;
import com.example.quotes.domain.service.QuoteCalculator;
import com.example.quotes.domain.valueobject.AccommodationSelection;
import com.example.quotes.domain.valueobject.CourseSelection;
import com.example.quotes.domain.valueobject.InsuranceSelection;
import com.example.quotes.domain.valueobject.QuoteInput;
import com.example.quotes.domain.valueobject.QuoteOutput;
import com.example.quotes.domain.valueobject.TransportId;

import java.time.Clock;
import java.time.OffsetDateTime;

/**
 * Application service: retrieves the requested products (and their prices) from the catalog,
 * combines them with the dates chosen by the student and delegates the calculation to the domain.
 */
public class QuoteService implements CalculateQuoteUseCase {

    private final CourseRepository courses;
    private final AccommodationRepository accommodations;
    private final InsuranceRepository insurances;
    private final TransportRepository transports;
    private final QuoteCalculator calculator;
    private final Clock clock;

    public QuoteService(CourseRepository courses,
                        AccommodationRepository accommodations,
                        InsuranceRepository insurances,
                        TransportRepository transports,
                        QuoteCalculator calculator,
                        Clock clock) {
        this.courses = courses;
        this.accommodations = accommodations;
        this.insurances = insurances;
        this.transports = transports;
        this.calculator = calculator;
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

        return calculator.calculate(input);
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
