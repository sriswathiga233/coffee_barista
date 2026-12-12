package com.demo.coffee;

import java.util.List;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/coffee")
public class CoffeeController {

    private final ChatClient chatClient;
    private final CoffeeRecommendationService recommendationService;

    public CoffeeController(ChatClient.Builder builder, CoffeeRecommendationService recommendationService) {
        this.chatClient = builder.build();
        this.recommendationService = recommendationService;
    }

    @GetMapping
    public String recommend(
            @RequestParam(defaultValue = "sleepy") String mood,
            @RequestParam(defaultValue = "any") String temperature) {

        String recommendation = chatClient.prompt()
                .system("""
                    You are Coffee Barista, a funny and creative Bengaluru coffee expert.

                    Recommend one unique coffee based on the customer's mood
                    and temperature preference.

                    Include:
                    1. Creative coffee name
                    2. Ingredients
                    3. Why it matches the mood
                    4. Short preparation instructions

                    Add Bengaluru humour and coffee emojis.
                    Keep the response engaging and concise.
                    """)
                .user("""
                    Customer mood: %s
                    Coffee preference: %s
                    """.formatted(mood, temperature))
                .call()
                .content();

        if (recommendation == null || recommendation.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Gemini returned an empty recommendation");
        }

        recommendationService.save(mood, temperature, recommendation);
        return recommendation;
    }

    @GetMapping("/history")
    public List<CoffeeRecommendation> history() {
        return recommendationService.findAll();
    }

    @GetMapping("/history/{id}")
    public CoffeeRecommendation historyById(@PathVariable Long id) {
        return recommendationService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recommendation not found"));
    }

    @GetMapping("/history/mood/{mood}")
    public List<CoffeeRecommendation> historyByMood(@PathVariable String mood) {
        return recommendationService.findByMood(mood);
    }
}
