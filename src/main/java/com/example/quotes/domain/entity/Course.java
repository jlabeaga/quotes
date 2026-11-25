package com.example.quotes.domain.entity;

import com.example.quotes.domain.exception.InvalidCourseException;
import com.example.quotes.domain.validation.Checks;
import com.example.quotes.domain.valueobject.CourseId;
import com.example.quotes.domain.valueobject.CourseType;
import com.example.quotes.domain.valueobject.Money;
import lombok.Builder;
import lombok.Getter;

/**
 * A language course of the catalog, offered by a school. The id and all fields are required
 * and the unit price must not be negative. The dates are not part of the course: the student
 * chooses them (see {@code CourseSelection}).
 */
@Getter
public class Course extends BaseEntity<CourseId> {
    private static final Checks<InvalidCourseException> CHECK = Checks.throwing(InvalidCourseException::new);

    private final CourseType type;
    private final String name;
    private final Money unitPrice;
    private final School school;

    /**
     * @throws InvalidCourseException if the id or any field is null (or the id/name is blank)
     *                                or if the unit price is negative
     */
    @Builder
    private Course(CourseId id,
                   CourseType type,
                   String name,
                   Money unitPrice,
                   School school) {
        super(CHECK.requiredId(id, "Course id"));
        this.type = CHECK.required(type, "Course type");
        this.name = CHECK.requiredText(name, "Course name");
        this.unitPrice = CHECK.requiredNonNegative(unitPrice, "Course unit price");
        this.school = CHECK.required(school, "Course school");
    }
}
