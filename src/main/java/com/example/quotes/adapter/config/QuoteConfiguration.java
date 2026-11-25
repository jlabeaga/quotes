package com.example.quotes.adapter.config;

import com.example.quotes.application.port.in.CalculateQuoteUseCase;
import com.example.quotes.application.port.out.AccommodationRepository;
import com.example.quotes.application.port.out.CourseRepository;
import com.example.quotes.application.port.out.InsuranceRepository;
import com.example.quotes.application.port.out.TransportRepository;
import com.example.quotes.application.service.QuoteService;
import com.example.quotes.domain.service.QuoteCalculator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Wires the domain and application classes, which are plain Java and know nothing about Spring.
 */
@Configuration
public class QuoteConfiguration {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public QuoteCalculator quoteCalculator() {
        return new QuoteCalculator();
    }

    @Bean
    public CalculateQuoteUseCase calculateQuoteUseCase(CourseRepository courses,
                                                       AccommodationRepository accommodations,
                                                       InsuranceRepository insurances,
                                                       TransportRepository transports,
                                                       QuoteCalculator calculator,
                                                       Clock clock) {
        return new QuoteService(courses, accommodations, insurances, transports, calculator, clock);
    }
}
