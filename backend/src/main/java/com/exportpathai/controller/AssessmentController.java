package com.exportpathai.controller;

import com.exportpathai.dto.AssessmentRequest;
import com.exportpathai.dto.AssessmentResponse;
import com.exportpathai.dto.DemoPayloadDto;
import com.exportpathai.dto.ExplainResponse;
import com.exportpathai.dto.RulesResponse;
import com.exportpathai.service.AssessmentService;
import com.exportpathai.service.ExplanationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AssessmentController {

    private final AssessmentService assessmentService;
    private final ExplanationService explanationService;

    public AssessmentController(AssessmentService assessmentService, ExplanationService explanationService) {
        this.assessmentService = assessmentService;
        this.explanationService = explanationService;
    }

    @GetMapping("/rules")
    public RulesResponse getRules(
            @RequestParam(required = false) String product,
            @RequestParam(required = false) String targetCountry
    ) {
        return assessmentService.getRules(product, targetCountry);
    }

    @GetMapping("/demo")
    public DemoPayloadDto getDemoPayload() {
        return assessmentService.getDemoPayload();
    }

    @PostMapping("/assessments")
    @ResponseStatus(HttpStatus.CREATED)
    public AssessmentResponse createAssessment(@Valid @RequestBody AssessmentRequest request) {
        return assessmentService.createAssessment(request);
    }

    @GetMapping("/assessments/{id}")
    public AssessmentResponse getAssessment(@PathVariable Long id) {
        return assessmentService.getAssessment(id);
    }

    @PostMapping("/assessments/{id}/explain")
    public ExplainResponse explainAssessment(@PathVariable Long id) {
        AssessmentResponse assessment = assessmentService.getAssessment(id);
        return explanationService.explain(assessment);
    }
}
