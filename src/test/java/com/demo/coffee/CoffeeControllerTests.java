package com.demo.coffee;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class CoffeeControllerTests {

    @Test
    void returnsAndPersistsTheSuccessfulGeminiResponse() {
        ChatClient.Builder builder = mock(ChatClient.Builder.class);
        ChatClient chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        CoffeeRecommendationService service = mock(CoffeeRecommendationService.class);
        String recommendation = "A fresh recommendation from Gemini";
        when(builder.build()).thenReturn(chatClient);
        when(chatClient.prompt().system(anyString()).user(anyString()).call().content())
                .thenReturn(recommendation);
        CoffeeController controller = new CoffeeController(builder, service);

        String response = controller.recommend("happy", "cold");

        assertEquals(recommendation, response);
        verify(service).save("happy", "cold", recommendation);
    }

    @Test
    void rejectsAnEmptyGeminiResponseWithoutSavingIt() {
        ChatClient.Builder builder = mock(ChatClient.Builder.class);
        ChatClient chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        CoffeeRecommendationService service = mock(CoffeeRecommendationService.class);
        when(builder.build()).thenReturn(chatClient);
        CoffeeController controller = new CoffeeController(builder, service);

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> controller.recommend("sleepy", "hot"));

        assertEquals(HttpStatus.BAD_GATEWAY, error.getStatusCode());
        verify(service, never()).save(anyString(), anyString(), anyString());
    }

    @Test
    void returnsNotFoundForAnUnknownHistoryId() {
        ChatClient.Builder builder = mock(ChatClient.Builder.class);
        CoffeeRecommendationService service = mock(CoffeeRecommendationService.class);
        when(builder.build()).thenReturn(mock(ChatClient.class));
        when(service.findById(99L)).thenReturn(java.util.Optional.empty());
        CoffeeController controller = new CoffeeController(builder, service);

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> controller.historyById(99L));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }
}
