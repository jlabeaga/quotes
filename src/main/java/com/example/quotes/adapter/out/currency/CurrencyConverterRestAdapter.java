package com.example.quotes.adapter.out.currency;

import com.example.quotes.application.exception.CurrencyConversionException;
import com.example.quotes.application.port.out.CurrencyConverter;
import com.example.quotes.domain.valueobject.Currency;
import com.example.quotes.domain.valueobject.Money;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/**
 * Calls GET /api/cc of the currency converter service (see its OpenAPI spec at /v3/api-docs).
 * The service answers a map "original amount" to "converted amount".
 */
public class CurrencyConverterRestAdapter implements CurrencyConverter {

    private final RestClient restClient;

    public CurrencyConverterRestAdapter(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public Conversion convert(Currency from, Currency to, Collection<Money> amounts) {
        // the service keys its answer by amount, so repeated amounts are sent only once
        List<String> amountParams = new LinkedHashSet<>(amounts).stream()
                .map(money -> money.getAmount().toPlainString())
                .toList();
        try {
            Response response = restClient.get()
                    .uri(uri -> uri.path("/api/cc")
                            .queryParam("from", from.code())
                            .queryParam("to", to.code())
                            .queryParam("amounts", amountParams)
                            .build())
                    .retrieve()
                    .body(Response.class);
            return toConversion(response, amounts);
        } catch (RestClientException e) {
            throw new CurrencyConversionException("Currency converter call failed: " + e.getMessage(), e);
        }
    }

    private static Conversion toConversion(Response response, Collection<Money> requested) {
        if (response == null || response.amounts() == null) {
            throw new CurrencyConversionException("Currency converter returned an empty response");
        }
        Map<Money, Money> converted = new LinkedHashMap<>();
        response.amounts().forEach((original, value) ->
                converted.put(new Money(new BigDecimal(original)), new Money(value)));
        for (Money money : requested) {
            if (!converted.containsKey(money)) {
                throw new CurrencyConversionException(
                        "Currency converter did not convert the amount " + money.getAmount());
            }
        }
        return new Conversion(response.rate(), response.conversionRateEffectiveDate(), converted);
    }

    /** JSON answer of the converter. */
    record Response(String from, String to, Map<String, BigDecimal> amounts,
                    BigDecimal rate, LocalDate conversionRateEffectiveDate) {
    }
}
