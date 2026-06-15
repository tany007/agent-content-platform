package io.tany.signalforge.platform.workflow.dto;

import io.tany.signalforge.contracts.enums.WorkflowStatus;
import io.tany.signalforge.platform.workflow.entity.WorkflowExecution;
import io.tany.signalforge.platform.workflow.stages.WorkflowStage;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@Getter
public class WorkflowResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID executionId;

    private UUID missionId;

    private Integer attemptNumber;

    private WorkflowStatus status;

    private WorkflowStage currentStage;

    private Instant startedAt;

    private Instant completedAt;

    public static WorkflowResponse from(WorkflowExecution workflowExecution) {
        return WorkflowResponse.builder()
                .executionId(workflowExecution.getId())
                .missionId(workflowExecution.getMissionId())
                .attemptNumber(workflowExecution.getAttemptNumber())
                .status(workflowExecution.getStatus())
                .currentStage(workflowExecution.getCurrentStage())
                .startedAt(workflowExecution.getStartedAt())
                .completedAt(workflowExecution.getCompletedAt())
                .build();

    }
}
