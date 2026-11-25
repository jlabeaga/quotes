package com.example.quotes.domain.entity;

import com.example.quotes.domain.exception.InvalidTransportException;
import com.example.quotes.domain.validation.Checks;
import com.example.quotes.domain.valueobject.Money;
import com.example.quotes.domain.valueobject.SchoolId;
import com.example.quotes.domain.valueobject.TransportId;
import com.example.quotes.domain.valueobject.TransportType;
import lombok.Builder;
import lombok.Getter;

/**
 * A transport service offered with a course. The id and all fields are required
 * and the unit price must not be negative.
 */
@Getter
public class Transport extends BaseEntity<TransportId> {
    private static final Checks<InvalidTransportException> CHECK = Checks.throwing(InvalidTransportException::new);

    private final TransportType type;
    private final String name;
    private final Money unitPrice;
    private final SchoolId schoolId;

    /**
     * @throws InvalidTransportException if the id or any field is null (or the id/name/schoolId is blank)
     *                                   or if the unit price is negative
     */
    @Builder
    private Transport(TransportId id,
                      TransportType type,
                      String name,
                      Money unitPrice,
                      SchoolId schoolId) {
        super(CHECK.requiredId(id, "Transport id"));
        this.type = CHECK.required(type, "Transport type");
        this.name = CHECK.requiredText(name, "Transport name");
        this.unitPrice = CHECK.requiredNonNegative(unitPrice, "Transport unit price");
        this.schoolId = CHECK.requiredId(schoolId, "Transport school id");
    }
}
