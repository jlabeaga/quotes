package com.example.quotes.domain.valueobject;

import com.example.quotes.domain.entity.Course;
import com.example.quotes.domain.exception.InvalidQuoteInputException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static com.example.quotes.domain.valueobject.SelectionFixtures.course;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CourseSelectionTest {

    private static final LocalDate START = LocalDate.of(2027, 1, 11);
    private static final LocalDate END = LocalDate.of(2027, 2, 5);

    @Test
    void create_keepsValues() {
        Course course = course("school-1");

        CourseSelection selection = new CourseSelection(course, START, END);

        assertEquals(course, selection.course());
        assertEquals(START, selection.startDate());
        assertEquals(END, selection.endDate());
    }

    @Test
    void create_throwsInvalidQuoteInputException_whenCourseIsMissing() {
        assertThrows(InvalidQuoteInputException.class, () -> new CourseSelection(null, START, END));
    }

    @Test
    void create_throwsInvalidQuoteInputException_whenADateIsMissing() {
        Course course = course("school-1");
        assertThrows(InvalidQuoteInputException.class, () -> new CourseSelection(course, null, END));
        assertThrows(InvalidQuoteInputException.class, () -> new CourseSelection(course, START, null));
    }

    @Test
    void create_allowsEndDateEqualToStartDate() {
        Course course = course("school-1");
        assertDoesNotThrow(() -> new CourseSelection(course, START, START));
    }

    @Test
    void create_throwsInvalidQuoteInputException_whenEndDateIsBeforeStartDate() {
        Course course = course("school-1");
        assertThrows(InvalidQuoteInputException.class,
                () -> new CourseSelection(course, START, START.minusDays(1)));
    }
}
