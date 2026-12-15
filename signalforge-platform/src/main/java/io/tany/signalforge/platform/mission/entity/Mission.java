package io.tany.signalforge.platform.mission.entity;

import io.tany.signalforge.contracts.enums.MissionStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "missions")
public class Mission {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String title;

    private String objective;

    @Column(length = 10000)
    private String documentText;

    private MissionStatus status;

    private Instant createdAt;

    private Instant updatedAt;

    private UUID workflowExecutionId;
}
