package com.exportpathai.service;

import com.exportpathai.dto.AssessmentResponse;
import com.exportpathai.dto.CategoryScoreDto;
import com.exportpathai.dto.ExplainResponse;
import com.exportpathai.dto.MissingDocumentDto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Generates plain-English explanations for an assessment score using the Gemini API.
 * Automatically falls back to a deterministic rule-based explanation if the API key
 * is missing, the model call times out, or any upstream error occurs.
 */
@Service
public class ExplanationService {

    private static final Logger log = LoggerFactory.getLogger(ExplanationService.class);
    private static final String GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/";

    private final ObjectMapper objectMapper;
    private volatile HttpClient httpClient;
    private final String apiKey;
    private final String model;
    private final int timeoutSeconds;

    public ExplanationService(
            ObjectMapper objectMapper,
            @Value("${app.gemini.api-key:}") String apiKey,
            @Value("${app.gemini.model:gemini-3.5-flash-lite}") String model,
            @Value("${app.gemini.timeout-seconds:15}") int timeoutSeconds
    ) {
        this.objectMapper = objectMapper;
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.model = (model == null || model.isBlank()) ? "gemini-3.5-flash-lite" : model.trim();
        this.timeoutSeconds = Math.max(3, timeoutSeconds);
    }

    private HttpClient getHttpClient() {
        HttpClient client = this.httpClient;
        if (client == null) {
            synchronized (this) {
                if (this.httpClient == null) {
                    this.httpClient = HttpClient.newBuilder()
                            .connectTimeout(Duration.ofSeconds(this.timeoutSeconds))
                            .build();
                }
                client = this.httpClient;
            }
        }
        return client;
    }

    public ExplainResponse explain(AssessmentResponse assessment) {
        if (apiKey.isBlank()) {
            return buildFallback(
                    assessment,
                    "GEMINI_API_KEY is not configured — showing rule-based explanation."
            );
        }

        try {
            String aiText = callGeminiApi(assessment);
            if (aiText == null || aiText.isBlank()) {
                return buildFallback(
                        assessment,
                        "AI returned an empty response — showing rule-based explanation."
                );
            }
            return new ExplainResponse(assessment.id(), "ai", model, aiText.trim(), null);
        } catch (Exception ex) {
            log.warn("Gemini API call failed for assessment {} ({}): {}",
                    assessment.id(), ex.getClass().getSimpleName(), ex.getMessage());
            return buildFallback(
                    assessment,
                    "AI service was unavailable — showing rule-based explanation."
            );
        }
    }

    private String callGeminiApi(AssessmentResponse assessment) throws Exception {
        String encodedModel = URLEncoder.encode(model, StandardCharsets.UTF_8);
        URI endpoint = URI.create(GEMINI_BASE_URL + encodedModel + ":generateContent");

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(Map.of("text", buildPrompt(assessment))))
                ),
                "generationConfig", Map.of(
                        "temperature", 0.4,
                        "maxOutputTokens", 450
                )
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(endpoint)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(requestBody)))
                .build();

        HttpResponse<String> response = getHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException("Gemini API returned HTTP " + response.statusCode());
        }

        JsonNode root = objectMapper.readTree(response.body());
        JsonNode textNode = root.path("candidates").path(0).path("content").path("parts").path(0).path("text");
        return textNode.isMissingNode() ? "" : textNode.asText("");
    }

    String buildPrompt(AssessmentResponse assessment) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are an export-readiness advisor for Indian MSMEs. ")
                .append("Explain this demo compliance score in simple, encouraging, plain English ")
                .append("so a small business owner can act on it today. Keep it under 180 words.\n\n")
                .append("Company: ").append(assessment.companyName()).append('\n')
                .append("Product: ").append(assessment.product()).append('\n')
                .append("Target country: ").append(assessment.targetCountry()).append('\n')
                .append("Score: ").append(assessment.score()).append("/100 (")
                .append(assessment.readinessLevel()).append(")\n")
                .append("Category breakdown:\n");

        for (CategoryScoreDto cat : assessment.categoryBreakdown()) {
            sb.append("- ").append(cat.category()).append(": ")
                    .append(cat.percentage()).append("% (")
                    .append(cat.earnedWeight()).append('/').append(cat.totalWeight()).append(" pts)\n");
        }

        sb.append("Missing documents (by priority):\n");
        if (assessment.missingDocuments().isEmpty()) {
            sb.append("- None! All demo checklist documents are held.\n");
        } else {
            for (MissingDocumentDto doc : assessment.missingDocuments()) {
                sb.append("- [").append(doc.priority()).append("] ").append(doc.docName())
                        .append(" (+").append(doc.weight()).append(" pts): ").append(doc.nextStep()).append('\n');
            }
        }

        sb.append("\nFormat using short plain-text lines (no markdown tables, no bold asterisks):\n")
                .append("1. One short sentence summarizing where they stand.\n")
                .append("2. Their strongest category and weakest category.\n")
                .append("3. Up to 3 concrete first steps they should tackle next.\n")
                .append("4. Briefly note this is based on demo compliance rules, not legal advice.");
        return sb.toString();
    }

    ExplainResponse buildFallback(AssessmentResponse assessment, String reason) {
        List<CategoryScoreDto> categories = assessment.categoryBreakdown();
        CategoryScoreDto strongest = categories.stream()
                .max(Comparator.comparingInt(CategoryScoreDto::percentage))
                .orElse(null);
        CategoryScoreDto weakest = categories.stream()
                .min(Comparator.comparingInt(CategoryScoreDto::percentage))
                .orElse(null);

        StringBuilder text = new StringBuilder();
        text.append(assessment.companyName())
                .append(" scored ")
                .append(assessment.score())
                .append("/100 (")
                .append(assessment.readinessLevel())
                .append(") for exporting ")
                .append(assessment.product())
                .append(" to ")
                .append(assessment.targetCountry())
                .append(".\n\n");

        if (strongest != null && weakest != null) {
            text.append("Strongest area: ")
                    .append(strongest.category())
                    .append(" (")
                    .append(strongest.percentage())
                    .append("%). ")
                    .append("Biggest gap: ")
                    .append(weakest.category())
                    .append(" (")
                    .append(weakest.percentage())
                    .append("%).\n\n");
        }

        List<MissingDocumentDto> missing = assessment.missingDocuments();
        if (missing.isEmpty()) {
            text.append("All demo checklist documents are in place. Next, verify buyer-specific labeling, packaging, and customs clearance timelines with your freight forwarder or CHA.");
        } else {
            text.append("Recommended next steps:\n");
            int limit = Math.min(3, missing.size());
            for (int i = 0; i < limit; i++) {
                MissingDocumentDto doc = missing.get(i);
                text.append(i + 1)
                        .append(". ")
                        .append(doc.docName())
                        .append(" (")
                        .append(doc.priority())
                        .append(", +")
                        .append(doc.weight())
                        .append(" pts): ")
                        .append(doc.nextStep())
                        .append('\n');
            }
            if (missing.size() > 3) {
                text.append("\nOnce those top 3 are underway, complete the remaining ")
                        .append(missing.size() - 3)
                        .append(" missing item(s) listed above.");
            }
        }

        text.append("\n\nNote: This summary uses demo compliance rules for guidance and is not official legal or customs advice.");

        return new ExplainResponse(
                assessment.id(),
                "fallback",
                "rule-based",
                text.toString().trim(),
                reason
        );
    }
}
