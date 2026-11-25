package com.example.quotes.adapter.out.persistence;

import com.example.quotes.adapter.out.persistence.mapper.CatalogJpaMapper;
import com.example.quotes.adapter.out.persistence.repository.SpringDataTransportRepository;
import com.example.quotes.application.port.out.TransportRepository;
import com.example.quotes.domain.entity.Transport;
import com.example.quotes.domain.valueobject.TransportId;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class TransportRepositoryAdapter implements TransportRepository {

    private final SpringDataTransportRepository repository;

    public TransportRepositoryAdapter(SpringDataTransportRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Transport> findById(TransportId id) {
        return repository.findById(id.getValue()).map(CatalogJpaMapper::toDomain);
    }
}
