package com.example.quotes.adapter.out.persistence.repository;

import com.example.quotes.adapter.out.persistence.entity.AccommodationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataAccommodationRepository extends JpaRepository<AccommodationJpaEntity, String> {
}
