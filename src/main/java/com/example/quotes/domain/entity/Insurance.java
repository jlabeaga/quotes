package com.example.quotes.domain.entity;

import com.example.quotes.domain.exception.InvalidInsuranceException;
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
    final private String name;
    final private String description;
    final private LocalDate startDate;
    final private LocalDate endDate;
    final private Money unitPrice;
    final private SchoolId schoolId;

    /**
     * @throws InvalidInsuranceException if the id or any field except the description is null
     *                                   (or the id/name/schoolId is blank)
     */
    @Builder
    private Insurance(InsuranceId id,
                      String name,
                      String description,
                      LocalDate startDate,
                      LocalDate endDate,
                      Money unitPrice,
                      SchoolId schoolId) {
        super(requiredId(id));
        this.name = requiredText(name, "Insurance name");
        this.description = description;
        this.startDate = required(startDate, "Insurance start date");
        this.endDate = required(endDate, "Insurance end date");
        if (endDate.isBefore(startDate)) {
            throw new InvalidInsuranceException(
                    "Insurance end date (" + endDate + ") must not be before start date (" + startDate + ")");
        }
        this.unitPrice = required(unitPrice, "Insurance unit price");
        if (unitPrice.getAmount().signum() < 0) {
            throw new InvalidInsuranceException("Insurance unit price must not be negative");
        }
        this.schoolId = requiredSchoolId(schoolId);
    }

    private static InsuranceId requiredId(InsuranceId id) {
        if (id == null || id.getValue() == null || id.getValue().isBlank()) {
            throw new InvalidInsuranceException("Insurance id must not be empty");
        }
        return id;
    }

    private static SchoolId requiredSchoolId(SchoolId id) {
        if (id == null || id.getValue() == null || id.getValue().isBlank()) {
            throw new InvalidInsuranceException("Insurance school id must not be empty");
        }
        return id;
    }

    private static <T> T required(T value, String fieldName) {
        if (value == null) {
            throw new InvalidInsuranceException(fieldName + " must not be empty");
        }
        return value;
    }

    private static String requiredText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new InvalidInsuranceException(fieldName + " must not be empty");
        }
        return value;
    }
}
