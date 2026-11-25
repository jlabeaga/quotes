package com.example.quotes.application.port.out;

import com.example.quotes.domain.entity.Accommodation;
import com.example.quotes.domain.valueobject.AccommodationId;

import java.util.Optional;

/**
 * Output port: access to the accommodation catalog.
 */
public interface AccommodationRepository {

    Optional<Accommodation> findById(AccommodationId id);
}
