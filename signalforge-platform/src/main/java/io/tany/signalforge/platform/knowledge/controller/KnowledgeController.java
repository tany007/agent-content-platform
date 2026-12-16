package io.tany.signalforge.platform.knowledge.controller;

import io.tany.signalforge.platform.knowledge.dto.*;
import io.tany.signalforge.platform.knowledge.service.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/knowledge")
@Validated
public class KnowledgeController {
    private final KnowledgeIngestionService ingestion;
    private final KnowledgeRetrievalService retrieval;
    private final KnowledgeAssessmentService assessment;

    public KnowledgeController(KnowledgeIngestionService ingestion, KnowledgeRetrievalService retrieval,
                               KnowledgeAssessmentService assessment) {
        this.ingestion = ingestion;
        this.retrieval = retrieval;
        this.assessment = assessment;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public KnowledgeResponse ingest(@Valid @RequestBody IngestKnowledgeRequest request) {
        return ingestion.ingest(request);
    }

    @GetMapping("/{id}")
    public KnowledgeResponse get(@PathVariable UUID id, @RequestParam @NotBlank @Size(max = 150) String scope) {
        return ingestion.get(id, scope);
    }

    @PostMapping("/{id}/validate")
    public KnowledgeResponse validate(@PathVariable UUID id, @RequestParam @NotBlank @Size(max = 150) String scope,
                                      @Valid @RequestBody KnowledgeDecisionRequest request) {
        return ingestion.validate(id, scope, request.actor());
    }

    @PostMapping("/{id}/revoke")
    public KnowledgeResponse revoke(@PathVariable UUID id, @RequestParam @NotBlank @Size(max = 150) String scope,
                                    @Valid @RequestBody KnowledgeDecisionRequest request) {
        return ingestion.revoke(id, scope, request.actor());
    }

    @PostMapping("/search")
    public List<KnowledgeMatch> search(@Valid @RequestBody KnowledgeQuery query) {
        return retrieval.retrieve(query);
    }

    @PostMapping("/assess")
    public KnowledgeAssessment assess(@Valid @RequestBody KnowledgeQuery query) {
        return assessment.assess(query);
    }
}