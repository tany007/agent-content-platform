package io.tany.signalforge.platform.workflow.entity;

import io.tany.signalforge.contracts.enums.WorkflowStatus;
import io.tany.signalforge.platform.workflow.stages.WorkflowStage;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
@Table(name = "workflow_executions")
public class WorkflowExecution {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true)
    private UUID missionId;

    @Enumerated(EnumType.STRING)
    private WorkflowStatus status;

    private WorkflowStage currentStage;

    private Instant startedAt;

    private Instant completedAt;
}