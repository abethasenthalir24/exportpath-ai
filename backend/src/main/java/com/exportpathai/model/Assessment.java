package com.exportpathai.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Saved export readiness assessment record in SQLite.
 */
@Entity
@Table(name = "assessments")
public class Assessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String companyName;

    @Column(nullable = false, length = 80)
    private String product;

    @Column(nullable = false, length = 80)
    private String targetCountry;

    @Column(nullable = false, length = 1000)
    private String documentsHeldCsv;

    @Column(nullable = false)
    private int score;

    @Column(nullable = false, length = 40)
    private String readinessLevel;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String resultJson;

    @Column(nullable = false, length = 40)
    private String createdAt;

    public Assessment() {
    }

    public Assessment(
            String companyName,
            String product,
            String targetCountry,
            String documentsHeldCsv,
            int score,
            String readinessLevel,
            String resultJson,
            String createdAt
    ) {
        this.companyName = companyName;
        this.product = product;
        this.targetCountry = targetCountry;
        this.documentsHeldCsv = documentsHeldCsv;
        this.score = score;
        this.readinessLevel = readinessLevel;
        this.resultJson = resultJson;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getProduct() {
        return product;
    }

    public String getTargetCountry() {
        return targetCountry;
    }

    public String getDocumentsHeldCsv() {
        return documentsHeldCsv;
    }

    public int getScore() {
        return score;
    }

    public String getReadinessLevel() {
        return readinessLevel;
    }

    public String getResultJson() {
        return resultJson;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
