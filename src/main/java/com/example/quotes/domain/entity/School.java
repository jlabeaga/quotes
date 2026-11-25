package com.example.quotes.domain.entity;

import com.example.quotes.domain.exception.InvalidSchoolException;
import com.example.quotes.domain.validation.Checks;
import com.example.quotes.domain.valueobject.Country;
import com.example.quotes.domain.valueobject.SchoolId;
import lombok.Builder;
import lombok.Getter;

/**
 * A language school. The id and all fields are required.
 */
@Getter
public class School extends BaseEntity<SchoolId> {
    private static final Checks<InvalidSchoolException> CHECK = Checks.throwing(InvalidSchoolException::new);

    private final String name;
    private final Country country;
    private final String address;

    /**
     * @throws InvalidSchoolException if the id or any field is null (or the id/name/address is blank)
     */
    @Builder
    private School(SchoolId id, String name, Country country, String address) {
        super(CHECK.requiredId(id, "School id"));
        this.name = CHECK.requiredText(name, "School name");
        this.country = CHECK.required(country, "School country");
        this.address = CHECK.requiredText(address, "School address");
    }
}
