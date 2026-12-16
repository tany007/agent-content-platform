package io.tany.signalforge.platform.knowledge.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record IngestKnowledgeRequest(
        @NotBlank @Size(max = 150) String scope,
        @NotBlank @Size(max = 300) String title,
        @NotBlank @Size(max = 100000) String content,
        @NotBlank @Size(max = 2048) String sourceUri,
        Instant expiresAt) {}
