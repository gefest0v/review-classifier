package reviewclassifier.domain;

import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SentimentClassifierTest {
    @Test
    void returnsPositiveWhenScoreIsPositive() {
        SentimentClassifier classifier = new SentimentClassifier();
        Map<String, Double> weights = Map.of("хороший", 2.0);

        String actual = classifier.classify("хороший товар", weights);

        assertEquals("positive", actual);
    }

    @Test
    void returnsNegativeWhenScoreIsNegative() {
        SentimentClassifier classifier = new SentimentClassifier();
        Map<String, Double> weights = Map.of("плохой", -2.0);

        String actual = classifier.classify("плохой товар", weights);

        assertEquals("negative", actual);
    }

    @Test
    void returnsNegativeWhenScoreIsZero() {
        SentimentClassifier classifier = new SentimentClassifier();
        Map<String, Double> weights = Map.of("хороший", 2.0, "плохой", -2.0);

        String actual = classifier.classify("хороший плохой", weights);

        assertEquals("negative", actual);
    }
}