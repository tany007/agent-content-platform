package io.tany.signalforge.platform.knowledge.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record KnowledgeDecisionRequest(@NotBlank @Size(max = 255) String actor) {}
