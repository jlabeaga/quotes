package com.example.quotes.adapter.out.persistence.repository;

import com.example.quotes.adapter.out.persistence.entity.TransportJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataTransportRepository extends JpaRepository<TransportJpaEntity, String> {
}
