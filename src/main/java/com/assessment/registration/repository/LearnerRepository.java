package com.assessment.registration.repository;

import com.assessment.registration.model.Learner;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class LearnerRepository {
    private final Map<String, Learner> learners = new LinkedHashMap<>();

    public void save(Learner learner) {
        Objects.requireNonNull(learner, "learner");
        learners.put(learner.learnerId(), learner);
    }

    public void create(Learner learner) {
        Objects.requireNonNull(learner, "learner");
        if (learners.containsKey(learner.learnerId())) {
            throw new IllegalArgumentException("Learner already exists: " + learner.learnerId());
        }
        learners.put(learner.learnerId(), learner);
    }

    public void update(Learner learner) {
        Objects.requireNonNull(learner, "learner");
        if (!learners.containsKey(learner.learnerId())) {
            throw new IllegalArgumentException("Learner not found: " + learner.learnerId());
        }
        learners.put(learner.learnerId(), learner);
    }

    public Optional<Learner> findById(String learnerId) {
        return Optional.ofNullable(learners.get(learnerId));
    }

    public List<Learner> findAll() {
        return List.copyOf(learners.values());
    }
}
