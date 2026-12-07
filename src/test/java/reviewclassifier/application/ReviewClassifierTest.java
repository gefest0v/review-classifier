package reviewclassifier.application;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import reviewclassifier.domain.ReviewResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReviewClassifierTest {
    private final List<String> loggedSentiments = new ArrayList<>();
    private final ReviewClassifier classifier =
        new ReviewClassifier(Optional.empty(), loggedSentiments::add, 2);

    @ParameterizedTest
    @CsvSource({"2, true", "3, false"})
    void setsCriticalFlagEvenWithoutModel(int rating, boolean expectedCritical) {
        ReviewResult result = classifier.processReview("Отзыв о товаре", rating);

        assertEquals("unavailable", result.sentiment());
        assertEquals(expectedCritical, result.critical());
        assertEquals(List.of("unavailable"), loggedSentiments);
    }

    @Test
    void returnsNoTextForBlankReview() {
        ReviewResult result = classifier.processReview("   ", 3);

        assertEquals("no_text", result.sentiment());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 6})
    void rejectsRatingOutsideRange(int rating) {
        assertThrows(IllegalArgumentException.class,
            () -> classifier.processReview("Отзыв о товаре", rating));
        assertTrue(loggedSentiments.isEmpty());
    }
}