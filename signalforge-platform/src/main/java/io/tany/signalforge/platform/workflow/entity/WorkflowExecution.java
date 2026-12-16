package io.tany.signalforge.platform.workflow.entity;

import io.tany.signalforge.contracts.enums.WorkflowStatus;
import io.tany.signalforge.contracts.workflow.WorkflowStage;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
@Table(name = "workflow_executions", uniqueConstraints = {@UniqueConstraint(name = "uk_workflow_mission_attempt", columnNames = {"missionId", "attemptNumber"})})
public class WorkflowExecution {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID missionId;

    @Column(nullable = false)
    private Integer attemptNumber;

    @Enumerated(EnumType.STRING)
    private WorkflowStatus status;

    private WorkflowStage currentStage;

    private Instant startedAt;

    private Instant completedAt;

    @Column(columnDefinition = "TEXT") // Using TEXT for potentially longer outputs
    private String output;
}