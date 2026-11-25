package com.example.quotes.domain.entity;

import com.example.quotes.domain.exception.InvalidAccommodationException;
import com.example.quotes.domain.validation.Checks;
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
    private static final Checks<InvalidAccommodationException> CHECK =
            Checks.throwing(InvalidAccommodationException::new);

    private final String name;
    private final String address;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final Money unitPrice;
    private final SchoolId schoolId;

    /**
     * @throws InvalidAccommodationException if the id or any field is null (or the id/name/address/schoolId is blank),
     *                                       if the end date is before the start date, or if the unit price is negative
     */
    @Builder
    private Accommodation(AccommodationId id,
                          String name,
                          String address,
                          LocalDate startDate,
                          LocalDate endDate,
                          Money unitPrice,
                          SchoolId schoolId) {
        super(CHECK.requiredId(id, "Accommodation id"));
        this.name = CHECK.requiredText(name, "Accommodation name");
        this.address = CHECK.requiredText(address, "Accommodation address");
        CHECK.requiredDateRange(startDate, endDate, "Accommodation");
        this.startDate = startDate;
        this.endDate = endDate;
        this.unitPrice = CHECK.requiredNonNegative(unitPrice, "Accommodation unit price");
        this.schoolId = CHECK.requiredId(schoolId, "Accommodation school id");
    }
}
