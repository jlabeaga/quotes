package com.example.quotes.domain.valueobject;

import com.example.quotes.domain.entity.Course;
import com.example.quotes.domain.exception.InvalidQuoteInputException;
import com.example.quotes.domain.validation.Checks;

import java.time.LocalDate;

/**
 * A catalog course chosen by the student for a period of time.
 * The course and both dates are required and the end date must not be before the start date.
 *
 * @throws InvalidQuoteInputException if the course or any date is null, or the end date is before the start date
 */
public record CourseSelection(Course course, LocalDate startDate, LocalDate endDate) {

    private static final Checks<InvalidQuoteInputException> CHECK = Checks.throwing(InvalidQuoteInputException::new);

    public CourseSelection {
        CHECK.required(course, "Course");
        CHECK.requiredDateRange(startDate, endDate, "Course");
    }
}
