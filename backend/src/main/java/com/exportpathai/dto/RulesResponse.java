package com.exportpathai.dto;

import java.util.List;

public record RulesResponse(
        List<String> products,
        List<String> targetCountries,
        List<DocumentOptionDto> documents,
        boolean demoData,
        String dataDisclaimer
) {
}
