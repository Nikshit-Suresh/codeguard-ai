package com.example.aicodereview.service;

import com.example.aicodereview.dto.AiPerformanceMetrics;
import com.example.aicodereview.exception.AiReviewException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class OllamaReviewServiceTest {

    @Test
    void shouldConvertNanosecondsToSeconds() {

        // Arrange
        OllamaReviewService.OllamaResponse response =
                new OllamaReviewService.OllamaResponse(
                        "{}",
                        true,
                        "stop",
                        10_000_000_000L,
                        2_000_000_000L,
                        100,
                        0,
                        1_000_000_000L,
                        70,
                        7_000_000_000L
                );

        // Act
        AiPerformanceMetrics metrics =
                OllamaReviewService.buildPerformanceMetrics(response);

        // Assert
        assertEquals(10.0, metrics.totalDurationSeconds(), 0.000001);
        assertEquals(2.0, metrics.loadDurationSeconds(), 0.000001);
        assertEquals(1.0, metrics.promptEvalDurationSeconds(), 0.000001);
        assertEquals(7.0, metrics.evalDurationSeconds(), 0.000001);
    }

    //Testing duration conversion metrics
    @Test
    void shouldCalculateTokensPerSecond() {

        // Arrange
        OllamaReviewService.OllamaResponse response =
                new OllamaReviewService.OllamaResponse(
                        "{}",
                        true,
                        "stop",
                        15_000_000_000L,
                        3_000_000_000L,
                        150,
                        0,
                        2_000_000_000L,
                        125,
                        10_000_000_000L
                );

        // Act
        AiPerformanceMetrics metrics =
                OllamaReviewService.buildPerformanceMetrics(response);

        // Assert
        assertEquals(12.5, metrics.tokensPerSecond(), 0.000001);
    }

    //Testing missing performance metrics
    @Test
    void shouldHandleMissingMetrics() {

        // Arrange
        OllamaReviewService.OllamaResponse response =
                new OllamaReviewService.OllamaResponse(
                        "{}",
                        true,
                        "stop",
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null
                );

        // Act
        AiPerformanceMetrics metrics =
                OllamaReviewService.buildPerformanceMetrics(response);

        // Assert
        assertNull(metrics.totalDurationSeconds());
        assertNull(metrics.loadDurationSeconds());
        assertNull(metrics.promptEvalDurationSeconds());
        assertNull(metrics.evalDurationSeconds());
        assertNull(metrics.promptEvalCount());
        assertNull(metrics.promptEvalCachedCount());
        assertNull(metrics.evalCount());
        assertNull(metrics.tokensPerSecond());
    }

    //Testing negative performance metrics
    @Test
    void shouldHandleNegativeMetrics() {

        // Arrange
        OllamaReviewService.OllamaResponse response =
                new OllamaReviewService.OllamaResponse(
                        "{}",
                        true,
                        "stop",
                        -10L,
                        -20L,
                        -100,
                        -5,
                        -30L,
                        -50,
                        -40L
                );

        // Act
        AiPerformanceMetrics metrics =
                OllamaReviewService.buildPerformanceMetrics(response);

        // Assert
        assertNull(metrics.totalDurationSeconds());
        assertNull(metrics.loadDurationSeconds());
        assertNull(metrics.promptEvalDurationSeconds());
        assertNull(metrics.evalDurationSeconds());
        assertNull(metrics.promptEvalCount());
        assertNull(metrics.promptEvalCachedCount());
        assertNull(metrics.evalCount());
        assertNull(metrics.tokensPerSecond());
    }

    //Testing zero generation duration
    @Test
    void shouldHandleZeroGenerationDuration() {

        // Arrange
        OllamaReviewService.OllamaResponse response =
                new OllamaReviewService.OllamaResponse(
                        "{}",
                        true,
                        "stop",
                        5_000_000_000L,
                        3_000_000_000L,
                        100,
                        0,
                        2_000_000_000L,
                        50,
                        0L
                );

        // Act
        AiPerformanceMetrics metrics =
                OllamaReviewService.buildPerformanceMetrics(response);

        // Assert
        assertEquals(0.0, metrics.evalDurationSeconds(), 0.000001);
        assertNull(metrics.tokensPerSecond());
    }

    //Testing zero generated tokens
    @Test
    void shouldHandleZeroGeneratedTokens() {

        // Arrange
        OllamaReviewService.OllamaResponse response =
                new OllamaReviewService.OllamaResponse(
                        "{}",
                        true,
                        "stop",
                        5_000_000_000L,
                        1_000_000_000L,
                        100,
                        0,
                        2_000_000_000L,
                        0,
                        2_000_000_000L
                );

        // Act
        AiPerformanceMetrics metrics =
                OllamaReviewService.buildPerformanceMetrics(response);

        // Assert
        assertEquals(0, metrics.evalCount());
        assertEquals(0.0, metrics.tokensPerSecond(), 0.000001);
    }

    //Testing incomplete AI generated responses
    @Test
    void shouldAcceptCompletedResponse() {

        // Arrange
        OllamaReviewService.OllamaResponse response =
                new OllamaReviewService.OllamaResponse(
                        "{}",
                        true,
                        "stop",
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null
                );

        // Act and Assert
        assertDoesNotThrow(() ->
                OllamaReviewService.validateCompletion(response));
    }

    @Test
    void shouldRejectIncompleteResponse() {

        // Arrange
        OllamaReviewService.OllamaResponse response =
                new OllamaReviewService.OllamaResponse(
                        "{}",
                        false,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null
                );

        // Act and Assert
        AiReviewException exception = assertThrows(
                AiReviewException.class,
                () -> OllamaReviewService.validateCompletion(response)
        );

        assertEquals(
                "Ollama returned an incomplete AI response.",
                exception.getMessage()
        );
    }

    @Test
    void shouldRejectTokenLimitExhaustion() {

        // Arrange
        OllamaReviewService.OllamaResponse response =
                new OllamaReviewService.OllamaResponse(
                        "{}",
                        true,
                        "length",
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null
                );

        // Act and Assert
        AiReviewException exception = assertThrows(
                AiReviewException.class,
                () -> OllamaReviewService.validateCompletion(response)
        );

        assertEquals(
                "AI generation reached the maximum token limit.",
                exception.getMessage()
        );
    }

    @Test
    void shouldAcceptMissingCompletionMetadata() {

        // Arrange
        OllamaReviewService.OllamaResponse response =
                new OllamaReviewService.OllamaResponse(
                        "{}",
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null
                );

        // Act and Assert
        assertDoesNotThrow(() ->
                OllamaReviewService.validateCompletion(response));
    }
 }
