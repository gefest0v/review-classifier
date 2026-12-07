package reviewclassifier.adapters.outbound;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.util.HashMap;
import java.util.Map;

public final class ModelLoader {
    public Map<String, Double> load(String modelPath)
            throws IOException, ClassNotFoundException {
        try (FileInputStream file = new FileInputStream(modelPath);
             ObjectInputStream input = new ObjectInputStream(file)) {
            if (!(input.readObject() instanceof Map<?, ?> storedWeights)) {
                throw new IOException("Expected a map of model weights");
            }

            Map<String, Double> weights = new HashMap<>();
            for (var entry : storedWeights.entrySet()) {
                if (!(entry.getKey() instanceof String word)
                        || !(entry.getValue() instanceof Double weight)) {
                    throw new IOException("Expected String keys and Double weights");
                }
                weights.put(word, weight);
            }
            return Map.copyOf(weights);
        }
    }
}