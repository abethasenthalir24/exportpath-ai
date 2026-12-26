package com.exportpathai.dto;

public record MissingDocumentDto(
        String docCode,
        String docName,
        String category,
        String priority,
        int weight,
        String description,
        String nextStep
) {
}
