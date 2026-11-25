package com.example.quotes.adapter.out.persistence;

import com.example.quotes.adapter.out.persistence.mapper.CatalogJpaMapper;
import com.example.quotes.adapter.out.persistence.repository.SpringDataAccommodationRepository;
import com.example.quotes.application.port.out.AccommodationRepository;
import com.example.quotes.domain.entity.Accommodation;
import com.example.quotes.domain.valueobject.AccommodationId;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class AccommodationRepositoryAdapter implements AccommodationRepository {

    private final SpringDataAccommodationRepository repository;

    public AccommodationRepositoryAdapter(SpringDataAccommodationRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Accommodation> findById(AccommodationId id) {
        return repository.findById(id.getValue()).map(CatalogJpaMapper::toDomain);
    }
}
