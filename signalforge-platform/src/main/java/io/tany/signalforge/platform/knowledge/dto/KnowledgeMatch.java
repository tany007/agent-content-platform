package io.tany.signalforge.platform.knowledge.dto;

import java.util.Set;

public record KnowledgeMatch(KnowledgeResponse item, double queryCoverage, Set<String> matchedTerms) {}
