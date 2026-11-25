package com.example.quotes.adapter.in.rest;

import com.example.quotes.application.port.in.CalculateQuoteUseCase;
import com.example.quotes.domain.valueobject.QuoteOutput;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/quotes")
public class QuoteController {

    private final CalculateQuoteUseCase calculateQuote;

    public QuoteController(CalculateQuoteUseCase calculateQuote) {
        this.calculateQuote = calculateQuote;
    }

    /**
     * Calculates a quote. It does not create anything, so it answers 200 and not 201.
     */
    @PostMapping
    public QuoteResponse calculate(@Valid @RequestBody QuoteRequest request) {
        QuoteOutput output = calculateQuote.calculate(QuoteRestMapper.toCommand(request));
        return QuoteRestMapper.toResponse(output);
    }
}
