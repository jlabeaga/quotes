package com.example.quotes.adapter.out.persistence;

import com.example.quotes.adapter.out.persistence.mapper.CatalogJpaMapper;
import com.example.quotes.adapter.out.persistence.repository.SpringDataCourseRepository;
import com.example.quotes.application.port.out.CourseRepository;
import com.example.quotes.domain.entity.Course;
import com.example.quotes.domain.valueobject.CourseId;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class CourseRepositoryAdapter implements CourseRepository {

    private final SpringDataCourseRepository repository;

    public CourseRepositoryAdapter(SpringDataCourseRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Course> findById(CourseId id) {
        return repository.findById(id.getValue()).map(CatalogJpaMapper::toDomain);
    }
}
