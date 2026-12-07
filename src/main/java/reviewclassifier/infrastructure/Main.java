package reviewclassifier.infrastructure;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

import reviewclassifier.adapters.outbound.ModelLoader;
import reviewclassifier.adapters.outbound.ReviewLogger;
import reviewclassifier.application.ReviewClassifier;
import reviewclassifier.domain.ReviewResult;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication(scanBasePackages = "reviewclassifier")
public class Main {
    private static final int DEFAULT_CRITICAL_MAX_RATING = 2;

    private static int loadCriticalMaxRating() {
        String value = System.getenv("CRITICAL_MAX_RATING");
        if (value == null || value.isBlank()) {
            return DEFAULT_CRITICAL_MAX_RATING;
        }
        try {
            return Integer.parseInt(value.strip());
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("CRITICAL_MAX_RATING must be an integer", error);
        }
    }

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    @Bean(destroyMethod = "close")
    public ReviewLogger reviewLogger() throws IOException {
        return new ReviewLogger(requireEnv("LOG_PATH"));
    }

    @Bean
    public ReviewClassifier reviewClassifier(ReviewLogger logger) {
        return new ReviewClassifier(loadModel(logger), logger, loadCriticalMaxRating());
    }

    private static String requireEnv(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Set the environment variable " + name);
        }
        return value;
    }

    private static Optional<Map<String, Double>> loadModel(ReviewLogger reviewLogger) {
        try {
            return Optional.of(new ModelLoader().load(requireEnv("MODEL_PATH")));
        } catch (IOException | ClassNotFoundException | IllegalStateException error) {
            reviewLogger.logModelUnavailable(error);
            return Optional.empty();
        }
    }
}