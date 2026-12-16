package io.tany.signalforge.platform.agentworkflow.dto;

import io.tany.signalforge.contracts.workflow.WorkflowStage;
import io.tany.signalforge.platform.agentworkflow.entity.AgentStageExecution;
import io.tany.signalforge.platform.agentworkflow.entity.AgentStageStatus;

import java.time.Instant;
import java.util.UUID;

public record AgentStageExecutionResponse(UUID id, UUID missionId, UUID workflowId, WorkflowStage stage,
                                          int attemptNumber, AgentStageStatus status, String inputJson,
                                          String output, String errorMessage, Instant startedAt, Instant completedAt) {
    public static AgentStageExecutionResponse from(AgentStageExecution execution) {
        return new AgentStageExecutionResponse(execution.getId(), execution.getMissionId(), execution.getWorkflowId(),
                execution.getStage(), execution.getAttemptNumber(), execution.getStatus(), execution.getInputJson(),
                execution.getOutput(), execution.getErrorMessage(), execution.getStartedAt(), execution.getCompletedAt());
    }
}