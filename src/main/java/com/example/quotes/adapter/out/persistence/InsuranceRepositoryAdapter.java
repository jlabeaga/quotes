package com.example.quotes.adapter.out.persistence;

import com.example.quotes.adapter.out.persistence.mapper.CatalogJpaMapper;
import com.example.quotes.adapter.out.persistence.repository.SpringDataInsuranceRepository;
import com.example.quotes.application.port.out.InsuranceRepository;
import com.example.quotes.domain.entity.Insurance;
import com.example.quotes.domain.valueobject.InsuranceId;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class InsuranceRepositoryAdapter implements InsuranceRepository {

    private final SpringDataInsuranceRepository repository;

    public InsuranceRepositoryAdapter(SpringDataInsuranceRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Insurance> findById(InsuranceId id) {
        return repository.findById(id.getValue()).map(CatalogJpaMapper::toDomain);
    }
}
