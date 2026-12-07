package reviewclassifier.domain;

import java.util.Map;

public final class SentimentClassifier {
    public String classify(String reviewText, Map<String, Double> weights) {
        double score = 0;

        for (String word : reviewText.split(" ")) {
            if (weights.containsKey(word)) {
                score += weights.get(word);
            }
        }

        return score > 0 ? "positive" : "negative";
    }
}