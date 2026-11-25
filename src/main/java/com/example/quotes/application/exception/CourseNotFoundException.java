package com.example.quotes.application.exception;

import com.example.quotes.domain.valueobject.CourseId;

public class CourseNotFoundException extends ResourceNotFoundException {

    public CourseNotFoundException(CourseId id) {
        super("Course not found: " + id.getValue());
    }
}
