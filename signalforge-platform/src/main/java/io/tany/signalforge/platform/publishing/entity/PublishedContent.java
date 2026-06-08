package io.tany.signalforge.platform.publishing.entity;

import io.tany.signalforge.contracts.enums.PublishingPlatform;
import io.tany.signalforge.contracts.enums.PublishingStatus;
import io.tany.signalforge.contracts.enums.WorkflowStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
public class PublishedContent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID missionId;

    @Enumerated(EnumType.STRING)
    private PublishingPlatform platform;

    @Enumerated(EnumType.STRING)
    private PublishingStatus status;

    private Instant publishedAt;

}
