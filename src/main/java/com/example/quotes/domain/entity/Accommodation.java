package com.example.quotes.domain.entity;

import com.example.quotes.domain.exception.InvalidAccommodationException;
import com.example.quotes.domain.validation.Checks;
import com.example.quotes.domain.valueobject.AccommodationId;
import com.example.quotes.domain.valueobject.Money;
import com.example.quotes.domain.valueobject.SchoolId;
import lombok.Builder;
import lombok.Getter;

/**
 * An accommodation of the catalog. The id and all fields are required and the unit price
 * (per day) must not be negative. The dates are not part of the accommodation: the student
 * chooses them (see {@code AccommodationSelection}).
 */
@Getter
public class Accommodation extends BaseEntity<AccommodationId> {
    private static final Checks<InvalidAccommodationException> CHECK =
            Checks.throwing(InvalidAccommodationException::new);

    private final String name;
    private final String address;
    private final Money unitPrice;
    private final SchoolId schoolId;

    /**
     * @throws InvalidAccommodationException if the id or any field is null (or the id/name/address/schoolId
     *                                       is blank) or if the unit price is negative
     */
    @Builder
    private Accommodation(AccommodationId id,
                          String name,
                          String address,
                          Money unitPrice,
                          SchoolId schoolId) {
        super(CHECK.requiredId(id, "Accommodation id"));
        this.name = CHECK.requiredText(name, "Accommodation name");
        this.address = CHECK.requiredText(address, "Accommodation address");
        this.unitPrice = CHECK.requiredNonNegative(unitPrice, "Accommodation unit price");
        this.schoolId = CHECK.requiredId(schoolId, "Accommodation school id");
    }
}
