package com.exportpathai.service;

import com.exportpathai.dto.CategoryScoreDto;
import com.exportpathai.dto.MissingDocumentDto;
import com.exportpathai.model.ComplianceRule;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Pure, deterministic weighted scoring engine.
 * Kept free of database and HTTP dependencies so it is straightforward to unit test.
 */
@Service
public class ScoringService {

    private static final List<String> CATEGORY_ORDER = List.of(
            "Registration & Identity",
            "Shipping & Customs",
            "Quality & Compliance",
            "Banking & Trade Finance"
    );

    private static final Map<String, Integer> PRIORITY_RANK = Map.of(
            "CRITICAL", 1,
            "HIGH", 2,
            "MEDIUM", 3,
            "LOW", 4
    );

    public record ScoringResult(
            int score,
            String readinessLevel,
            int totalDocuments,
            int documentsHeldCount,
            List<String> validHeldDocuments,
            List<CategoryScoreDto> categoryBreakdown,
            List<MissingDocumentDto> missingDocuments
    ) {
    }

    /**
     * Resolves the single most specific rule per docCode for a product + target country pair.
     */
    public List<ComplianceRule> resolveApplicableRules(
            List<ComplianceRule> candidateRules,
            String product,
            String targetCountry
    ) {
        Map<String, ComplianceRule> bestByDocCode = new LinkedHashMap<>();

        for (ComplianceRule rule : candidateRules) {
            int specificity = computeSpecificity(rule, product, targetCountry);
            if (specificity < 0) {
                continue;
            }

            ComplianceRule existing = bestByDocCode.get(rule.getDocCode());
            if (existing == null || specificity > computeSpecificity(existing, product, targetCountry)) {
                bestByDocCode.put(rule.getDocCode(), rule);
            }
        }

        return bestByDocCode.values().stream()
                .sorted(Comparator
                        .comparingInt((ComplianceRule r) -> categoryIndex(r.getCategory()))
                        .thenComparingInt(r -> priorityRank(r.getPriority()))
                        .thenComparing(Comparator.comparingInt(ComplianceRule::getWeight).reversed())
                        .thenComparing(ComplianceRule::getDocName))
                .toList();
    }

    /**
     * Calculates weighted score out of 100, readiness level, category breakdown,
     * and prioritized missing documents with next steps.
     */
    public ScoringResult calculate(List<ComplianceRule> applicableRules, List<String> submittedDocCodes) {
        Set<String> normalizedHeld = (submittedDocCodes == null ? List.<String>of() : submittedDocCodes).stream()
                .filter(code -> code != null && !code.isBlank())
                .map(code -> code.trim().toUpperCase(Locale.ROOT))
                .collect(Collectors.toSet());

        int totalWeight = 0;
        int earnedWeight = 0;

        Map<String, int[]> categoryStats = new LinkedHashMap<>();
        for (String category : CATEGORY_ORDER) {
            categoryStats.put(category, new int[]{0, 0, 0, 0}); // earned, total, heldCount, docCount
        }

        List<String> validHeld = new ArrayList<>();
        List<MissingDocumentDto> missing = new ArrayList<>();

        for (ComplianceRule rule : applicableRules) {
            String code = rule.getDocCode().toUpperCase(Locale.ROOT);
            int[] stats = categoryStats.computeIfAbsent(rule.getCategory(), ignored -> new int[]{0, 0, 0, 0});

            totalWeight += rule.getWeight();
            stats[1] += rule.getWeight();
            stats[3] += 1;

            if (normalizedHeld.contains(code)) {
                earnedWeight += rule.getWeight();
                stats[0] += rule.getWeight();
                stats[2] += 1;
                validHeld.add(rule.getDocCode());
            } else {
                missing.add(new MissingDocumentDto(
                        rule.getDocCode(),
                        rule.getDocName(),
                        rule.getCategory(),
                        rule.getPriority(),
                        rule.getWeight(),
                        rule.getDescription(),
                        rule.getNextStep()
                ));
            }
        }

        int finalScore = totalWeight == 0
                ? 0
                : (int) Math.round((earnedWeight * 100.0) / totalWeight);

        List<CategoryScoreDto> breakdown = categoryStats.entrySet().stream()
                .filter(entry -> entry.getValue()[3] > 0)
                .map(entry -> {
                    int[] s = entry.getValue();
                    int pct = s[1] == 0 ? 0 : (int) Math.round((s[0] * 100.0) / s[1]);
                    return new CategoryScoreDto(entry.getKey(), s[0], s[1], pct, s[2], s[3]);
                })
                .toList();

        missing.sort(Comparator
                .comparingInt((MissingDocumentDto m) -> priorityRank(m.priority()))
                .thenComparing(Comparator.comparingInt(MissingDocumentDto::weight).reversed())
                .thenComparing(MissingDocumentDto::docName));

        return new ScoringResult(
                finalScore,
                determineReadinessLevel(finalScore),
                applicableRules.size(),
                validHeld.size(),
                validHeld,
                breakdown,
                missing
        );
    }

    public String determineReadinessLevel(int score) {
        if (score >= 80) {
            return "Export Ready";
        }
        if (score >= 50) {
            return "Developing Readiness";
        }
        return "Early Stage";
    }

    private int computeSpecificity(ComplianceRule rule, String product, String targetCountry) {
        boolean productAll = "ALL".equalsIgnoreCase(rule.getProductScope());
        boolean countryAll = "ALL".equalsIgnoreCase(rule.getCountryScope());
        boolean productMatch = productAll || rule.getProductScope().equalsIgnoreCase(product);
        boolean countryMatch = countryAll || rule.getCountryScope().equalsIgnoreCase(targetCountry);

        if (!productMatch || !countryMatch) {
            return -1;
        }
        if (!productAll && !countryAll) {
            return 3;
        }
        if (!countryAll) {
            return 2;
        }
        if (!productAll) {
            return 1;
        }
        return 0;
    }

    private int categoryIndex(String category) {
        int idx = CATEGORY_ORDER.indexOf(category);
        return idx >= 0 ? idx : CATEGORY_ORDER.size();
    }

    private int priorityRank(String priority) {
        if (priority == null) {
            return 99;
        }
        return PRIORITY_RANK.getOrDefault(priority.toUpperCase(Locale.ROOT), 99);
    }
}
