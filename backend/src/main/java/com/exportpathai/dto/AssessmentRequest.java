package com.exportpathai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record AssessmentRequest(
        @NotBlank(message = "Company name is required")
        @Size(min = 2, max = 120, message = "Company name must be between 2 and 120 characters")
        String companyName,

        @NotBlank(message = "Product is required")
        @Size(max = 80, message = "Product must be at most 80 characters")
        String product,

        @NotBlank(message = "Target country is required")
        @Size(max = 80, message = "Target country must be at most 80 characters")
        String targetCountry,

        @NotNull(message = "Documents held list must be provided (can be empty)")
        @Size(max = 40, message = "Too many document codes submitted")
        List<@NotBlank(message = "Document code cannot be blank") String> documentsHeld
) {
}
