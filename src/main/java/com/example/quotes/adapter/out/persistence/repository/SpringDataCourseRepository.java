package com.example.quotes.adapter.out.persistence.repository;

import com.example.quotes.adapter.out.persistence.entity.CourseJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCourseRepository extends JpaRepository<CourseJpaEntity, String> {
}
