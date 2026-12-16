package io.tany.signalforge.platform.knowledge.dto;

import io.tany.signalforge.platform.knowledge.entity.KnowledgeItem;
import io.tany.signalforge.platform.knowledge.entity.KnowledgeStatus;

import java.time.Instant;
import java.util.UUID;

public record KnowledgeResponse(UUID id, String scope, String title, String content,
                                String sourceUri, KnowledgeStatus status, Instant createdAt,
                                Instant expiresAt, Instant validatedAt, String validatedBy,
                                Instant revokedAt, String revokedBy) {
    public static KnowledgeResponse from(KnowledgeItem item) {
        return new KnowledgeResponse(item.getId(), item.getScope(), item.getTitle(), item.getContent(),
                item.getSourceUri(), item.getStatus(), item.getCreatedAt(), item.getExpiresAt(),
                item.getValidatedAt(), item.getValidatedBy(), item.getRevokedAt(), item.getRevokedBy());
    }
}
