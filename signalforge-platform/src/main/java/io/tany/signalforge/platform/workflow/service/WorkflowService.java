package io.tany.signalforge.platform.workflow.service;

import io.tany.signalforge.agent.runtime.client.dto.AgentResponse;
import io.tany.signalforge.contracts.enums.WorkflowStatus;
import io.tany.signalforge.contracts.workflow.WorkflowStage;
import io.tany.signalforge.platform.workflow.dto.WorkflowResponse;

import java.util.UUID;

public interface WorkflowService {

    WorkflowResponse startWorkflow(UUID missionId);

    WorkflowResponse getWorkflow(UUID missionId);

    WorkflowResponse updateWorkflow(UUID missionId, WorkflowStatus status);

    WorkflowResponse completeWorkflow(UUID missionId);

    WorkflowResponse failWorkflow(UUID missionId);

  //  AgentResponse runStage(UUID missionId, WorkflowStage stage);
}
