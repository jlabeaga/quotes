package com.example.quotes.adapter.config;

import com.example.quotes.adapter.out.currency.CurrencyConverterRestAdapter;
import com.example.quotes.application.port.in.CalculateQuoteUseCase;
import com.example.quotes.application.port.out.AccommodationRepository;
import com.example.quotes.application.port.out.CourseRepository;
import com.example.quotes.application.port.out.CurrencyConverter;
import com.example.quotes.application.port.out.InsuranceRepository;
import com.example.quotes.application.port.out.TransportRepository;
import com.example.quotes.application.service.QuoteService;
import com.example.quotes.domain.service.QuoteCalculator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;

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
                                                       CurrencyConverter currencyConverter,
                                                       Clock clock) {
        return new QuoteService(courses, accommodations, insurances, transports, calculator,
                currencyConverter, clock);
    }

    @Bean
    public CurrencyConverter currencyConverter(
            @Value("${currency-converter.base-url}") String baseUrl,
            @Value("${currency-converter.connect-timeout}") Duration connectTimeout,
            @Value("${currency-converter.read-timeout}") Duration readTimeout) {
        JdkClientHttpRequestFactory requestFactory =
                new JdkClientHttpRequestFactory(HttpClient.newBuilder().connectTimeout(connectTimeout).build());
        requestFactory.setReadTimeout(readTimeout);
        return new CurrencyConverterRestAdapter(
                RestClient.builder().baseUrl(baseUrl).requestFactory(requestFactory).build());
    }
}
