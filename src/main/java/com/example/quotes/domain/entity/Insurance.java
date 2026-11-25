package com.example.quotes.domain.entity;

import com.example.quotes.domain.exception.InvalidInsuranceException;
import com.example.quotes.domain.validation.Checks;
import com.example.quotes.domain.valueobject.InsuranceId;
import com.example.quotes.domain.valueobject.Money;
import com.example.quotes.domain.valueobject.SchoolId;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

/**
 * An insurance offered with a course. The id and all fields are required, except the description.
 * The end date must not be before the start date and the unit price must not be negative.
 */
@Getter
public class Insurance extends BaseEntity<InsuranceId> {
    private static final Checks<InvalidInsuranceException> CHECK = Checks.throwing(InvalidInsuranceException::new);

    private final String name;
    private final String description;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final Money unitPrice;
    private final SchoolId schoolId;

    /**
     * @throws InvalidInsuranceException if the id or any field except the description is null (or the
     *                                   id/name/schoolId is blank), if the end date is before the start date,
     *                                   or if the unit price is negative
     */
    @Builder
    private Insurance(InsuranceId id,
                      String name,
                      String description,
                      LocalDate startDate,
                      LocalDate endDate,
                      Money unitPrice,
                      SchoolId schoolId) {
        super(CHECK.requiredId(id, "Insurance id"));
        this.name = CHECK.requiredText(name, "Insurance name");
        this.description = description;
        CHECK.requiredDateRange(startDate, endDate, "Insurance");
        this.startDate = startDate;
        this.endDate = endDate;
        this.unitPrice = CHECK.requiredNonNegative(unitPrice, "Insurance unit price");
        this.schoolId = CHECK.requiredId(schoolId, "Insurance school id");
    }
}
