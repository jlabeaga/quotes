package com.example.quotes.domain.entity;

import com.example.quotes.domain.exception.InvalidTransportException;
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
    final private TransportType type;
    final private String name;
    final private Money unitPrice;
    final private SchoolId schoolId;

    /**
     * @throws InvalidTransportException if the id or any field is null (or the id/name/schoolId is blank)
     */
    @Builder
    private Transport(TransportId id,
                      TransportType type,
                      String name,
                      Money unitPrice,
                      SchoolId schoolId) {
        super(requiredId(id));
        this.type = required(type, "Transport type");
        this.name = requiredText(name, "Transport name");
        this.unitPrice = required(unitPrice, "Transport unit price");
        if (unitPrice.getAmount().signum() < 0) {
            throw new InvalidTransportException("Transport unit price must not be negative");
        }
        this.schoolId = requiredSchoolId(schoolId);
    }

    private static TransportId requiredId(TransportId id) {
        if (id == null || id.getValue() == null || id.getValue().isBlank()) {
            throw new InvalidTransportException("Transport id must not be empty");
        }
        return id;
    }

    private static SchoolId requiredSchoolId(SchoolId id) {
        if (id == null || id.getValue() == null || id.getValue().isBlank()) {
            throw new InvalidTransportException("Transport school id must not be empty");
        }
        return id;
    }

    private static <T> T required(T value, String fieldName) {
        if (value == null) {
            throw new InvalidTransportException(fieldName + " must not be empty");
        }
        return value;
    }

    private static String requiredText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new InvalidTransportException(fieldName + " must not be empty");
        }
        return value;
    }
}
