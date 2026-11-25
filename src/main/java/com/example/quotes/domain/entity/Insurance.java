package com.example.quotes.domain.entity;

import com.example.quotes.domain.exception.InvalidInsuranceException;
import com.example.quotes.domain.validation.Checks;
import com.example.quotes.domain.valueobject.InsuranceId;
import com.example.quotes.domain.valueobject.Money;
import com.example.quotes.domain.valueobject.SchoolId;
import lombok.Builder;
import lombok.Getter;

/**
 * An insurance of the catalog. The id and all fields are required, except the description,
 * and the unit price (per day) must not be negative. The dates are not part of the insurance:
 * the student chooses them (see {@code InsuranceSelection}).
 */
@Getter
public class Insurance extends BaseEntity<InsuranceId> {
    private static final Checks<InvalidInsuranceException> CHECK = Checks.throwing(InvalidInsuranceException::new);

    private final String name;
    private final String description;
    private final Money unitPrice;
    private final SchoolId schoolId;

    /**
     * @throws InvalidInsuranceException if the id or any field except the description is null (or the
     *                                   id/name/schoolId is blank) or if the unit price is negative
     */
    @Builder
    private Insurance(InsuranceId id,
                      String name,
                      String description,
                      Money unitPrice,
                      SchoolId schoolId) {
        super(CHECK.requiredId(id, "Insurance id"));
        this.name = CHECK.requiredText(name, "Insurance name");
        this.description = description;
        this.unitPrice = CHECK.requiredNonNegative(unitPrice, "Insurance unit price");
        this.schoolId = CHECK.requiredId(schoolId, "Insurance school id");
    }
}
