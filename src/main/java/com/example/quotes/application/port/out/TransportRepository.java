package com.example.quotes.application.port.out;

import com.example.quotes.domain.entity.Transport;
import com.example.quotes.domain.valueobject.TransportId;

import java.util.Optional;

/**
 * Output port: access to the transport catalog.
 */
public interface TransportRepository {

    Optional<Transport> findById(TransportId id);
}
