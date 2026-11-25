package com.example.quotes.application.port.out;

import com.example.quotes.domain.entity.Course;
import com.example.quotes.domain.valueobject.CourseId;

import java.util.Optional;

/**
 * Output port: access to the course catalog.
 */
public interface CourseRepository {

    Optional<Course> findById(CourseId id);
}
