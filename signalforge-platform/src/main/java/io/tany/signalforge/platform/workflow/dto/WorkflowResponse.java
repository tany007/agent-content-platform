package io.tany.signalforge.platform.workflow.dto;

import io.tany.signalforge.contracts.enums.WorkflowStatus;
import io.tany.signalforge.platform.mission.dto.MissionResponse;
import io.tany.signalforge.platform.mission.entity.Mission;
import io.tany.signalforge.platform.workflow.entity.WorkflowExecution;
import io.tany.signalforge.platform.workflow.stages.WorkflowStage;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class WorkflowResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private UUID executionId;

    private UUID missionId;

    private WorkflowStatus status;

    private WorkflowStage currentStage;

    private Instant startedAt;

    private Instant completedAt;

    public static WorkflowResponse from(WorkflowExecution workflowExecution) {
        return WorkflowResponse.builder()
                .executionId(workflowExecution.getId())
                .missionId(workflowExecution.getMissionId())
                .status(workflowExecution.getStatus())
                .currentStage(workflowExecution.getCurrentStage())
                .startedAt(workflowExecution.getStartedAt())
                .completedAt(workflowExecution.getCompletedAt())
                .build();




    }
}
