package com.example.quotes.domain.entity;

import com.example.quotes.domain.exception.InvalidAccommodationException;
import com.example.quotes.domain.valueobject.AccommodationId;
import com.example.quotes.domain.valueobject.Money;
import com.example.quotes.domain.valueobject.SchoolId;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

/**
 * An accommodation offered with a course. The id and all fields are required, the end date
 * must not be before the start date and the unit price must not be negative.
 */
@Getter
public class Accommodation extends BaseEntity<AccommodationId> {
    final private String name;
    final private String address;
    final private LocalDate startDate;
    final private LocalDate endDate;
    final private Money unitPrice;
    final private SchoolId schoolId;

    /**
     * @throws InvalidAccommodationException if the id or any field is null (or the id/name/address/schoolId is blank)
     */
    @Builder
    private Accommodation(AccommodationId id,
                          String name,
                          String address,
                          LocalDate startDate,
                          LocalDate endDate,
                          Money unitPrice,
                          SchoolId schoolId) {
        super(requiredId(id));
        this.name = requiredText(name, "Accommodation name");
        this.address = requiredText(address, "Accommodation address");
        this.startDate = required(startDate, "Accommodation start date");
        this.endDate = required(endDate, "Accommodation end date");
        if (endDate.isBefore(startDate)) {
            throw new InvalidAccommodationException(
                    "Accommodation end date (" + endDate + ") must not be before start date (" + startDate + ")");
        }
        this.unitPrice = required(unitPrice, "Accommodation unit price");
        if (unitPrice.getAmount().signum() < 0) {
            throw new InvalidAccommodationException("Accommodation unit price must not be negative");
        }
        this.schoolId = requiredSchoolId(schoolId);
    }

    private static AccommodationId requiredId(AccommodationId id) {
        if (id == null || id.getValue() == null || id.getValue().isBlank()) {
            throw new InvalidAccommodationException("Accommodation id must not be empty");
        }
        return id;
    }

    private static SchoolId requiredSchoolId(SchoolId id) {
        if (id == null || id.getValue() == null || id.getValue().isBlank()) {
            throw new InvalidAccommodationException("Accommodation school id must not be empty");
        }
        return id;
    }

    private static <T> T required(T value, String fieldName) {
        if (value == null) {
            throw new InvalidAccommodationException(fieldName + " must not be empty");
        }
        return value;
    }

    private static String requiredText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new InvalidAccommodationException(fieldName + " must not be empty");
        }
        return value;
    }
}
