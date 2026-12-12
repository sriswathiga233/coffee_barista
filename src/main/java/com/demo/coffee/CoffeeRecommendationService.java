package com.demo.coffee;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class CoffeeRecommendationService {

    private final CoffeeRecommendationRepository repository;

    public CoffeeRecommendationService(CoffeeRecommendationRepository repository) {
        this.repository = repository;
    }

    public CoffeeRecommendation save(String mood, String temperature, String recommendation) {
        return repository.save(new CoffeeRecommendation(mood, temperature, recommendation));
    }

    public List<CoffeeRecommendation> findAll() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<CoffeeRecommendation> findById(Long id) {
        return repository.findById(id);
    }

    public List<CoffeeRecommendation> findByMood(String mood) {
        return repository.findByMoodIgnoreCaseOrderByCreatedAtDesc(mood);
    }
}
