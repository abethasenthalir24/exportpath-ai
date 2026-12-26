package com.exportpathai.dto;

import java.util.List;

public record DemoPayloadDto(
        String companyName,
        String product,
        String targetCountry,
        List<String> documentsHeld,
        String note
) {
}
