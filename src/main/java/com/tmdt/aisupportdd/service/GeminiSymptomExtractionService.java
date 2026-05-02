package com.tmdt.aisupportdd.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@Slf4j
public class GeminiSymptomExtractionService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    @Value("${groq.api.key}")
    private String groqApiKey;

    @Value("${groq.model:llama-3.3-70b-versatile}")
    private String groqModel;

    @Value("${groq.api.url:https://api.groq.com/openai/v1/chat/completions}")
    private String groqApiUrl;

    @Value("${app.ai.mode:LOCAL_ONLY}")
    private String aiMode;

    public GeminiSymptomExtractionService(WebClient.Builder webClientBuilder, ObjectMapper objectMapper) {
        this.webClient = webClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    public List<String> extractSymptoms(String inputText, Collection<String> allowedSymptoms) {
        if (inputText == null || inputText.isBlank()) {
            return List.of();
        }
        if (!"HYBRID_GOOGLE_NLP".equalsIgnoreCase(aiMode)) {
            return List.of();
        }
        if (groqApiKey == null || groqApiKey.isBlank()) {
            return List.of();
        }
        if (allowedSymptoms == null || allowedSymptoms.isEmpty()) {
            return List.of();
        }

        String prompt = """
                Bạn là bộ trích xuất triệu chứng y khoa.
                Nhiệm vụ: Đọc câu bệnh nhân và trả về DUY NHẤT JSON array các triệu chứng phù hợp.
                Chỉ được chọn từ danh sách cho phép.
                Nếu không có triệu chứng hợp lệ thì trả về [].
                Không trả về giải thích, markdown hay text khác.

                Danh sách cho phép:
                %s

                Văn bản bệnh nhân:
                %s
                """.formatted(String.join(", ", allowedSymptoms), inputText);

        List<Map<String, String>> messages = List.of(
                Map.of("role", "user", "content", prompt)
        );

        Map<String, Object> body = Map.of(
                "model", groqModel,
                "messages", messages,
                "temperature", 0.1,
                "max_tokens", 256
        );

        try {
            JsonNode response = webClient.post()
                    .uri(groqApiUrl)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + groqApiKey)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            String text = response.path("choices")
                    .path(0)
                    .path("message")
                    .path("content")
                    .asText("")
                    .trim();

            if (text.isBlank()) {
                return List.of();
            }

            // Lấy phần JSON array
            int start = text.indexOf("[");
            int end = text.lastIndexOf("]");
            if (start >= 0 && end >= start) {
                text = text.substring(start, end + 1);
            }

            List<String> extracted = objectMapper.readValue(text, new TypeReference<List<String>>() {});
            List<String> normalized = new ArrayList<>();
            for (String item : extracted) {
                if (item != null && !item.isBlank()) {
                    normalized.add(item.trim().toLowerCase(Locale.ROOT));
                }
            }
            return normalized.stream().distinct().toList();

        } catch (Exception ex) {
            log.error("Error extracting symptoms via Groq", ex);
            return List.of();
        }
    }
}
