package com.exportpathai.service;

import com.exportpathai.dto.AssessmentResponse;
import com.exportpathai.dto.CategoryScoreDto;
import com.exportpathai.dto.ExplainResponse;
import com.exportpathai.dto.MissingDocumentDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExplanationServiceTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private AssessmentResponse sampleAssessment() {
        return new AssessmentResponse(
                1L,
                "Kovai Cotton Works",
                "Cotton Garments",
                "Germany",
                55,
                "Developing Readiness",
                11,
                6,
                List.of("IEC", "GST_REG", "COMMERCIAL_INVOICE", "PACKING_LIST", "HS_CODE", "AD_CODE"),
                List.of(
                        new CategoryScoreDto("Registration & Identity", 20, 25, 80, 2, 3),
                        new CategoryScoreDto("Quality & Compliance", 0, 25, 0, 0, 2)
                ),
                List.of(
                        new MissingDocumentDto("PRODUCT_SAFETY_LABEL", "EU Textile Labeling & REACH Declaration", "Quality & Compliance", "CRITICAL", 15, "desc", "Verify EU labels."),
                        new MissingDocumentDto("LUT", "GST Letter of Undertaking (LUT)", "Banking & Trade Finance", "HIGH", 8, "desc", "File GST RFD-11.")
                ),
                true,
                "Demo disclaimer",
                "2026-12-26T00:00:00Z"
        );
    }

    @Test
    void returnsRuleBasedFallbackWhenApiKeyIsBlank() {
        ExplanationService service = new ExplanationService(objectMapper, "", "gemini-3.5-flash-lite", 5);

        ExplainResponse response = service.explain(sampleAssessment());

        assertEquals(1L, response.assessmentId());
        assertEquals("fallback", response.source());
        assertEquals("rule-based", response.model());
        assertNotNull(response.fallbackReason());
        assertTrue(response.explanation().contains("Kovai Cotton Works"));
        assertTrue(response.explanation().contains("55/100"));
        assertTrue(response.explanation().contains("EU Textile Labeling & REACH Declaration"));
        assertTrue(response.explanation().contains("Registration & Identity (80%)"));
        assertTrue(response.explanation().contains("Quality & Compliance (0%)"));
    }

    @Test
    void promptIncludesCoreAssessmentContext() {
        ExplanationService service = new ExplanationService(objectMapper, "", "gemini-3.5-flash-lite", 5);

        String prompt = service.buildPrompt(sampleAssessment());

        assertTrue(prompt.contains("Kovai Cotton Works"));
        assertTrue(prompt.contains("Cotton Garments"));
        assertTrue(prompt.contains("Germany"));
        assertTrue(prompt.contains("55/100"));
        assertTrue(prompt.contains("EU Textile Labeling & REACH Declaration"));
    }
}
