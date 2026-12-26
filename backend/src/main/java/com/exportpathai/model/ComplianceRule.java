package com.exportpathai.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Demo compliance rule stored in SQLite.
 * Rules are clearly labeled as demo data for educational purposes.
 */
@Entity
@Table(name = "compliance_rules")
public class ComplianceRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String docCode;

    @Column(nullable = false, length = 150)
    private String docName;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(nullable = false)
    private int weight;

    @Column(nullable = false, length = 20)
    private String priority; // CRITICAL, HIGH, MEDIUM, LOW

    @Column(nullable = false, length = 80)
    private String productScope; // "ALL" or specific product name

    @Column(nullable = false, length = 80)
    private String countryScope; // "ALL" or specific country name

    @Column(nullable = false, length = 300)
    private String description;

    @Column(nullable = false, length = 500)
    private String nextStep;

    @Column(nullable = false)
    private boolean demoData = true;

    public ComplianceRule() {
    }

    public ComplianceRule(
            String docCode,
            String docName,
            String category,
            int weight,
            String priority,
            String productScope,
            String countryScope,
            String description,
            String nextStep
    ) {
        this.docCode = docCode;
        this.docName = docName;
        this.category = category;
        this.weight = weight;
        this.priority = priority;
        this.productScope = productScope;
        this.countryScope = countryScope;
        this.description = description;
        this.nextStep = nextStep;
        this.demoData = true;
    }

    public Long getId() {
        return id;
    }

    public String getDocCode() {
        return docCode;
    }

    public String getDocName() {
        return docName;
    }

    public String getCategory() {
        return category;
    }

    public int getWeight() {
        return weight;
    }

    public String getPriority() {
        return priority;
    }

    public String getProductScope() {
        return productScope;
    }

    public String getCountryScope() {
        return countryScope;
    }

    public String getDescription() {
        return description;
    }

    public String getNextStep() {
        return nextStep;
    }

    public boolean isDemoData() {
        return demoData;
    }
}
