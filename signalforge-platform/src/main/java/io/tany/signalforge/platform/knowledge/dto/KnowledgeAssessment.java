package io.tany.signalforge.platform.knowledge.dto;

import java.util.List;
import java.util.Set;

public record KnowledgeAssessment(Recommendation recommendation, List<KnowledgeMatch> matches,
                                  Set<String> missingTerms) {
    public enum Recommendation { REUSE, PARTIAL_RESEARCH, FULL_RESEARCH }
}
