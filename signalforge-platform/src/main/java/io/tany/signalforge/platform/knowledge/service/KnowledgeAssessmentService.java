package io.tany.signalforge.platform.knowledge.service;

import io.tany.signalforge.platform.knowledge.dto.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

@Service
public class KnowledgeAssessmentService {
    private final KnowledgeRetrievalService retrieval;

    public KnowledgeAssessmentService(KnowledgeRetrievalService retrieval) {
        this.retrieval = retrieval;
    }

    public KnowledgeAssessment assess(KnowledgeQuery query) {
        List<KnowledgeMatch> matches = retrieval.retrieve(query);
        Set<String> missing = new TreeSet<>(KnowledgeRetrievalService.terms(query.query()));
        matches.forEach(match -> missing.removeAll(match.matchedTerms()));
        var recommendation = matches.isEmpty() ? KnowledgeAssessment.Recommendation.FULL_RESEARCH
                : missing.isEmpty() ? KnowledgeAssessment.Recommendation.REUSE
                : KnowledgeAssessment.Recommendation.PARTIAL_RESEARCH;
        return new KnowledgeAssessment(recommendation, matches, missing);
    }
}