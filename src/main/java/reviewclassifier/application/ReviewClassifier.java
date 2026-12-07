package reviewclassifier.application;

import java.util.Map;
import java.util.Optional;

import reviewclassifier.domain.ReviewLog;
import reviewclassifier.domain.ReviewResult;
import reviewclassifier.domain.SentimentClassifier;

public class ReviewClassifier {
    private static final int MIN_RATING = 1;
    private static final int MAX_RATING = 5;

    private final ReviewLog reviewLogger;
    private final int criticalMaxRating;
    private final Optional<Map<String, Double>> weights;
    private final SentimentClassifier sentimentClassifier = new SentimentClassifier();

    public ReviewClassifier(Optional<Map<String, Double>> weights, ReviewLog reviewLogger,
                            int criticalMaxRating) {
        if (criticalMaxRating < MIN_RATING || criticalMaxRating > MAX_RATING) {
            throw new IllegalArgumentException("CRITICAL_MAX_RATING must be between 1 and 5");
        }
        this.weights = weights;
        this.reviewLogger = reviewLogger;
        this.criticalMaxRating = criticalMaxRating;
    }

    public ReviewResult processReview(String reviewText, int rating) {
        if (rating < MIN_RATING || rating > MAX_RATING) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        boolean critical = rating <= criticalMaxRating;
        return new ReviewResult(classify(reviewText), critical);
    }

    public String classify(String reviewText) {
        String result;
        if (reviewText.isBlank()) {
            result = "no_text";
        } else {
            result = weights
                .map(modelWeights -> sentimentClassifier.classify(reviewText, modelWeights))
                .orElse("unavailable");
        }

        reviewLogger.logSentiment(result);
        return result;
    }
}