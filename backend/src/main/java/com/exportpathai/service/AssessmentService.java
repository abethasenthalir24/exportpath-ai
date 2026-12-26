package com.exportpathai.service;

import com.exportpathai.config.DataSeeder;
import com.exportpathai.dto.AssessmentRequest;
import com.exportpathai.dto.AssessmentResponse;
import com.exportpathai.dto.DemoPayloadDto;
import com.exportpathai.dto.DocumentOptionDto;
import com.exportpathai.dto.RulesResponse;
import com.exportpathai.model.Assessment;
import com.exportpathai.model.ComplianceRule;
import com.exportpathai.repository.AssessmentRepository;
import com.exportpathai.repository.ComplianceRuleRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class AssessmentService {

    private final ComplianceRuleRepository ruleRepository;
    private final AssessmentRepository assessmentRepository;
    private final ScoringService scoringService;
    private final ObjectMapper objectMapper;

    public AssessmentService(
            ComplianceRuleRepository ruleRepository,
            AssessmentRepository assessmentRepository,
            ScoringService scoringService,
            ObjectMapper objectMapper
    ) {
        this.ruleRepository = ruleRepository;
        this.assessmentRepository = assessmentRepository;
        this.scoringService = scoringService;
        this.objectMapper = objectMapper;
    }

    public RulesResponse getRules(String product, String targetCountry) {
        String effectiveProduct = (product == null || product.isBlank()) ? "ALL" : product.trim();
        String effectiveCountry = (targetCountry == null || targetCountry.isBlank()) ? "ALL" : targetCountry.trim();

        List<ComplianceRule> applicable = loadApplicableRules(effectiveProduct, effectiveCountry);
        List<DocumentOptionDto> documentOptions = applicable.stream()
                .map(r -> new DocumentOptionDto(
                        r.getDocCode(),
                        r.getDocName(),
                        r.getCategory(),
                        r.getPriority(),
                        r.getWeight(),
                        r.getDescription()
                ))
                .toList();

        return new RulesResponse(
                DataSeeder.SUPPORTED_PRODUCTS,
                DataSeeder.SUPPORTED_COUNTRIES,
                documentOptions,
                true,
                DataSeeder.DATA_DISCLAIMER
        );
    }

    public DemoPayloadDto getDemoPayload() {
        return new DemoPayloadDto(
                "Kovai Cotton Works",
                "Cotton Garments",
                "Germany",
                List.of("IEC", "GST_REG", "COMMERCIAL_INVOICE", "PACKING_LIST", "HS_CODE", "AD_CODE"),
                "Demo scenario based on a Coimbatore garment MSME preparing its first shipment to Germany."
        );
    }

    public AssessmentResponse createAssessment(AssessmentRequest request) {
        String companyName = request.companyName().trim();
        String product = matchSupportedValue(request.product(), DataSeeder.SUPPORTED_PRODUCTS, "product");
        String targetCountry = matchSupportedValue(request.targetCountry(), DataSeeder.SUPPORTED_COUNTRIES, "target country");

        List<ComplianceRule> applicableRules = loadApplicableRules(product, targetCountry);
        ScoringService.ScoringResult result = scoringService.calculate(applicableRules, request.documentsHeld());

        String createdAt = Instant.now().toString();
        String docsCsv = String.join(",", result.validHeldDocuments());

        AssessmentResponse draftResponse = new AssessmentResponse(
                null,
                companyName,
                product,
                targetCountry,
                result.score(),
                result.readinessLevel(),
                result.totalDocuments(),
                result.documentsHeldCount(),
                result.validHeldDocuments(),
                result.categoryBreakdown(),
                result.missingDocuments(),
                true,
                DataSeeder.DATA_DISCLAIMER,
                createdAt
        );

        Assessment saved = assessmentRepository.save(new Assessment(
                companyName,
                product,
                targetCountry,
                docsCsv,
                result.score(),
                result.readinessLevel(),
                toJson(draftResponse),
                createdAt
        ));

        return new AssessmentResponse(
                saved.getId(),
                draftResponse.companyName(),
                draftResponse.product(),
                draftResponse.targetCountry(),
                draftResponse.score(),
                draftResponse.readinessLevel(),
                draftResponse.totalDocuments(),
                draftResponse.documentsHeldCount(),
                draftResponse.documentsHeld(),
                draftResponse.categoryBreakdown(),
                draftResponse.missingDocuments(),
                draftResponse.demoData(),
                draftResponse.dataDisclaimer(),
                draftResponse.createdAt()
        );
    }

    public AssessmentResponse getAssessment(Long id) {
        Assessment saved = assessmentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Assessment not found with id: " + id));

        AssessmentResponse stored = fromJson(saved.getResultJson());
        return new AssessmentResponse(
                saved.getId(),
                stored.companyName(),
                stored.product(),
                stored.targetCountry(),
                stored.score(),
                stored.readinessLevel(),
                stored.totalDocuments(),
                stored.documentsHeldCount(),
                stored.documentsHeld(),
                stored.categoryBreakdown(),
                stored.missingDocuments(),
                stored.demoData(),
                stored.dataDisclaimer(),
                stored.createdAt()
        );
    }

    private List<ComplianceRule> loadApplicableRules(String product, String targetCountry) {
        List<ComplianceRule> candidates = ruleRepository.findByProductScopeInAndCountryScopeIn(
                List.of("ALL", product),
                List.of("ALL", targetCountry)
        );
        return scoringService.resolveApplicableRules(candidates, product, targetCountry);
    }

    private String matchSupportedValue(String rawValue, List<String> allowedValues, String fieldLabel) {
        String trimmed = rawValue.trim();
        return allowedValues.stream()
                .filter(v -> v.equalsIgnoreCase(trimmed))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unsupported " + fieldLabel + ": '" + trimmed + "'. Choose from: " + String.join(", ", allowedValues)
                ));
    }

    private String toJson(AssessmentResponse response) {
        try {
            return objectMapper.writeValueAsString(response);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to serialize assessment result", ex);
        }
    }

    private AssessmentResponse fromJson(String json) {
        try {
            return objectMapper.readValue(json, AssessmentResponse.class);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to read stored assessment result", ex);
        }
    }
}
