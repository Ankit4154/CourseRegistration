package com.assessment.registration.repository;

import com.assessment.registration.model.CourseOffering;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class OfferingRepository {
    private final Map<String, CourseOffering> offerings = new LinkedHashMap<>();

    public void save(CourseOffering offering) {
        Objects.requireNonNull(offering, "offering");
        offerings.put(offering.offeringId(), offering);
    }

    public Optional<CourseOffering> findById(String offeringId) {
        return Optional.ofNullable(offerings.get(offeringId));
    }

    public List<CourseOffering> findAll() {
        return List.copyOf(offerings.values());
    }
}
