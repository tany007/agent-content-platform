package io.tany.signalforge.platform.agentworkflow.service;

import io.tany.signalforge.agent.runtime.client.dto.AgentResponse;
import io.tany.signalforge.contracts.workflow.WorkflowStage;

import java.util.UUID;

public interface AgentWorkflowService {

    AgentResponse executeStage(UUID missionId, WorkflowStage stage);

    AgentResponse executeNextStage(UUID missionId);

    AgentResponse retryStage(UUID missionId, WorkflowStage stage);
}
