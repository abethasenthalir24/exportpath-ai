package com.exportpathai.dto;

import java.util.List;

public record AssessmentResponse(
        Long id,
        String companyName,
        String product,
        String targetCountry,
        int score,
        String readinessLevel,
        int totalDocuments,
        int documentsHeldCount,
        List<String> documentsHeld,
        List<CategoryScoreDto> categoryBreakdown,
        List<MissingDocumentDto> missingDocuments,
        boolean demoData,
        String dataDisclaimer,
        String createdAt
) {
}
