package io.tany.signalforge.platform.knowledge.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "knowledge_items", indexes = @Index(name = "idx_knowledge_scope_status", columnList = "scope_key,status"))
public class KnowledgeItem {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "scope_key", nullable = false, length = 150)
    private String scope;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(nullable = false, columnDefinition = "text")
    private String content;

    @Column(nullable = false, length = 2048)
    private String sourceUri;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private KnowledgeStatus status;

    @Column(nullable = false)
    private Instant createdAt;
    private Instant expiresAt;
    private Instant validatedAt;
    private String validatedBy;
    private Instant revokedAt;
    private String revokedBy;

    @Version
    private long version;
}
