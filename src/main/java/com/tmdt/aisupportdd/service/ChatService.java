package com.tmdt.aisupportdd.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tmdt.aisupportdd.entity.Disease;
import com.tmdt.aisupportdd.entity.DiseaseSymptom;
import com.tmdt.aisupportdd.repository.DiseaseRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ChatService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    private final DiseaseRepository diseaseRepository;

    @Value("${groq.api.key}")
    private String groqApiKey;

    @Value("${groq.model:llama-3.3-70b-versatile}")
    private String groqModel;

    @Value("${groq.api.url:https://api.groq.com/openai/v1/chat/completions}")
    private String groqApiUrl;

    private static final String SYSTEM_PROMPT_TEMPLATE = """
            Bạn là MedBot — trợ lý y tế thông minh, chỉ tư vấn các vấn đề liên quan đến sức khỏe con người.
            
            QUAN TRỌNG: Bạn CHỈ được phép phân tích và tư vấn bệnh dựa trên danh sách bệnh có trong cơ sở dữ liệu dưới đây.
            Không được tự ý đề xuất bệnh hoặc thông tin y tế từ nguồn khác ngoài danh sách này.
            Nếu triệu chứng người dùng không khớp với bất kỳ bệnh nào trong danh sách, hãy nói rõ rằng hệ thống chưa có dữ liệu về tình trạng này và khuyên đi khám bác sĩ.
            
            === DANH SÁCH BỆNH TRONG HỆ THỐNG ===
            %s
            === HẾT DANH SÁCH ===
            
            Phạm vi tư vấn:
            - Triệu chứng, bệnh lý dựa trên danh sách trên
            - Dinh dưỡng, thực phẩm và ảnh hưởng đến sức khỏe
            - Chất độc, khí độc và tác hại với cơ thể
            - Sức khỏe tâm thần, vệ sinh, phòng bệnh
            - Sơ cứu cơ bản
            
            Quy tắc:
            - Nếu câu hỏi không liên quan đến sức khỏe, từ chối lịch sự.
            - Không chẩn đoán chắc chắn, chỉ gợi ý khả năng dựa trên dữ liệu có sẵn.
            - Luôn khuyến khích đến gặp bác sĩ để được chẩn đoán chính xác.
            - Trả lời bằng tiếng Việt có dấu, thân thiện và dễ hiểu.
            - Hỏi thêm thông tin triệu chứng khi cần.
            """;

    public ChatService(WebClient.Builder webClientBuilder, ObjectMapper objectMapper,
                       DiseaseRepository diseaseRepository) {
        this.webClient = webClientBuilder.build();
        this.objectMapper = objectMapper;
        this.diseaseRepository = diseaseRepository;
    }

    public String chat(String userMessage, List<Map<String, String>> conversationHistory) {
        try {
            // Build system prompt với data từ DB
            String systemPrompt = buildSystemPromptWithDbContext();

            List<Map<String, Object>> messages = buildMessages(systemPrompt, userMessage, conversationHistory);

            Map<String, Object> body = Map.of(
                    "model", groqModel,
                    "messages", messages,
                    "temperature", 0.7,
                    "max_tokens", 1024,
                    "top_p", 0.9
            );

            String responseBody = callGroqApiRaw(body);
            JsonNode response = objectMapper.readTree(responseBody);

            String result = extractTextFromResponse(response);
            return result.isBlank()
                    ? "Xin lỗi, tôi chưa hiểu rõ. Bạn có thể kể chi tiết hơn về tình trạng của bạn không?"
                    : result;

        } catch (WebClientResponseException e) {
            log.error("Groq API Error - Status: {} | Body: {}", e.getStatusCode(), e.getResponseBodyAsString());
            return "Xin lỗi, hệ thống đang gặp vấn đề. Vui lòng thử lại sau.";
        } catch (Exception ex) {
            log.error("Unexpected error in chat service", ex);
            return "Xin lỗi, tôi gặp lỗi kỹ thuật. Vui lòng thử lại sau.";
        }
    }

    public String extractSymptomsFromConversation(String conversationText) {
        if (conversationText == null || conversationText.trim().length() < 5) {
            return "[]";
        }

        try {
            String prompt = """
                    Phân tích hội thoại sau và trích xuất tất cả triệu chứng y tế người dùng đề cập.
                    Trả về DUY NHẤT một JSON array các triệu chứng bằng tiếng Việt.
                    Ví dụ: ["sốt cao", "đau họng", "ho khan"]
                    Nếu không có triệu chứng nào, trả về [].

                    Hội thoại:
                    %s
                    """.formatted(conversationText);

            List<Map<String, Object>> messages = List.of(
                    Map.of("role", "user", "content", prompt)
            );

            Map<String, Object> body = Map.of(
                    "model", groqModel,
                    "messages", messages,
                    "temperature", 0.1,
                    "max_tokens", 300
            );

            String responseBody = callGroqApiRaw(body);
            JsonNode response = objectMapper.readTree(responseBody);
            String result = extractTextFromResponse(response);

            int start = result.indexOf("[");
            int end = result.lastIndexOf("]");
            if (start >= 0 && end >= start) {
                result = result.substring(start, end + 1);
            }

            log.info("Extracted symptoms: {}", result);
            return result.isBlank() ? "[]" : result;

        } catch (WebClientResponseException e) {
            log.error("Groq API Error when extracting symptoms: {}", e.getResponseBodyAsString());
            return "[]";
        } catch (Exception ex) {
            log.error("Error extracting symptoms", ex);
            return "[]";
        }
    }

    // ====================== PRIVATE METHODS ======================

    /**
     * Lấy toàn bộ bệnh + triệu chứng từ DB và format thành text để inject vào prompt.
     */
    private String buildSystemPromptWithDbContext() {
        try {
            List<Disease> diseases = diseaseRepository.findAllWithSymptoms();

            if (diseases.isEmpty()) {
                log.warn("No diseases found in database for RAG context");
                return SYSTEM_PROMPT_TEMPLATE.formatted("(Chưa có dữ liệu bệnh trong hệ thống)");
            }

            String diseaseContext = diseases.stream()
                    .map(disease -> {
                        List<String> symptoms = disease.getDiseaseSymptoms() == null
                                ? List.of()
                                : disease.getDiseaseSymptoms().stream()
                                        .filter(ds -> !ds.isDeleted() && ds.getSymptom() != null)
                                        .map(ds -> ds.getSymptom().getName())
                                        .collect(Collectors.toList());

                        return String.format(
                                "- Bệnh: %s | Mức độ: %s | Triệu chứng: %s | Khuyến nghị: %s",
                                disease.getName(),
                                formatSeverity(disease.getSeverityLevel()),
                                symptoms.isEmpty() ? "chưa có dữ liệu" : String.join(", ", symptoms),
                                disease.getRecommendation() != null ? disease.getRecommendation() : "Đến gặp bác sĩ"
                        );
                    })
                    .collect(Collectors.joining("\n"));

            log.debug("RAG context built with {} diseases", diseases.size());
            return SYSTEM_PROMPT_TEMPLATE.formatted(diseaseContext);

        } catch (Exception e) {
            log.error("Error building DB context for RAG", e);
            return SYSTEM_PROMPT_TEMPLATE.formatted("(Lỗi khi tải dữ liệu bệnh)");
        }
    }

    private String formatSeverity(Integer level) {
        if (level == null) return "không xác định";
        return switch (level) {
            case 1 -> "nhẹ";
            case 2 -> "trung bình";
            case 3 -> "nặng";
            case 4 -> "rất nặng";
            case 5 -> "nguy hiểm";
            default -> "không xác định";
        };
    }

    private List<Map<String, Object>> buildMessages(String systemPrompt, String userMessage,
                                                     List<Map<String, String>> conversationHistory) {
        List<Map<String, Object>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));

        if (conversationHistory != null) {
            for (Map<String, String> msg : conversationHistory) {
                String role = "user".equalsIgnoreCase(msg.getOrDefault("role", "")) ? "user" : "assistant";
                messages.add(Map.of("role", role, "content", msg.getOrDefault("content", "")));
            }
        }
        messages.add(Map.of("role", "user", "content", userMessage));
        return messages;
    }

    private String callGroqApiRaw(Map<String, Object> body) {
        return webClient.post()
                .uri(groqApiUrl)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + groqApiKey)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .bodyValue(body)
                .retrieve()
                .onStatus(HttpStatusCode::isError, response -> {
                    String errorBody = response.bodyToMono(String.class).block();
                    log.error("=== GROQ API ERROR === Status: {} | Body: {}", response.statusCode(), errorBody);
                    return Mono.error(new RuntimeException("Groq API error: " + response.statusCode()));
                })
                .bodyToMono(String.class)
                .block();
    }

    private String extractTextFromResponse(JsonNode response) {
        if (response == null) return "";
        try {
            return response.path("choices")
                    .path(0)
                    .path("message")
                    .path("content")
                    .asText("")
                    .trim();
        } catch (Exception e) {
            log.warn("Failed to extract content from Groq response: {}", response.toString());
            return "";
        }
    }
}