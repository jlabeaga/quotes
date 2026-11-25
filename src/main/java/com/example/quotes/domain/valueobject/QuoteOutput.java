package com.example.quotes.domain.valueobject;

import com.example.quotes.domain.entity.Accommodation;
import com.example.quotes.domain.entity.Course;
import com.example.quotes.domain.entity.Insurance;
import com.example.quotes.domain.entity.Transport;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class QuoteOutput {

    private Money courseSubtotal;
    private Money accommodationSubtotal;
    private Money insuranceSubtotal;
    private Money arrivalTransportSubtotal;
    private Money departureTransportSubtotal;
    private Money total;

}
