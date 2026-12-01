package com.example.quotes.adapter.out.currency;

import com.example.quotes.application.exception.CurrencyConversionException;
import com.example.quotes.application.port.out.CurrencyConverter.Conversion;
import com.example.quotes.domain.valueobject.Currency;
import com.example.quotes.domain.valueobject.Money;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class CurrencyConverterRestAdapterTest {

    private static final Currency GBP = Currency.of("GBP");
    private static final Currency EUR = Currency.of("EUR");

    private final RestClient.Builder builder = RestClient.builder().baseUrl("http://converter");
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final CurrencyConverterRestAdapter adapter = new CurrencyConverterRestAdapter(builder.build());

    private static Money money(String amount) {
        return new Money(new BigDecimal(amount));
    }

    @Test
    void convert_callsTheServiceOnceWithAllTheDistinctAmounts_andMapsTheAnswer() {
        server.expect(requestTo(org.hamcrest.Matchers.startsWith("http://converter/api/cc?")))
                .andExpect(method(HttpMethod.GET))
                .andExpect(queryParam("from", "GBP"))
                .andExpect(queryParam("to", "EUR"))
                .andExpect(queryParam("amounts", "1100.00", "38.00"))
                .andRespond(withSuccess("""
                        {"from":"GBP","to":"EUR","amounts":{"1100.00":1317.38,"38.0":45.51},"rate":1.1976,
                         "conversionRateEffectiveDate":"2027-01-11"}
                        """, MediaType.APPLICATION_JSON));

        Conversion conversion = adapter.convert(GBP, EUR, List.of(money("1100"), money("38"), money("1100.00")));

        assertEquals(new BigDecimal("1.1976"), conversion.rate());
        assertEquals(LocalDate.of(2027, 1, 11), conversion.rateEffectiveDate());
        assertEquals(money("1317.38"), conversion.amounts().get(money("1100")));
        assertEquals(money("45.51"), conversion.amounts().get(money("38")));
        server.verify();
    }

    @Test
    void convert_throwsCurrencyConversionException_whenTheServiceFails() {
        server.expect(requestTo(org.hamcrest.Matchers.startsWith("http://converter/api/cc")))
                .andRespond(withServerError());

        assertThrows(CurrencyConversionException.class, () -> adapter.convert(GBP, EUR, List.of(money("10"))));
    }

    @Test
    void convert_throwsCurrencyConversionException_whenAnAmountIsMissingInTheAnswer() {
        server.expect(requestTo(org.hamcrest.Matchers.startsWith("http://converter/api/cc")))
                .andRespond(withSuccess("""
                        {"from":"GBP","to":"EUR","amounts":{"10.00":11.90},"conversionRateEffectiveDate":"2027-01-11"}
                        """, MediaType.APPLICATION_JSON));

        assertThrows(CurrencyConversionException.class,
                () -> adapter.convert(GBP, EUR, List.of(money("10"), money("20"))));
    }
}
