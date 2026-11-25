package com.example.quotes.adapter.out.persistence.mapper;

import com.example.quotes.adapter.out.persistence.entity.AccommodationJpaEntity;
import com.example.quotes.adapter.out.persistence.entity.CourseJpaEntity;
import com.example.quotes.adapter.out.persistence.entity.InsuranceJpaEntity;
import com.example.quotes.adapter.out.persistence.entity.SchoolJpaEntity;
import com.example.quotes.adapter.out.persistence.entity.TransportJpaEntity;
import com.example.quotes.domain.entity.Accommodation;
import com.example.quotes.domain.entity.Course;
import com.example.quotes.domain.entity.Insurance;
import com.example.quotes.domain.entity.School;
import com.example.quotes.domain.entity.Transport;
import com.example.quotes.domain.valueobject.AccommodationId;
import com.example.quotes.domain.valueobject.Country;
import com.example.quotes.domain.valueobject.CourseId;
import com.example.quotes.domain.valueobject.InsuranceId;
import com.example.quotes.domain.valueobject.Money;
import com.example.quotes.domain.valueobject.SchoolId;
import com.example.quotes.domain.valueobject.TransportId;

/**
 * Maps the persistence entities of the catalog to the domain entities.
 * The domain builders validate the data, so a corrupted row fails here with the domain exception.
 */
public final class CatalogJpaMapper {

    private CatalogJpaMapper() {
    }

    public static School toDomain(SchoolJpaEntity entity) {
        return School.builder()
                .id(new SchoolId(entity.getId()))
                .name(entity.getName())
                .country(Country.of(entity.getCountry()))
                .address(entity.getAddress())
                .build();
    }

    public static Course toDomain(CourseJpaEntity entity) {
        return Course.builder()
                .id(new CourseId(entity.getId()))
                .type(entity.getType())
                .name(entity.getName())
                .unitPrice(new Money(entity.getUnitPrice()))
                .school(toDomain(entity.getSchool()))
                .build();
    }

    public static Accommodation toDomain(AccommodationJpaEntity entity) {
        return Accommodation.builder()
                .id(new AccommodationId(entity.getId()))
                .name(entity.getName())
                .address(entity.getAddress())
                .unitPrice(new Money(entity.getUnitPrice()))
                .schoolId(new SchoolId(entity.getSchoolId()))
                .build();
    }

    public static Insurance toDomain(InsuranceJpaEntity entity) {
        return Insurance.builder()
                .id(new InsuranceId(entity.getId()))
                .name(entity.getName())
                .description(entity.getDescription())
                .unitPrice(new Money(entity.getUnitPrice()))
                .schoolId(new SchoolId(entity.getSchoolId()))
                .build();
    }

    public static Transport toDomain(TransportJpaEntity entity) {
        return Transport.builder()
                .id(new TransportId(entity.getId()))
                .type(entity.getType())
                .name(entity.getName())
                .unitPrice(new Money(entity.getUnitPrice()))
                .schoolId(new SchoolId(entity.getSchoolId()))
                .build();
    }
}
