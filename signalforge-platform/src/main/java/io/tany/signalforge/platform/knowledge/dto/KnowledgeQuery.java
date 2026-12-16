package io.tany.signalforge.platform.knowledge.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record KnowledgeQuery(@NotBlank @Size(max = 150) String scope,
                             @NotBlank @Size(max = 2000) String query,
                             @Min(1) @Max(50) Integer limit) {
    public int resultLimit() { return limit == null ? 10 : limit; }
}