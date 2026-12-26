package com.exportpathai.service;

import com.exportpathai.dto.CategoryScoreDto;
import com.exportpathai.dto.MissingDocumentDto;
import com.exportpathai.model.ComplianceRule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScoringServiceTest {

    private final ScoringService scoringService = new ScoringService();

    private List<ComplianceRule> sampleRules() {
        return List.of(
                new ComplianceRule("IEC", "Importer Exporter Code", "Registration & Identity", 12, "CRITICAL", "ALL", "ALL", "desc", "Apply on DGFT."),
                new ComplianceRule("GST_REG", "GST Registration", "Registration & Identity", 8, "HIGH", "ALL", "ALL", "desc", "Register on GST portal."),
                new ComplianceRule("RCMC", "RCMC", "Registration & Identity", 5, "MEDIUM", "ALL", "ALL", "desc", "Join EPC."),
                new ComplianceRule("COMMERCIAL_INVOICE", "Commercial Invoice", "Shipping & Customs", 10, "CRITICAL", "ALL", "ALL", "desc", "Prepare invoice."),
                new ComplianceRule("PACKING_LIST", "Packing List", "Shipping & Customs", 8, "HIGH", "ALL", "ALL", "desc", "Prepare packing list."),
                new ComplianceRule("CERTIFICATE_OF_ORIGIN", "Certificate of Origin", "Shipping & Customs", 7, "HIGH", "ALL", "ALL", "desc", "Apply on e-CoO."),
                new ComplianceRule("HS_CODE", "HS Code", "Shipping & Customs", 5, "MEDIUM", "ALL", "ALL", "desc", "Verify ITC-HS code."),
                new ComplianceRule("PRODUCT_SAFETY_LABEL", "Generic Safety Label", "Quality & Compliance", 15, "CRITICAL", "ALL", "ALL", "desc", "Check label rules."),
                new ComplianceRule("QUALITY_INSPECTION", "Quality Inspection", "Quality & Compliance", 10, "MEDIUM", "ALL", "ALL", "desc", "Book inspection."),
                new ComplianceRule("AD_CODE", "AD Code", "Banking & Trade Finance", 12, "CRITICAL", "ALL", "ALL", "desc", "Register on ICEGATE."),
                new ComplianceRule("LUT", "GST LUT", "Banking & Trade Finance", 8, "HIGH", "ALL", "ALL", "desc", "File GST RFD-11."),
                // Tailored overrides
                new ComplianceRule("PRODUCT_SAFETY_LABEL", "EU Textile Labeling & REACH Declaration", "Quality & Compliance", 15, "CRITICAL", "Cotton Garments", "Germany", "desc", "Verify EU labels."),
                new ComplianceRule("PRODUCT_SAFETY_LABEL", "US Textile Fiber Labeling", "Quality & Compliance", 15, "CRITICAL", "Cotton Garments", "United States", "desc", "Verify FTC labels."),
                new ComplianceRule("PRODUCT_SAFETY_LABEL", "FSSAI Export Certificate", "Quality & Compliance", 15, "CRITICAL", "Spices & Food Products", "ALL", "desc", "Get lab report.")
        );
    }

    @Test
    void noDocumentsHeldGivesZeroScoreAndEarlyStage() {
        List<ComplianceRule> applicable = scoringService.resolveApplicableRules(sampleRules(), "Cotton Garments", "Germany");

        ScoringService.ScoringResult result = scoringService.calculate(applicable, List.of());

        assertEquals(0, result.score());
        assertEquals("Early Stage", result.readinessLevel());
        assertEquals(11, result.totalDocuments());
        assertEquals(0, result.documentsHeldCount());
        assertEquals(11, result.missingDocuments().size());
        assertTrue(result.categoryBreakdown().stream().allMatch(c -> c.percentage() == 0));
    }

    @Test
    void allDocumentsHeldGivesHundredScoreAndExportReady() {
        List<ComplianceRule> applicable = scoringService.resolveApplicableRules(sampleRules(), "Cotton Garments", "Germany");
        List<String> allCodes = applicable.stream().map(ComplianceRule::getDocCode).toList();

        ScoringService.ScoringResult result = scoringService.calculate(applicable, allCodes);

        assertEquals(100, result.score());
        assertEquals("Export Ready", result.readinessLevel());
        assertEquals(11, result.documentsHeldCount());
        assertTrue(result.missingDocuments().isEmpty());
        assertTrue(result.categoryBreakdown().stream().allMatch(c -> c.percentage() == 100));
    }

    @Test
    void demoScenarioCalculatesExpectedScoreBreakdownAndPriorityOrder() {
        List<ComplianceRule> applicable = scoringService.resolveApplicableRules(sampleRules(), "Cotton Garments", "Germany");
        List<String> demoHeld = List.of("IEC", "GST_REG", "COMMERCIAL_INVOICE", "PACKING_LIST", "HS_CODE", "AD_CODE");

        ScoringService.ScoringResult result = scoringService.calculate(applicable, demoHeld);

        assertEquals(55, result.score());
        assertEquals("Developing Readiness", result.readinessLevel());
        assertEquals(6, result.documentsHeldCount());
        assertEquals(5, result.missingDocuments().size());

        List<CategoryScoreDto> breakdown = result.categoryBreakdown();
        assertEquals(80, breakdown.get(0).percentage()); // Registration & Identity (20/25)
        assertEquals(77, breakdown.get(1).percentage()); // Shipping & Customs (23/30)
        assertEquals(0, breakdown.get(2).percentage());  // Quality & Compliance (0/25)
        assertEquals(60, breakdown.get(3).percentage()); // Banking & Trade Finance (12/20)

        List<String> missingOrder = result.missingDocuments().stream()
                .map(MissingDocumentDto::docCode)
                .toList();
        assertEquals(
                List.of("PRODUCT_SAFETY_LABEL", "LUT", "CERTIFICATE_OF_ORIGIN", "QUALITY_INSPECTION", "RCMC"),
                missingOrder
        );
        assertEquals("EU Textile Labeling & REACH Declaration", result.missingDocuments().get(0).docName());
    }

    @Test
    void duplicatesWhitespaceLowercaseAndUnknownCodesDoNotInflateScore() {
        List<ComplianceRule> applicable = scoringService.resolveApplicableRules(sampleRules(), "Cotton Garments", "Germany");
        List<String> messyInput = List.of(" iec ", "IEC", "gst_reg", "UNKNOWN_DOC", "  ");

        ScoringService.ScoringResult result = scoringService.calculate(applicable, messyInput);

        assertEquals(20, result.score()); // IEC (12) + GST_REG (8) only
        assertEquals(2, result.documentsHeldCount());
        assertEquals(List.of("IEC", "GST_REG"), result.validHeldDocuments());
    }

    @Test
    void resolvesMostSpecificProductAndCountryRuleOverride() {
        List<ComplianceRule> germanyGarments = scoringService.resolveApplicableRules(sampleRules(), "Cotton Garments", "Germany");
        ComplianceRule deLabel = germanyGarments.stream()
                .filter(r -> r.getDocCode().equals("PRODUCT_SAFETY_LABEL"))
                .findFirst()
                .orElseThrow();
        assertEquals("EU Textile Labeling & REACH Declaration", deLabel.getDocName());

        List<ComplianceRule> handicraftsJapan = scoringService.resolveApplicableRules(sampleRules(), "Handicrafts", "Japan");
        ComplianceRule jpLabel = handicraftsJapan.stream()
                .filter(r -> r.getDocCode().equals("PRODUCT_SAFETY_LABEL"))
                .findFirst()
                .orElseThrow();
        assertEquals("Generic Safety Label", jpLabel.getDocName());
    }

    @ParameterizedTest
    @CsvSource({
            "0, Early Stage",
            "49, Early Stage",
            "50, Developing Readiness",
            "79, Developing Readiness",
            "80, Export Ready",
            "100, Export Ready"
    })
    void readinessLevelBoundariesAreAccurate(int score, String expectedLevel) {
        assertEquals(expectedLevel, scoringService.determineReadinessLevel(score));
    }

    @Test
    void emptyApplicableRulesReturnZeroWithoutError() {
        ScoringService.ScoringResult result = scoringService.calculate(List.of(), List.of("IEC"));

        assertEquals(0, result.score());
        assertEquals("Early Stage", result.readinessLevel());
        assertEquals(0, result.totalDocuments());
        assertTrue(result.categoryBreakdown().isEmpty());
        assertTrue(result.missingDocuments().isEmpty());
    }
}
