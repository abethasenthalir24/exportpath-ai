package com.exportpathai.dto;

public record DocumentOptionDto(
        String docCode,
        String docName,
        String category,
        String priority,
        int weight,
        String description
) {
}
