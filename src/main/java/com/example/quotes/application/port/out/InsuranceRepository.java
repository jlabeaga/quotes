package com.example.quotes.application.port.out;

import com.example.quotes.domain.entity.Insurance;
import com.example.quotes.domain.valueobject.InsuranceId;

import java.util.Optional;

/**
 * Output port: access to the insurance catalog.
 */
public interface InsuranceRepository {

    Optional<Insurance> findById(InsuranceId id);
}
