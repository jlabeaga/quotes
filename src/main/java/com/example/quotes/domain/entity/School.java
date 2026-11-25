package com.example.quotes.domain.entity;

import com.example.quotes.domain.exception.InvalidSchoolException;
import com.example.quotes.domain.valueobject.Country;
import com.example.quotes.domain.valueobject.SchoolId;
import lombok.Builder;
import lombok.Getter;

/**
 * A language school. The id and all fields are required.
 */
@Getter
public class School extends BaseEntity<SchoolId> {
    private final String name;
    private final Country country;
    private final String address;

    /**
     * @throws InvalidSchoolException if the id or any field is null (or the id/name/address is blank)
     */
    @Builder
    private School(SchoolId id, String name, Country country, String address) {
        super(requiredId(id));
        this.name = requiredText(name, "School name");
        this.country = required(country, "School country");
        this.address = requiredText(address, "School address");
    }

    private static SchoolId requiredId(SchoolId id) {
        if (id == null || id.getValue() == null || id.getValue().isBlank()) {
            throw new InvalidSchoolException("School id must not be empty");
        }
        return id;
    }

    private static <T> T required(T value, String fieldName) {
        if (value == null) {
            throw new InvalidSchoolException(fieldName + " must not be empty");
        }
        return value;
    }

    private static String requiredText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new InvalidSchoolException(fieldName + " must not be empty");
        }
        return value;
    }
}
