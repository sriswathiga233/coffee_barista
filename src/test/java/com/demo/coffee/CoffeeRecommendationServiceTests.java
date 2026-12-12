package com.demo.coffee;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class CoffeeRecommendationServiceTests {

    @Test
    void savesRecommendationWithItsRequestDetails() {
        CoffeeRecommendationRepository repository = mock(CoffeeRecommendationRepository.class);
        when(repository.save(any(CoffeeRecommendation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        CoffeeRecommendationService service = new CoffeeRecommendationService(repository);

        CoffeeRecommendation saved = service.save("sleepy", "hot", "A test coffee recommendation");

        ArgumentCaptor<CoffeeRecommendation> captor = ArgumentCaptor.forClass(CoffeeRecommendation.class);
        verify(repository).save(captor.capture());
        assertEquals("sleepy", captor.getValue().getMood());
        assertEquals("hot", captor.getValue().getTemperature());
        assertEquals("A test coffee recommendation", saved.getRecommendation());
    }

    @Test
    void retrievesHistoryThroughRepositoryQueries() {
        CoffeeRecommendationRepository repository = mock(CoffeeRecommendationRepository.class);
        when(repository.findById(7L)).thenReturn(Optional.empty());
        when(repository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of());
        when(repository.findByMoodIgnoreCaseOrderByCreatedAtDesc("sleepy")).thenReturn(List.of());
        CoffeeRecommendationService service = new CoffeeRecommendationService(repository);

        assertTrue(service.findAll().isEmpty());
        assertTrue(service.findById(7L).isEmpty());
        assertTrue(service.findByMood("sleepy").isEmpty());

        verify(repository).findAllByOrderByCreatedAtDesc();
        verify(repository).findById(7L);
        verify(repository).findByMoodIgnoreCaseOrderByCreatedAtDesc("sleepy");
    }
}
