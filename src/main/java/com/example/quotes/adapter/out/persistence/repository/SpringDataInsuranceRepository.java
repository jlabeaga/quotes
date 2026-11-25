package com.example.quotes.adapter.out.persistence.repository;

import com.example.quotes.adapter.out.persistence.entity.InsuranceJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataInsuranceRepository extends JpaRepository<InsuranceJpaEntity, String> {
}
