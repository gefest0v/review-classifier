package reviewclassifier.adapters.inbound;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import reviewclassifier.application.ReviewClassifier;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ReviewControllerTest {
    private final ReviewClassifier classifier =
        new ReviewClassifier(Optional.empty(), sentiment -> {}, 2);

    private final MockMvc mvc = MockMvcBuilders
        .standaloneSetup(new ReviewController(classifier))
        .setMessageConverters(new JacksonJsonHttpMessageConverter())
        .build();

    @Test
    void acceptsCriticalReview() throws Exception {
        mvc.perform(post("/api/v1/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"text":"Товар сломался", "rating":1}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.sentiment").value("unavailable"))
            .andExpect(jsonPath("$.critical").value(true));
    }

    @ParameterizedTest
    @ValueSource(strings = {"2.9", "6", "\"2\""})
    void rejectsInvalidRating(String ratingJson) throws Exception {
        mvc.perform(post("/api/v1/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"text":"Отзыв о товаре", "rating":%s}
                    """.formatted(ratingJson)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void returnsNoTextForBlankReview() throws Exception {
        mvc.perform(post("/api/v1/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"text":"   ", "rating":3}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.sentiment").value("no_text"))
            .andExpect(jsonPath("$.critical").value(false));
    }
}