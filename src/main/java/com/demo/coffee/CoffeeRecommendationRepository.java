package com.demo.coffee;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CoffeeRecommendationRepository extends JpaRepository<CoffeeRecommendation, Long> {

    List<CoffeeRecommendation> findAllByOrderByCreatedAtDesc();

    List<CoffeeRecommendation> findByMoodIgnoreCaseOrderByCreatedAtDesc(String mood);
}
