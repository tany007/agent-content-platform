package io.tany.signalforge.platform.mission.entity;

import io.tany.signalforge.contracts.enums.MissionStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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

    private MissionStatus status;

    private Instant createdAt;

    private Instant updatedAt;

    private UUID workflowExecutionId;
}
