package com.exportpathai.dto;

public record CategoryScoreDto(
        String category,
        int earnedWeight,
        int totalWeight,
        int percentage,
        int documentsHeld,
        int documentsTotal
) {
}
