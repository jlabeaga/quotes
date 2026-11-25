package com.example.quotes.domain.entity;

import com.example.quotes.domain.exception.InvalidCourseException;
import com.example.quotes.domain.valueobject.CourseId;
import com.example.quotes.domain.valueobject.CourseType;
import com.example.quotes.domain.valueobject.Money;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

/**
 * A language course offered by a school. The id and all fields are required, the end date must not be
 * before the start date and the unit price must not be negative.
 */
@Getter
public class Course extends BaseEntity<CourseId> {
    private final CourseType type;
    private final String name;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final Money unitPrice;
    private final School school;

    /**
     * @throws InvalidCourseException if the id or any field is null (or the id/name is blank), if the end date
     *                                is before the start date, or if the unit price is negative
     */
    @Builder
    private Course(CourseId id,
                   CourseType type,
                   String name,
                   LocalDate startDate,
                   LocalDate endDate,
                   Money unitPrice,
                   School school) {
        super(requiredId(id));
        this.type = required(type, "Course type");
        this.name = required(name, "Course name");
        if (name.isBlank()) {
            throw new InvalidCourseException("Course name must not be empty");
        }
        this.startDate = required(startDate, "Course start date");
        this.endDate = required(endDate, "Course end date");
        if (endDate.isBefore(startDate)) {
            throw new InvalidCourseException(
                    "Course end date (" + endDate + ") must not be before start date (" + startDate + ")");
        }
        this.unitPrice = required(unitPrice, "Course unit price");
        if (unitPrice.getAmount().signum() < 0) {
            throw new InvalidCourseException("Course unit price must not be negative");
        }
        this.school = required(school, "Course school");
    }

    private static CourseId requiredId(CourseId id) {
        if (id == null || id.getValue() == null || id.getValue().isBlank()) {
            throw new InvalidCourseException("Course id must not be empty");
        }
        return id;
    }

    private static <T> T required(T value, String fieldName) {
        if (value == null) {
            throw new InvalidCourseException(fieldName + " must not be empty");
        }
        return value;
    }
}
