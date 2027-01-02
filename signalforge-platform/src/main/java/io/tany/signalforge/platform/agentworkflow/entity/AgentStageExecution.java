package io.tany.signalforge.platform.agentworkflow.entity;

import io.tany.signalforge.contracts.workflow.WorkflowStage;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "agent_stage_executions",
        uniqueConstraints = @UniqueConstraint(name = "uk_agent_stage_attempt",
                columnNames = {"workflow_id", "stage", "attempt_number"}),
        indexes = @Index(name = "idx_agent_stage_mission", columnList = "mission_id,started_at"))
public class AgentStageExecution {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "mission_id", nullable = false)
    private UUID missionId;

    @Column(name = "workflow_id", nullable = false)
    private UUID workflowId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private WorkflowStage stage;

    @Column(name = "attempt_number", nullable = false)
    private int attemptNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AgentStageStatus status;

    @Column(name = "input_json", columnDefinition = "text", nullable = false)
    private String inputJson;

    @Column(columnDefinition = "text")
    private String output;

    @Column(columnDefinition = "text")
    private String sources;

    @Column(name = "error_message", columnDefinition = "text")
    private String errorMessage;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    private Instant completedAt;

    @Version
    private long version;
}