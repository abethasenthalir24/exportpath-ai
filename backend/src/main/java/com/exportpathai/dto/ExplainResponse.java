package com.exportpathai.dto;

public record ExplainResponse(
        Long assessmentId,
        String source,
        String model,
        String explanation,
        String fallbackReason
) {
}
