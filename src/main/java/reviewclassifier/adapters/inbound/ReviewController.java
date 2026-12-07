package reviewclassifier.adapters.inbound;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import reviewclassifier.application.ReviewClassifier;
import reviewclassifier.domain.ReviewResult;

import tools.jackson.databind.JsonNode;

@RestController
public class ReviewController {
    private final ReviewClassifier classifier;
    private static final int MAX_TEXT_LENGTH = 5000;

    public ReviewController(ReviewClassifier classifier) {
        this.classifier = classifier;
    }

    @PostMapping("/api/v1/reviews")
    public ReviewResult processReview(@RequestBody ReviewRequest request) {
        JsonNode rawRating = request.rating();
        if (rawRating == null || !rawRating.isIntegralNumber() || !rawRating.canConvertToInt()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rating must be a whole number");
        }

        int rating = rawRating.intValue();
        if (rating < 1 || rating > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rating must be from 1 to 5");
        }

        String text = request.text();
        if (text == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Text is required");
        }
        if (text.codePointCount(0, text.length()) > MAX_TEXT_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Text must be at most 5000 characters");
        }

        return classifier.processReview(text, rating);
    }

    public record ReviewRequest(String text, JsonNode rating) {
    }
}